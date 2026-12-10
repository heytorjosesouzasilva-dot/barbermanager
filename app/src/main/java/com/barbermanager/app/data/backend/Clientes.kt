package com.barbermanager.app.data.backend

import java.sql.SQLException
import com.barbermanager.app.data.model.Cliente
import com.barbermanager.app.data.model.ClienteInput

/* Clientes — equivalente ao routes/clientes.php (GET, POST, PUT, DELETE) */

// Regras do programa de fidelidade
const val REAIS_POR_PONTO = 10
const val PONTOS_PRATA = 50
const val PONTOS_OURO = 100

fun nivelFidelidade(pontos: Int): String {
    if (pontos >= PONTOS_OURO) return "Ouro"
    if (pontos >= PONTOS_PRATA) return "Prata"
    return "Bronze"
}

fun clienteDados(b: ClienteInput): ClienteInput {
    val nome = b.nome.trim()
    val tel = b.telefone.trim()
    val email = b.email?.trim() ?: ""
    val cpf = (b.cpf ?: "").filter { it.isDigit() }
    val nasc = b.dataNascimento?.trim() ?: ""

    if (nome == "" || nome.length > 150) fail("Informe o nome (até 150 caracteres).")
    if (tel == "" || tel.length > 20) fail("Informe o telefone (até 20 caracteres).")
    if (email != "" && (email.length > 100 || !emailValido(email))) fail("E-mail inválido.")
    if (cpf == "") fail("Informe o CPF.")
    if (!cpfValido(cpf)) fail("CPF inválido.")
    if (nasc != "") {
        dataValida(nasc, "Data de nascimento inválida.")
        if (nasc > hoje()) fail("Data de nascimento inválida.")
    }
    // e-mail e data vazios viram NULL (a UNIQUE do e-mail não aceita dois vazios)
    return ClienteInput(nome, tel, email.ifEmpty { null }, cpf, nasc.ifEmpty { null })
}

fun clientesGet(busca: String?): List<Cliente> {
    var sql = """SELECT c.id_cliente AS id, p.nome, p.telefone, p.email, c.cpf, c.data_nascimento,
                        COALESCE(f.gasto, 0) AS gasto, COALESCE(f.visitas, 0) AS visitas
                 FROM cliente c
                 INNER JOIN pessoa p ON p.id_pessoa = c.fk_pessoa_id_pessoa
                 LEFT JOIN (
                     SELECT a.fk_cliente_id_cliente AS id_cliente, SUM(pg.valor_pago) AS gasto, COUNT(*) AS visitas
                     FROM agendamento a
                     INNER JOIN pagamento pg ON pg.fk_agendamento_id_agendamento = a.id_agendamento
                     WHERE a.status <> 'cancelado'
                     GROUP BY a.fk_cliente_id_cliente
                 ) f ON f.id_cliente = c.id_cliente """
    var params = listOf<Any?>()
    val b = busca?.trim() ?: ""
    if (b != "") {
        sql += "WHERE p.nome ILIKE ? OR p.telefone ILIKE ? OR p.email ILIKE ? OR c.cpf ILIKE ? "
        val like = "%$b%"
        params = listOf(like, like, like, like)
    }
    sql += "ORDER BY p.nome"

    return linhas(sql, params).map { r ->
        val pontos = (r.float("gasto") / REAIS_POR_PONTO).toInt()
        Cliente(
            id = r.int("id"),
            nome = r.texto("nome"),
            telefone = r.texto("telefone"),
            email = r.textoOuNull("email"),
            cpf = r.textoOuNull("cpf"),
            dataNascimento = r.textoOuNull("data_nascimento"),
            visitas = r.int("visitas"),
            gasto = r.float("gasto"),
            pontos = pontos,
            nivel = nivelFidelidade(pontos)
        )
    }
}

/** id_pessoa ligado ao cliente (ou null se o cliente não existe). */
fun pessoaDoCliente(idCliente: Int): Int? =
    linha("SELECT fk_pessoa_id_pessoa FROM cliente WHERE id_cliente = ?", listOf(idCliente))?.int("fk_pessoa_id_pessoa")

fun clientesPost(b: ClienteInput) = run {
    val (nome, tel, email, cpf, nasc) = clienteDados(b)
    val novo = transacao {
        escrever("INSERT INTO pessoa (nome, telefone, email) VALUES (?, ?, ?)", listOf(nome, tel, email))
        val idPessoa = ultimoId()
        escrever("INSERT INTO cliente (cpf, data_nascimento, fk_pessoa_id_pessoa) VALUES (?, ?, ?)", listOf(cpf, nasc, idPessoa))
        ultimoId()
    }
    ok("Cliente cadastrado com sucesso!", novo)
}

fun clientesPut(id: Int, b: ClienteInput) = run {
    val idPessoa = pessoaDoCliente(id) ?: fail("Cliente não encontrado.")
    val (nome, tel, email, cpf, nasc) = clienteDados(b)
    transacao {
        escrever("UPDATE pessoa SET nome = ?, telefone = ?, email = ? WHERE id_pessoa = ?", listOf(nome, tel, email, idPessoa))
        escrever("UPDATE cliente SET cpf = ?, data_nascimento = ? WHERE id_cliente = ?", listOf(cpf, nasc, id))
    }
    ok("Cliente atualizado com sucesso!", id)
}

fun clientesDelete(id: Int) = run {
    val idPessoa = pessoaDoCliente(id) ?: fail("Cliente não encontrado.")
    try {
        transacao {
            escrever("DELETE FROM cliente WHERE id_cliente = ?", listOf(id))
            // a pessoa só é apagada se ela não for também um barbeiro
            escrever("DELETE FROM pessoa WHERE id_pessoa = ? AND NOT EXISTS (SELECT 1 FROM barbeiro WHERE fk_pessoa_id_pessoa = ?)",
                     listOf(idPessoa, idPessoa))
        }
    } catch (e: SQLException) {
        if (e.sqlState != "23503") throw e // registro em uso (chave estrangeira)
        fail("Este cliente possui agendamentos vinculados e não pode ser excluído.")
    }
    ok("Cliente excluído com sucesso!")
}
