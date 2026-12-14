package com.barbermanager.app.ui.common

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PT_BR = Locale("pt", "BR")
private val FMT_DATA_HORA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
private val FMT_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val FMT_DATA_HORA_API = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

/* ------------------------------------------------------------- formatação */
fun Double.brl(): String = NumberFormat.getCurrencyInstance(PT_BR).format(this)

/** Número com ponto decimal e 2 casas (para preencher campos de edição). */
fun Double.campo(): String = String.format(Locale.US, "%.2f", this)

fun parseDataHora(s: String?): LocalDateTime? =
    if (s.isNullOrBlank()) null else try { LocalDateTime.parse(s.trim().replace(' ', 'T')) } catch (e: Exception) { null }

fun parseData(s: String?): LocalDate? =
    if (s.isNullOrBlank()) null else try { LocalDate.parse(s.trim().take(10)) } catch (e: Exception) { null }

fun dataHoraBr(s: String?): String = parseDataHora(s)?.format(FMT_DATA_HORA_BR) ?: (s ?: "-")
fun dataBr(s: String?): String = parseData(s)?.format(FMT_DATA_BR) ?: (s ?: "-")
fun LocalDateTime.br(): String = format(FMT_DATA_HORA_BR)
fun LocalDate.br(): String = format(FMT_DATA_BR)
fun LocalDateTime.api(): String = format(FMT_DATA_HORA_API)

/* ------------------------------------------------------------- validação */
object Validators {
    fun emailValido(email: String) = com.barbermanager.app.data.backend.emailValido(email)

    /** Mesmo algoritmo do cpf_valido() do PHP (fica em data/backend/Lib.kt). Recebe só dígitos. */
    fun cpfValido(cpf: String) = com.barbermanager.app.data.backend.cpfValido(cpf)

    /** Aceita "35,50" ou "35.50". Devolve null se não for número. */
    fun dinheiro(txt: String): Double? = txt.trim().replace(',', '.').toDoubleOrNull()
}

/* ------------------------------------------------- recursos do dispositivo */
/** Abre o discador com o número já preenchido (não precisa de permissão). */
fun Context.discar(telefone: String) {
    try {
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(telefone))))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, "Este aparelho não tem discador.", Toast.LENGTH_SHORT).show()
    }
}

/** Abre uma conversa no WhatsApp (app ou navegador) via link wa.me. */
fun Context.abrirWhatsApp(telefone: String) {
    var digitos = telefone.filter { it.isDigit() }
    if (digitos.length in 10..11) digitos = "55$digitos"
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digitos")))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, "Não foi possível abrir o WhatsApp.", Toast.LENGTH_SHORT).show()
    }
}

/* --------------------------------------------------------------- pickers */
fun showDatePicker(
    context: Context,
    inicial: LocalDate?,
    padrao: LocalDate = LocalDate.now(),   // data que aparece quando o campo está vazio
    ateHoje: Boolean = false,              // true = não deixa escolher data futura
    onPicked: (LocalDate) -> Unit
) {
    val base = inicial ?: padrao
    val dialog = DatePickerDialog(
        context,
        { _, ano, mes, dia -> onPicked(LocalDate.of(ano, mes + 1, dia)) },
        base.year, base.monthValue - 1, base.dayOfMonth
    )
    if (ateHoje) dialog.datePicker.maxDate = System.currentTimeMillis()
    dialog.show()
}

fun showDateTimePicker(context: Context, inicial: LocalDateTime?, onPicked: (LocalDateTime) -> Unit) {
    val base = inicial ?: LocalDateTime.now().withMinute(0).withSecond(0).withNano(0).plusHours(1)
    DatePickerDialog(
        context,
        { _, ano, mes, dia ->
            TimePickerDialog(
                context,
                { _, hora, minuto -> onPicked(LocalDateTime.of(ano, mes + 1, dia, hora, minuto)) },
                base.hour, base.minute, true
            ).show()
        },
        base.year, base.monthValue - 1, base.dayOfMonth
    ).show()
}

/* ----------------------------------------------------- constantes de domínio */
val STATUS_AGENDAMENTO = listOf("agendado", "confirmado", "concluido", "cancelado", "faltou")
val STATUS_ROTULO = mapOf(
    "agendado" to "Agendado",
    "confirmado" to "Confirmado",
    "concluido" to "Concluído",
    "cancelado" to "Cancelado",
    "faltou" to "Faltou"
)
val FORMAS_PAGAMENTO = listOf("dinheiro", "pix", "cartao_debito", "cartao_credito")
val FORMA_ROTULO = mapOf(
    "dinheiro" to "Dinheiro",
    "pix" to "PIX",
    "cartao_debito" to "Cartão de débito",
    "cartao_credito" to "Cartão de crédito"
)
