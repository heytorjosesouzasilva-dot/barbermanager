package com.barbermanager.app.data.backend

import com.barbermanager.app.data.model.Resposta
import java.sql.PreparedStatement
import java.sql.Types
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

/*
 * Funções de apoio (equivalente ao lib.php):
 * consultas preparadas, respostas, erros e validações.
 */

/** Erro com mensagem pronta para o usuário (igual ao ApiError do PHP). */
class ErroApp(mensagem: String) : Exception(mensagem)

fun fail(mensagem: String): Nothing = throw ErroApp(mensagem)

fun ok(mensagem: String, id: Int? = null) = Resposta(mensagem, id)

/* ------------------------------------------------- consultas preparadas    */
/** Uma linha do resultado: coluna -> valor (igual ao fetch_all(MYSQLI_ASSOC)). */
typealias Linha = Map<String, String?>

private fun executar(sql: String, params: List<Any?>): PreparedStatement {
    val st = Banco.db().prepareStatement(sql)
    params.forEachIndexed { i, v ->
        val n = i + 1
        when (v) {
            null -> st.setNull(n, Types.NULL)
            is Boolean -> st.setString(n, if (v) "1" else "0") // serve para coluna SMALLINT ou BOOLEAN
            is Int -> st.setInt(n, v)
            is Double -> st.setDouble(n, v)
            else -> st.setString(n, v.toString())
        }
    }
    return st
}

fun linhas(sql: String, params: List<Any?> = emptyList()): List<Linha> =
    executar(sql, params).use { st ->
        st.executeQuery().use { rs ->
            val meta = rs.metaData
            val saida = mutableListOf<Linha>()
            while (rs.next()) {
                val linha = LinkedHashMap<String, String?>()
                for (i in 1..meta.columnCount) {
                    var v = rs.getString(i)
                    if (v != null && (meta.columnType(i) == Types.TIMESTAMP)) v = v.take(19) // tira o ".0"
                    linha[meta.getColumnLabel(i)] = v
                }
                saida.add(linha)
            }
            saida
        }
    }

private fun java.sql.ResultSetMetaData.columnType(i: Int) = getColumnType(i)

fun linha(sql: String, params: List<Any?> = emptyList()): Linha? = linhas(sql, params).firstOrNull()

/** INSERT/UPDATE/DELETE. Devolve quantas linhas foram afetadas. */
fun escrever(sql: String, params: List<Any?> = emptyList()): Int =
    executar(sql, params).use { it.executeUpdate() }

/** Id gerado pelo último INSERT (igual ao ultimo_id() do PHP). */
fun ultimoId(): Int = linha("SELECT lastval() AS id")!!.int("id")

fun <T> transacao(fn: () -> T): T {
    val c = Banco.db()
    c.autoCommit = false
    try {
        val r = fn()
        c.commit()
        return r
    } catch (e: Throwable) {
        c.rollback()
        throw e
    } finally {
        c.autoCommit = true
    }
}

/** "?, ?, ?" para usar em IN (...). */
fun marcas(qtd: Int) = List(qtd) { "?" }.joinToString(", ")

/* Leitura dos valores de uma linha (como os (int), (float) do PHP) */
fun Linha.int(k: String): Int = when (this[k]) {
    "t", "true" -> 1
    "f", "false" -> 0
    else -> this[k]?.toDoubleOrNull()?.toInt() ?: 0
}
fun Linha.float(k: String): Double = this[k]?.toDoubleOrNull() ?: 0.0
fun Linha.texto(k: String): String = this[k] ?: ""
fun Linha.textoOuNull(k: String): String? = this[k]

/* ------------------------------------------------------------ validações   */
fun cpfValido(cpf: String): Boolean {
    if (!Regex("^\\d{11}$").matches(cpf) || cpf.all { it == cpf[0] }) return false
    for (t in 9..10) {
        var soma = 0
        for (i in 0 until t) soma += (cpf[i] - '0') * ((t + 1) - i)
        if ((cpf[t] - '0') != ((10 * soma) % 11) % 10) return false
    }
    return true
}

fun emailValido(email: String) = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email)

private val FMT_DATA = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT)
private val FMT_DATA_HORA = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT)
private val FMT_DATA_HORA_S = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT)
private val FMT_BANCO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:00")
private val FMT_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

fun lerDataHora(txt: String): LocalDateTime? {
    val t = txt.trim().replace('T', ' ')
    for (fmt in listOf(FMT_DATA_HORA, FMT_DATA_HORA_S)) {
        try { return LocalDateTime.parse(t, fmt) } catch (e: Exception) { }
    }
    return null
}

/** Aceita "2026-12-11 14:30", "2026-12-11T14:30" ou com segundos; devolve "2026-12-11 14:30:00". */
fun dataHoraValida(txt: String?, msg: String = "Data e hora inválidas."): String =
    lerDataHora(txt ?: "")?.format(FMT_BANCO) ?: fail(msg)

fun dataValida(txt: String?, msg: String = "Data inválida."): String {
    val t = txt?.trim() ?: ""
    try { LocalDate.parse(t, FMT_DATA) } catch (e: Exception) { fail(msg) }
    return t
}

/** "2026-12" -> "2026-12-01" (mês inválido vira o mês atual). */
fun mesParam(mes: String?): String {
    val m = if (mes != null && Regex("^\\d{4}-(0[1-9]|1[0-2])$").matches(mes)) mes else YearMonth.now().toString()
    return "$m-01"
}

/** "2026-12-11 14:30:00" -> "11/12/2026 14:30" (igual ao date('d/m/Y H:i') do PHP). */
fun dataHoraBr(txt: String): String = lerDataHora(txt)?.format(FMT_BR) ?: txt

fun LocalDateTime.banco(): String = format(FMT_BANCO)

fun hoje(): String = LocalDate.now().toString()
