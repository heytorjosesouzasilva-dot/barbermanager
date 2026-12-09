package com.barbermanager.app.data.backend

import android.database.Cursor
import android.database.sqlite.SQLiteStatement
import android.util.Patterns
import com.barbermanager.app.data.model.Resposta
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

/*
 * Funções de apoio (equivalente ao lib.php):
 * consultas, respostas, erros e validações.
 */

/** Erro com mensagem pronta para o usuário (igual ao ApiError do PHP). */
class ErroApp(mensagem: String) : Exception(mensagem)

fun fail(mensagem: String): Nothing = throw ErroApp(mensagem)

fun ok(mensagem: String, id: Int? = null) = Resposta(mensagem, id)

/* ------------------------------------------------------- consultas         */
/** Uma linha do resultado: coluna -> valor (igual ao fetch_all(MYSQLI_ASSOC)). */
typealias Linha = Map<String, Any?>

fun linhas(sql: String, params: List<Any?> = emptyList()): List<Linha> {
    val args = params.map { if (it is Boolean) (if (it) "1" else "0") else it.toString() }.toTypedArray()
    Banco.db.rawQuery(sql, args).use { c ->
        val saida = mutableListOf<Linha>()
        while (c.moveToNext()) {
            val linha = LinkedHashMap<String, Any?>()
            for (i in 0 until c.columnCount) {
                linha[c.getColumnName(i)] = when (c.getType(i)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> c.getLong(i)
                    Cursor.FIELD_TYPE_FLOAT -> c.getDouble(i)
                    else -> c.getString(i)
                }
            }
            saida.add(linha)
        }
        return saida
    }
}

fun linha(sql: String, params: List<Any?> = emptyList()): Linha? = linhas(sql, params).firstOrNull()

/** INSERT/UPDATE/DELETE. Devolve quantas linhas foram afetadas. */
fun escrever(sql: String, params: List<Any?> = emptyList()): Int =
    Banco.db.compileStatement(sql).use { st -> bind(st, params); st.executeUpdateDelete() }

/** INSERT que devolve o id criado (escrever + ultimo_id do PHP). */
fun inserir(sql: String, params: List<Any?> = emptyList()): Int =
    Banco.db.compileStatement(sql).use { st -> bind(st, params); st.executeInsert().toInt() }

private fun bind(st: SQLiteStatement, params: List<Any?>) {
    params.forEachIndexed { i, v ->
        val n = i + 1
        when (v) {
            null -> st.bindNull(n)
            is Boolean -> st.bindLong(n, if (v) 1 else 0)
            is Int -> st.bindLong(n, v.toLong())
            is Long -> st.bindLong(n, v)
            is Double -> st.bindDouble(n, v)
            else -> st.bindString(n, v.toString())
        }
    }
}

fun <T> transacao(fn: () -> T): T {
    val db = Banco.db
    db.beginTransaction()
    try {
        val r = fn()
        db.setTransactionSuccessful()
        return r
    } finally {
        db.endTransaction()
    }
}

/** "?, ?, ?" para usar em IN (...). */
fun marcas(qtd: Int) = List(qtd) { "?" }.joinToString(", ")

/* Leitura dos valores de uma linha (como os (int), (float) do PHP) */
fun Linha.int(k: String): Int = (this[k] as? Number)?.toInt() ?: this[k]?.toString()?.toIntOrNull() ?: 0
fun Linha.float(k: String): Double = (this[k] as? Number)?.toDouble() ?: this[k]?.toString()?.toDoubleOrNull() ?: 0.0
fun Linha.texto(k: String): String = this[k]?.toString() ?: ""
fun Linha.textoOuNull(k: String): String? = this[k]?.toString()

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

fun emailValido(email: String) = Patterns.EMAIL_ADDRESS.matcher(email).matches()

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
