package com.barbermanager.app.data.backend

import java.sql.SQLException
import com.barbermanager.app.data.model.Comissao
import com.barbermanager.app.data.model.Despesa
import com.barbermanager.app.data.model.DespesaInput
import com.barbermanager.app.data.model.Pagamento
import com.barbermanager.app.data.model.PagamentoInput
import com.barbermanager.app.data.model.Resumo

/*
 * Financeiro — equivalente ao routes/financeiro.php
 *   resumoGet(mes)      receita, comissões, despesas e lucro do mês ("AAAA-MM")
 *   comissoesGet(mes)   comissão por barbeiro
 *   pagamentos e despesas: Get, Post, Put, Delete
 */
val FORMAS_VALIDAS = listOf("dinheiro", "pix", "cartao_debito", "cartao_credito")

fun resumoGet(mes: String): Resumo {
    val ini = mesParam(mes)
    val r = linha(
        """SELECT COALESCE(SUM(pg.valor_pago), 0) AS receita,
                  COALESCE(SUM(pg.valor_pago * COALESCE(b.percentual_comissao, 0) / 100), 0) AS comissoes
           FROM pagamento pg
           INNER JOIN agendamento a ON a.id_agendamento = pg.fk_agendamento_id_agendamento
           INNER JOIN barbeiro b ON b.id_barbeiro = a.fk_barbeiro_id_barbeiro
           WHERE pg.data_pagamento >= ? AND pg.data_pagamento < CAST(? AS DATE) + INTERVAL '1 month'""",
        listOf(ini, ini))!!
    val d = linha("""SELECT COALESCE(SUM(valor), 0) AS total FROM despesa
                     WHERE data_registro >= ? AND data_registro < CAST(? AS DATE) + INTERVAL '1 month'""", listOf(ini, ini))!!

    val receita = r.float("receita")
    val com = r.float("comissoes")
    val desp = d.float("total")
    return Resumo(receita = receita, comissoes = com, despesas = desp, lucro = receita - com - desp)
}

fun comissoesGet(mes: String): List<Comissao> {
    val ini = mesParam(mes)
    return linhas(
        """SELECT pb.nome, COALESCE(b.percentual_comissao, 0) AS percentual_comissao,
                  COUNT(pg.id_pagamento) AS atendimentos,
                  COALESCE(SUM(pg.valor_pago), 0) AS receita,
                  COALESCE(SUM(pg.valor_pago * COALESCE(b.percentual_comissao, 0) / 100), 0) AS comissao
           FROM barbeiro b
           INNER JOIN pessoa pb ON pb.id_pessoa = b.fk_pessoa_id_pessoa
           LEFT JOIN agendamento a ON a.fk_barbeiro_id_barbeiro = b.id_barbeiro
           LEFT JOIN pagamento pg ON pg.fk_agendamento_id_agendamento = a.id_agendamento
                AND pg.data_pagamento >= ? AND pg.data_pagamento < CAST(? AS DATE) + INTERVAL '1 month'
           GROUP BY b.id_barbeiro, pb.nome, b.percentual_comissao
           ORDER BY comissao DESC, pb.nome""", listOf(ini, ini)
    ).map { c ->
        Comissao(
            nome = c.texto("nome"),
            percentualComissao = c.float("percentual_comissao"),
            atendimentos = c.int("atendimentos"),
            receita = c.float("receita"),
            comissao = c.float("comissao")
        )
    }
}

/* ------------------------------------------------------------ pagamentos */
fun pagamentosGet(mes: String): List<Pagamento> {
    val ini = mesParam(mes)
    return linhas(
        """SELECT pg.id_pagamento AS id, pg.fk_agendamento_id_agendamento AS id_agendamento,
                  pg.forma_pagamento, pg.valor_pago, pg.data_pagamento,
                  a.data_hora, pc.nome AS cliente, pb.nome AS barbeiro
           FROM pagamento pg
           INNER JOIN agendamento a ON a.id_agendamento = pg.fk_agendamento_id_agendamento
           INNER JOIN cliente c ON c.id_cliente = a.fk_cliente_id_cliente
           INNER JOIN pessoa pc ON pc.id_pessoa = c.fk_pessoa_id_pessoa
           INNER JOIN barbeiro b ON b.id_barbeiro = a.fk_barbeiro_id_barbeiro
           INNER JOIN pessoa pb ON pb.id_pessoa = b.fk_pessoa_id_pessoa
           WHERE pg.data_pagamento >= ? AND pg.data_pagamento < CAST(? AS DATE) + INTERVAL '1 month'
           ORDER BY pg.data_pagamento DESC""", listOf(ini, ini)
    ).map { p ->
        Pagamento(
            id = p.int("id"),
            idAgendamento = p.int("id_agendamento"),
            agendamento = "#" + p.int("id_agendamento") + " · " + dataHoraBr(p.texto("data_hora")) + " · " + p.texto("cliente"),
            cliente = p.texto("cliente"),
            barbeiro = p.texto("barbeiro"),
            formaPagamento = p.texto("forma_pagamento"),
            valorPago = p.float("valor_pago"),
            dataPagamento = p.texto("data_pagamento")
        )
    }
}

fun pagamentoDados(b: PagamentoInput): PagamentoInput {
    if (b.formaPagamento !in FORMAS_VALIDAS) fail("Forma de pagamento inválida.")
    if (b.valorPago <= 0) fail("Informe um valor maior que zero.")
    val dataPg = dataHoraValida(b.dataPagamento, "Data do pagamento inválida.")
    return b.copy(dataPagamento = dataPg)
}

fun pagamentosPost(b: PagamentoInput) = run {
    val (idAg, forma, valor, dataPg) = pagamentoDados(b)
    if (idAg == null || idAg <= 0) fail("Selecione o agendamento.")
    val ag = linha("SELECT status FROM agendamento WHERE id_agendamento = ?", listOf(idAg)) ?: fail("Agendamento não encontrado.")
    if (ag.texto("status") == "cancelado" || ag.texto("status") == "faltou") {
        fail("Não é possível registrar pagamento de agendamento cancelado ou com falta.")
    }
    val novo = transacao {
        escrever("INSERT INTO pagamento (fk_agendamento_id_agendamento, forma_pagamento, valor_pago, data_pagamento) VALUES (?, ?, ?, ?)",
                 listOf(idAg, forma, valor, dataPg))
        val novo = ultimoId()
        // agendamento pago passa a "concluído"
        escrever("UPDATE agendamento SET status = 'concluido' WHERE id_agendamento = ? AND status IN ('agendado', 'confirmado')",
                 listOf(idAg))
        novo
    }
    ok("Pagamento registrado com sucesso!", novo)
}

fun pagamentosPut(id: Int, b: PagamentoInput) = run {
    val (_, forma, valor, dataPg) = pagamentoDados(b)
    if (linha("SELECT id_pagamento FROM pagamento WHERE id_pagamento = ?", listOf(id)) == null) fail("Pagamento não encontrado.")
    escrever("UPDATE pagamento SET forma_pagamento = ?, valor_pago = ?, data_pagamento = ? WHERE id_pagamento = ?",
             listOf(forma, valor, dataPg, id))
    ok("Pagamento atualizado com sucesso!", id)
}

fun pagamentosDelete(id: Int) = run {
    escrever("DELETE FROM pagamento WHERE id_pagamento = ?", listOf(id))
    ok("Pagamento excluído com sucesso!")
}

/* ------------------------------------------------------------- despesas */
fun despesasGet(mes: String): List<Despesa> {
    val ini = mesParam(mes)
    return linhas(
        """SELECT id_despesa, descricao, valor, data_registro, tipo_despesa FROM despesa
           WHERE data_registro >= ? AND data_registro < CAST(? AS DATE) + INTERVAL '1 month'
           ORDER BY data_registro DESC, id_despesa DESC""", listOf(ini, ini)
    ).map { d ->
        Despesa(
            id = d.int("id_despesa"),
            descricao = d.texto("descricao"),
            valor = d.float("valor"),
            dataRegistro = d.texto("data_registro").take(10),
            tipoDespesa = d.texto("tipo_despesa")
        )
    }
}

fun despesaDados(b: DespesaInput): DespesaInput {
    val desc = b.descricao.trim()
    val tipo = b.tipoDespesa.trim()
    if (desc == "" || desc.length > 255) fail("Informe a descrição (até 255 caracteres).")
    if (tipo == "" || tipo.length > 50) fail("Informe o tipo (até 50 caracteres).")
    if (b.valor <= 0) fail("Informe um valor maior que zero.")
    val data = dataValida(b.dataRegistro)
    return DespesaInput(desc, b.valor, data, tipo)
}

fun despesasPost(b: DespesaInput) = run {
    val (desc, valor, data, tipo) = despesaDados(b)
    escrever("INSERT INTO despesa (descricao, valor, data_registro, tipo_despesa) VALUES (?, ?, ?, ?)",
             listOf(desc, valor, data, tipo))
    val novo = ultimoId()
    ok("Despesa cadastrada com sucesso!", novo)
}

fun despesasPut(id: Int, b: DespesaInput) = run {
    val (desc, valor, data, tipo) = despesaDados(b)
    if (linha("SELECT id_despesa FROM despesa WHERE id_despesa = ?", listOf(id)) == null) fail("Despesa não encontrada.")
    escrever("UPDATE despesa SET descricao = ?, valor = ?, data_registro = ?, tipo_despesa = ? WHERE id_despesa = ?",
             listOf(desc, valor, data, tipo, id))
    ok("Despesa atualizada com sucesso!", id)
}

fun despesasDelete(id: Int) = run {
    try {
        escrever("DELETE FROM despesa WHERE id_despesa = ?", listOf(id))
    } catch (e: SQLException) {
        if (e.sqlState != "23503") throw e // registro em uso (chave estrangeira)
        fail("Esta despesa está vinculada a um serviço (insumo) e não pode ser excluída.")
    }
    ok("Despesa excluída com sucesso!")
}
