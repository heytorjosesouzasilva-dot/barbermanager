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

    if (nome == "" || nome.length > 100) fail("Informe o nome (até 100 caracteres).")
    if (tel == "" || tel.length > 20) fail("Informe o telefone (até 20 caracteres).")
    if (email != "" && (email.length > 120 || !emailValido(email))) fail("E-mail inválido.")
    if (cpf != "" && !cpfValido(cpf)) fail("CPF inválido.")
    if (nasc != "") {
        dataValida(nasc, "Data de nascimento inválida.")
        if (nasc > hoje()) fail("Data de nascimento inválida.")
    }
    // campos opcionais vazios viram NULL (a UNIQUE não aceita dois vazios)
    return ClienteInput(nome, tel, email.ifEmpty { null }, cpf.ifEmpty { null }, nasc.ifEmpty { null })
}

fun clientesGet(busca: String?): List<Cliente> {
    var sql = """SELECT p.id_pessoa AS id, p.nome, p.telefone, p.email, c.cpf, c.data_nascimento,
                        COALESCE(f.gasto, 0) AS gasto, COALESCE(f.visitas, 0) AS visitas
                 FROM pessoa p
                 INNER JOIN cliente c ON c.id = p.id_pessoa
                 LEFT JOIN (
                     SELECT a.id_cliente, SUM(pg.valor_pago) AS gasto, COUNT(*) AS visitas
                     FROM agendamento a
                     INNER JOIN pagamento pg ON pg.id_agendamento = a.id_agendamento
                     WHERE a.status <> 'cancelado'
                     GROUP BY a.id_cliente
                 ) f ON f.id_cliente = c.id """
    var params = listOf<Any?>()
    val b = busca?.trim() ?: ""
    if (b != "") {
        sql += "WHERE p.nome ILIKE ? OR p.telefone ILIKE ? OR p.email ILIKE ? "
        val like = "%$b%"
        params = listOf(like, like, like)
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

fun clientesPost(b: ClienteInput) = run {
    val (nome, tel, email, cpf, nasc) = clienteDados(b)
    val novo = transacao {
        escrever("INSERT INTO pessoa (nome, telefone, email) VALUES (?, ?, ?)", listOf(nome, tel, email))
        val novo = ultimoId()
        escrever("INSERT INTO cliente (id, cpf, data_nascimento) VALUES (?, ?, ?)", listOf(novo, cpf, nasc))
        novo
    }
    ok("Cliente cadastrado com sucesso!", novo)
}

fun clientesPut(id: Int, b: ClienteInput) = run {
    if (linha("SELECT id FROM cliente WHERE id = ?", listOf(id)) == null) fail("Cliente não encontrado.")
    val (nome, tel, email, cpf, nasc) = clienteDados(b)
    transacao {
        escrever("UPDATE pessoa SET nome = ?, telefone = ?, email = ? WHERE id_pessoa = ?", listOf(nome, tel, email, id))
        escrever("UPDATE cliente SET cpf = ?, data_nascimento = ? WHERE id = ?", listOf(cpf, nasc, id))
    }
    ok("Cliente atualizado com sucesso!", id)
}

fun clientesDelete(id: Int) = run {
    try {
        transacao {
            escrever("DELETE FROM cliente WHERE id = ?", listOf(id))
            escrever("DELETE FROM pessoa WHERE id_pessoa = ? AND NOT EXISTS (SELECT 1 FROM barbeiro WHERE id = ?)", listOf(id, id))
        }
    } catch (e: SQLException) {
        if (e.sqlState != "23503") throw e // registro em uso (chave estrangeira)
        fail("Este cliente possui agendamentos vinculados e não pode ser excluído.")
    }
    ok("Cliente excluído com sucesso!")
}
