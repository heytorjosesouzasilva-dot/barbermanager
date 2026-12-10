package com.barbermanager.app.data.backend

import java.sql.SQLException
import com.barbermanager.app.data.model.Agendamento
import com.barbermanager.app.data.model.AgendamentoInput
import com.barbermanager.app.data.model.AgendamentoPendente
import com.barbermanager.app.data.model.ServicoItem

/*
 * Agendamentos — equivalente ao routes/agendamentos.php
 *   agendamentosGet(data, status), Post, Put, Delete
 *   agendamentosPendentesGet()  (agendamentos sem pagamento, usados no Financeiro)
 */
val STATUS_VALIDOS = listOf("agendado", "confirmado", "concluido", "cancelado", "faltou")

/** O barbeiro já tem atendimento nesse intervalo? (duração = soma dos serviços) */
fun conflito(barbeiro: Int, inicio: String, fim: String, ignorarId: Int): Linha? = linha(
    """SELECT a.id_agendamento, a.data_hora
       FROM agendamento a
       INNER JOIN agendamento_servico ags ON ags.id_agendamento = a.id_agendamento
       INNER JOIN servico s ON s.id_servico = ags.id_servico
       WHERE a.id_barbeiro = ?
         AND a.id_agendamento <> ?
         AND a.status NOT IN ('cancelado', 'faltou')
         AND a.data_hora >= CAST(? AS TIMESTAMP) - INTERVAL '1 day'
         AND a.data_hora <  ?
       GROUP BY a.id_agendamento, a.data_hora
       HAVING a.data_hora + SUM(s.duracao_minutos) * INTERVAL '1 minute' > ?
       LIMIT 1""",
    listOf(barbeiro, ignorarId, inicio, fim, inicio)
)

fun agendamentosGet(data: String?, status: String?): List<Agendamento> {
    var where = "1=1"
    val params = mutableListOf<Any?>()

    if (data != null && Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(data)) {
        where += " AND a.data_hora >= ? AND a.data_hora < CAST(? AS DATE) + INTERVAL '1 day'"
        params.add("$data 00:00:00")
        params.add(data)
    }
    if (status in STATUS_VALIDOS) {
        where += " AND a.status = ?"
        params.add(status)
    }

    val ags = linhas(
        """SELECT a.id_agendamento AS id, a.data_hora, a.status, a.id_cliente, a.id_barbeiro,
                  pc.nome AS cliente, pb.nome AS barbeiro, pg.id_pagamento
           FROM agendamento a
           INNER JOIN pessoa pc ON pc.id_pessoa = a.id_cliente
           INNER JOIN pessoa pb ON pb.id_pessoa = a.id_barbeiro
           LEFT JOIN pagamento pg ON pg.id_agendamento = a.id_agendamento
           WHERE $where
           ORDER BY a.data_hora DESC
           LIMIT 300""",
        params
    )

    // serviços de todos os agendamentos listados, numa única consulta
    val porAg = mutableMapOf<Int, MutableList<ServicoItem>>()
    if (ags.isNotEmpty()) {
        val ids = ags.map { it.int("id") }
        for (s in linhas(
            """SELECT ags.id_agendamento, s.id_servico, s.nome, s.preco_base, s.duracao_minutos
               FROM agendamento_servico ags
               INNER JOIN servico s ON s.id_servico = ags.id_servico
               WHERE ags.id_agendamento IN (${marcas(ids.size)})
               ORDER BY s.nome""", ids)) {
            porAg.getOrPut(s.int("id_agendamento")) { mutableListOf() }.add(
                ServicoItem(
                    id = s.int("id_servico"),
                    nome = s.texto("nome"),
                    precoBase = s.float("preco_base"),
                    duracaoMinutos = s.int("duracao_minutos")
                )
            )
        }
    }

    return ags.map { a ->
        val lista = porAg[a.int("id")] ?: emptyList()
        Agendamento(
            id = a.int("id"),
            dataHora = a.texto("data_hora"),
            status = a.texto("status"),
            idCliente = a.int("id_cliente"),
            idBarbeiro = a.int("id_barbeiro"),
            cliente = a.texto("cliente"),
            barbeiro = a.texto("barbeiro"),
            servicos = lista,
            total = lista.sumOf { it.precoBase },
            duracaoTotal = lista.sumOf { it.duracaoMinutos },
            pago = a["id_pagamento"] != null
        )
    }
}

fun agendamentoDados(b: AgendamentoInput, ignorarId: Int): AgendamentoInput {
    val status = b.status.trim().ifEmpty { "agendado" }
    val servicos = b.servicos.filter { it > 0 }.distinct()

    if (b.idCliente <= 0) fail("Selecione o cliente.")
    if (b.idBarbeiro <= 0) fail("Selecione o barbeiro.")
    if (status !in STATUS_VALIDOS) fail("Status inválido.")
    if (servicos.isEmpty()) fail("Marque pelo menos um serviço.")

    val inicio = dataHoraValida(b.dataHora)

    val info = linha("""SELECT COUNT(*) AS qtd, COALESCE(SUM(duracao_minutos), 0) AS dur
                        FROM servico WHERE id_servico IN (${marcas(servicos.size)})""", servicos)!!
    if (info.int("qtd") != servicos.size) fail("Algum serviço selecionado não existe.")

    val fim = lerDataHora(inicio)!!.plusMinutes(info.int("dur").toLong()).banco()

    if (status != "cancelado" && status != "faltou") {
        val c = conflito(b.idBarbeiro, inicio, fim, ignorarId)
        if (c != null) {
            val quando = dataHoraBr(c.texto("data_hora"))
            fail("O barbeiro já tem um atendimento que se sobrepõe a esse horário (agendamento #${c.int("id_agendamento")}, $quando).")
        }
    }
    return AgendamentoInput(b.idCliente, b.idBarbeiro, inicio, status, servicos)
}

fun agendamentoItens(idAg: Int, servicos: List<Int>) {
    val valores = List(servicos.size) { "(?, ?)" }.joinToString(", ")
    val params = mutableListOf<Any?>()
    for (s in servicos) { params.add(idAg); params.add(s) }
    escrever("INSERT INTO agendamento_servico (id_agendamento, id_servico) VALUES $valores", params)
}

fun agendamentosPendentesGet(): List<AgendamentoPendente> =
    linhas(
        """SELECT a.id_agendamento, a.data_hora, pc.nome AS cliente, COALESCE(SUM(s.preco_base), 0) AS total
           FROM agendamento a
           INNER JOIN pessoa pc ON pc.id_pessoa = a.id_cliente
           LEFT JOIN agendamento_servico ags ON ags.id_agendamento = a.id_agendamento
           LEFT JOIN servico s ON s.id_servico = ags.id_servico
           LEFT JOIN pagamento pg ON pg.id_agendamento = a.id_agendamento
           WHERE pg.id_pagamento IS NULL AND a.status NOT IN ('cancelado', 'faltou')
           GROUP BY a.id_agendamento, a.data_hora, pc.nome
           ORDER BY a.data_hora DESC
           LIMIT 200"""
    ).map { a ->
        AgendamentoPendente(
            id = a.int("id_agendamento"),
            rotulo = "#" + a.int("id_agendamento") + " · " + dataHoraBr(a.texto("data_hora")) + " · " + a.texto("cliente"),
            total = a.float("total")
        )
    }

fun agendamentosPost(b: AgendamentoInput) = run {
    val (cli, bar, inicio, status, servicos) = agendamentoDados(b, 0)
    val novo = transacao {
        escrever("INSERT INTO agendamento (data_hora, status, id_cliente, id_barbeiro) VALUES (?, ?, ?, ?)",
                 listOf(inicio, status, cli, bar))
        val novo = ultimoId()
        agendamentoItens(novo, servicos)
        novo
    }
    ok("Agendamento cadastrado com sucesso!", novo)
}

fun agendamentosPut(id: Int, b: AgendamentoInput) = run {
    if (linha("SELECT id_agendamento FROM agendamento WHERE id_agendamento = ?", listOf(id)) == null) fail("Agendamento não encontrado.")
    val (cli, bar, inicio, status, servicos) = agendamentoDados(b, id)
    transacao {
        escrever("UPDATE agendamento SET data_hora = ?, status = ?, id_cliente = ?, id_barbeiro = ? WHERE id_agendamento = ?",
                 listOf(inicio, status, cli, bar, id))
        escrever("DELETE FROM agendamento_servico WHERE id_agendamento = ?", listOf(id))
        agendamentoItens(id, servicos)
    }
    ok("Agendamento atualizado com sucesso!", id)
}

fun agendamentosDelete(id: Int) = run {
    try {
        escrever("DELETE FROM agendamento WHERE id_agendamento = ?", listOf(id)) // CASCADE limpa agendamento_servico
    } catch (e: SQLException) {
        if (e.sqlState != "23503") throw e // registro em uso (chave estrangeira)
        fail("Este agendamento possui pagamento registrado. Exclua o pagamento antes ou mude o status para Cancelado.")
    }
    ok("Agendamento excluído com sucesso!")
}
