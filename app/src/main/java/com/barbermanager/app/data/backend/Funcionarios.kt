package com.barbermanager.app.data.backend

import java.sql.SQLException
import com.barbermanager.app.data.model.Funcionario
import com.barbermanager.app.data.model.FuncionarioInput

/* Funcionários (barbeiros) — equivalente ao routes/funcionarios.php (GET, POST, PUT, DELETE) */

fun funcionarioDados(b: FuncionarioInput): FuncionarioInput {
    val nome = b.nome.trim()
    val tel = b.telefone.trim()
    val email = b.email?.trim() ?: ""
    val espec = b.especialidade.trim()
    val com = b.percentualComissao

    if (nome == "" || nome.length > 100) fail("Informe o nome (até 100 caracteres).")
    if (tel == "" || tel.length > 20) fail("Informe o telefone (até 20 caracteres).")
    if (email != "" && (email.length > 120 || !emailValido(email))) fail("E-mail inválido.")
    if (espec.length > 100) fail("Especialidade muito longa (até 100 caracteres).")
    if (com < 0 || com > 100) fail("A comissão deve ficar entre 0 e 100%.")
    return FuncionarioInput(nome, tel, email.ifEmpty { null }, espec, com)
}

fun funcionariosGet(): List<Funcionario> =
    linhas("""SELECT p.id_pessoa AS id, p.nome, p.telefone, p.email, b.percentual_comissao, b.especialidade
              FROM pessoa p INNER JOIN barbeiro b ON b.id = p.id_pessoa ORDER BY p.nome""").map { f ->
        Funcionario(
            id = f.int("id"),
            nome = f.texto("nome"),
            telefone = f.texto("telefone"),
            email = f.textoOuNull("email"),
            especialidade = f.textoOuNull("especialidade"),
            percentualComissao = f.float("percentual_comissao")
        )
    }

fun funcionariosPost(b: FuncionarioInput) = run {
    val (nome, tel, email, espec, com) = funcionarioDados(b)
    val novo = transacao {
        escrever("INSERT INTO pessoa (nome, telefone, email) VALUES (?, ?, ?)", listOf(nome, tel, email))
        val novo = ultimoId()
        escrever("INSERT INTO barbeiro (id, percentual_comissao, especialidade) VALUES (?, ?, ?)", listOf(novo, com, espec))
        novo
    }
    ok("Funcionário cadastrado com sucesso!", novo)
}

fun funcionariosPut(id: Int, b: FuncionarioInput) = run {
    if (linha("SELECT id FROM barbeiro WHERE id = ?", listOf(id)) == null) fail("Funcionário não encontrado.")
    val (nome, tel, email, espec, com) = funcionarioDados(b)
    transacao {
        escrever("UPDATE pessoa SET nome = ?, telefone = ?, email = ? WHERE id_pessoa = ?", listOf(nome, tel, email, id))
        escrever("UPDATE barbeiro SET percentual_comissao = ?, especialidade = ? WHERE id = ?", listOf(com, espec, id))
    }
    ok("Funcionário atualizado com sucesso!", id)
}

fun funcionariosDelete(id: Int) = run {
    try {
        transacao {
            escrever("DELETE FROM barbeiro WHERE id = ?", listOf(id))
            escrever("DELETE FROM pessoa WHERE id_pessoa = ? AND NOT EXISTS (SELECT 1 FROM cliente WHERE id = ?)", listOf(id, id))
        }
    } catch (e: SQLException) {
        if (e.sqlState != "23503") throw e // registro em uso (chave estrangeira)
        fail("Este funcionário possui agendamentos vinculados e não pode ser excluído.")
    }
    ok("Funcionário excluído com sucesso!")
}
