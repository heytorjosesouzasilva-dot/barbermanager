package com.barbermanager.app.data.backend

import java.sql.SQLException
import com.barbermanager.app.data.model.Servico
import com.barbermanager.app.data.model.ServicoInput

/* Serviços — equivalente ao routes/servicos.php (GET, POST, PUT, DELETE) */

fun servicoDados(b: ServicoInput): ServicoInput {
    val nome = b.nome.trim()
    if (nome == "" || nome.length > 100) fail("Informe o nome do serviço (até 100 caracteres).")
    if (b.precoBase < 0) fail("Informe um preço válido (zero ou maior).")
    if (b.duracaoMinutos < 1 || b.duracaoMinutos > 600) fail("A duração deve ficar entre 1 e 600 minutos.")
    return b.copy(nome = nome)
}

fun servicosGet(): List<Servico> =
    linhas("""SELECT id_servico, nome, preco_base, COALESCE(duracao_minutos, 0) AS duracao_minutos,
                     COALESCE(CAST(ativo AS INT), 1) AS ativo
              FROM servico ORDER BY nome""").map { s ->
        Servico(
            id = s.int("id_servico"),
            nome = s.texto("nome"),
            precoBase = s.float("preco_base"),
            duracaoMinutos = s.int("duracao_minutos"),
            ativo = s.int("ativo") == 1
        )
    }

fun servicosPost(b: ServicoInput) = run {
    val (nome, preco, duracao, ativo) = servicoDados(b)
    escrever("INSERT INTO servico (nome, preco_base, duracao_minutos, ativo) VALUES (?, ?, ?, ?)",
             listOf(nome, preco, duracao, ativo))
    val novo = ultimoId()
    ok("Serviço cadastrado com sucesso!", novo)
}

fun servicosPut(id: Int, b: ServicoInput) = run {
    if (linha("SELECT id_servico FROM servico WHERE id_servico = ?", listOf(id)) == null) fail("Serviço não encontrado.")
    val (nome, preco, duracao, ativo) = servicoDados(b)
    escrever("UPDATE servico SET nome = ?, preco_base = ?, duracao_minutos = ?, ativo = ? WHERE id_servico = ?",
             listOf(nome, preco, duracao, ativo, id))
    ok("Serviço atualizado com sucesso!", id)
}

fun servicosDelete(id: Int) = run {
    try {
        escrever("DELETE FROM servico WHERE id_servico = ?", listOf(id))
    } catch (e: SQLException) {
        if (e.sqlState != "23503") throw e // registro em uso (chave estrangeira)
        fail("Não é possível excluir este serviço (está em uso em agendamentos ou despesas).")
    }
    ok("Serviço excluído com sucesso!")
}
