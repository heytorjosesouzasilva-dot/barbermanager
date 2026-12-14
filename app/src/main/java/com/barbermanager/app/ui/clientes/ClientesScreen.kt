package com.barbermanager.app.ui.clientes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barbermanager.app.data.model.Cliente
import com.barbermanager.app.data.model.ClienteInput
import com.barbermanager.app.ui.common.AppField
import com.barbermanager.app.ui.common.Avatar
import com.barbermanager.app.ui.common.CollectEvents
import com.barbermanager.app.ui.common.ConfirmDialog
import com.barbermanager.app.ui.common.FormSheet
import com.barbermanager.app.ui.common.ModuleScaffold
import com.barbermanager.app.ui.common.PickerField
import com.barbermanager.app.ui.common.StateList
import com.barbermanager.app.ui.common.Tag
import com.barbermanager.app.ui.common.Validators
import com.barbermanager.app.ui.common.abrirWhatsApp
import com.barbermanager.app.ui.common.br
import com.barbermanager.app.ui.common.brl
import com.barbermanager.app.ui.common.dataBr
import com.barbermanager.app.ui.common.discar
import com.barbermanager.app.ui.common.parseData
import com.barbermanager.app.ui.common.rememberCrudUi
import com.barbermanager.app.ui.common.showDatePicker
import java.time.LocalDate
import com.barbermanager.app.ui.theme.Gold
import com.barbermanager.app.ui.theme.InfoBlue
import com.barbermanager.app.ui.theme.WarningAmber

@Composable
fun ClientesScreen(onBack: () -> Unit, vm: ClientesViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val saving by vm.saving.collectAsStateWithLifecycle()
    val busca by vm.busca.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val ui = rememberCrudUi<Cliente>()
    val context = LocalContext.current

    LaunchedEffect(Unit) { vm.load() }
    CollectEvents(vm.events, snackbar, ui)

    ModuleScaffold(
        title = "Clientes",
        onBack = onBack,
        snackbar = snackbar,
        floatingActionButton = {
            FloatingActionButton(onClick = { ui.openNew() }) { Icon(Icons.Filled.Add, "Novo cliente") }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            AppField(
                value = busca,
                onValueChange = vm::onBusca,
                label = "Buscar (nome, telefone ou e-mail)",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                leading = { Icon(Icons.Filled.Search, contentDescription = null) }
            )
            Text(
                "Fidelidade: 1 ponto a cada R$ 10 pagos · 🥈 Prata a partir de 50 · 🥇 Ouro a partir de 100",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            StateList(
                state = state,
                emptyText = if (busca.isBlank()) "Nenhum cliente cadastrado.\nToque em + para adicionar." else "Nenhum cliente encontrado.",
                onRetry = { vm.load() },
                key = { it.id }
            ) { c ->
                ClienteCard(
                    c,
                    onEdit = { ui.openEdit(c) },
                    onDelete = { ui.toDelete = c },
                    onCall = { context.discar(c.telefone) },
                    onWhats = { context.abrirWhatsApp(c.telefone) }
                )
            }
        }
    }

    if (ui.showForm) {
        ClienteForm(
            cliente = ui.editing,
            saving = saving,
            error = ui.formError,
            onDismiss = { ui.close() },
            onSave = { input ->
                ui.formError = null
                vm.salvar(ui.editing?.id, input)
            }
        )
    }

    ui.toDelete?.let { c ->
        ConfirmDialog(
            title = "Excluir cliente?",
            text = "${c.nome} será removido. Clientes com agendamentos não podem ser excluídos.",
            onConfirm = { ui.clearDelete(); vm.excluir(c.id) },
            onDismiss = { ui.clearDelete() }
        )
    }
}

@Composable
private fun ClienteCard(
    c: Cliente,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCall: () -> Unit,
    onWhats: () -> Unit
) {
    val (emoji, cor) = when (c.nivel) {
        "Ouro" -> "🥇" to Gold
        "Prata" -> "🥈" to InfoBlue
        else -> "🥉" to WarningAmber
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Avatar(c.nome, cor)
                Text(
                    c.nome,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                )
                Tag("$emoji ${c.nivel}", cor)
            }
            Text(c.telefone, style = MaterialTheme.typography.bodyMedium)
            if (!c.email.isNullOrBlank()) {
                Text(c.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "${c.visitas} visita(s) · ${c.pontos} ponto(s) · ${c.gasto.brl()} gastos",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onCall) {
                    Icon(Icons.Filled.Call, contentDescription = null)
                    Text("  Ligar")
                }
                TextButton(onClick = onWhats) { Text("WhatsApp") }
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Editar") }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, "Excluir", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClienteForm(
    cliente: Cliente?,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (ClienteInput) -> Unit
) {
    val context = LocalContext.current
    var nome by remember { mutableStateOf(cliente?.nome ?: "") }
    var telefone by remember { mutableStateOf(cliente?.telefone ?: "") }
    var email by remember { mutableStateOf(cliente?.email ?: "") }
    var cpf by remember { mutableStateOf(cliente?.cpf ?: "") }
    var nascimento by remember { mutableStateOf(cliente?.dataNascimento?.take(10) ?: "") }
    var tentou by remember { mutableStateOf(false) }

    val cpfDigitos = cpf.filter { it.isDigit() }
    val erroNome = if (nome.isBlank()) "Informe o nome" else null
    val erroTel = if (telefone.isBlank()) "Informe o telefone" else null
    val erroEmail = if (email.isNotBlank() && !Validators.emailValido(email.trim())) "E-mail inválido" else null
    val erroCpf = when {
        cpfDigitos.isEmpty() -> "Informe o CPF"
        !Validators.cpfValido(cpfDigitos) -> "CPF inválido"
        else -> null
    }
    val valido = erroNome == null && erroTel == null && erroEmail == null && erroCpf == null

    FormSheet(
        title = if (cliente == null) "Novo cliente" else "Editar cliente",
        saving = saving,
        error = error,
        onDismiss = onDismiss,
        onSave = {
            tentou = true
            if (valido) {
                onSave(
                    ClienteInput(
                        nome = nome.trim(),
                        telefone = telefone.trim(),
                        email = email.trim().ifEmpty { null },
                        cpf = cpfDigitos.ifEmpty { null },
                        dataNascimento = nascimento.ifEmpty { null }
                    )
                )
            }
        }
    ) {
        AppField(nome, { nome = it }, "Nome *", error = if (tentou) erroNome else null, capitalization = KeyboardCapitalization.Words)
        AppField(telefone, { telefone = it }, "Telefone *", error = if (tentou) erroTel else null, keyboardType = KeyboardType.Phone)
        AppField(email, { email = it }, "E-mail", error = if (tentou) erroEmail else null, keyboardType = KeyboardType.Email)
        AppField(cpf, { if (it.length <= 14) cpf = it }, "CPF *", error = if (tentou) erroCpf else null, keyboardType = KeyboardType.Number)
        PickerField(
            value = if (nascimento.isEmpty()) "" else dataBr(nascimento),
            label = "Data de nascimento",
            onClick = {
                // abre em 2000 (e não no mês atual) e bloqueia datas futuras
                showDatePicker(context, parseData(nascimento), padrao = LocalDate.of(2000, 1, 1), ateHoje = true) {
                    nascimento = it.toString()
                }
            },
            trailing = if (nascimento.isNotEmpty()) {
                { IconButton(onClick = { nascimento = "" }) { Icon(Icons.Filled.Clear, "Limpar data") } }
            } else null
        )
    }
}
