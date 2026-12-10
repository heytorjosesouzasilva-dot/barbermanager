package com.barbermanager.app.ui.servicos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barbermanager.app.data.model.Servico
import com.barbermanager.app.data.model.ServicoInput
import com.barbermanager.app.ui.common.AppField
import com.barbermanager.app.ui.common.CollectEvents
import com.barbermanager.app.ui.common.ConfirmDialog
import com.barbermanager.app.ui.common.FormSheet
import com.barbermanager.app.ui.common.ModuleScaffold
import com.barbermanager.app.ui.common.StateList
import com.barbermanager.app.ui.common.Tag
import com.barbermanager.app.ui.common.Validators
import com.barbermanager.app.ui.common.brl
import com.barbermanager.app.ui.common.campo
import com.barbermanager.app.ui.common.rememberCrudUi
import com.barbermanager.app.ui.theme.SuccessGreen

@Composable
fun ServicosScreen(onBack: () -> Unit, vm: ServicosViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val saving by vm.saving.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val ui = rememberCrudUi<Servico>()

    LaunchedEffect(Unit) { vm.load() }
    CollectEvents(vm.events, snackbar, ui)

    ModuleScaffold(
        title = "Serviços",
        onBack = onBack,
        snackbar = snackbar,
        floatingActionButton = {
            FloatingActionButton(onClick = { ui.openNew() }) { Icon(Icons.Filled.Add, "Novo serviço") }
        }
    ) { pad ->
        StateList(
            state = state,
            emptyText = "Nenhum serviço cadastrado.\nToque em + para adicionar.",
            onRetry = { vm.load() },
            modifier = Modifier.padding(pad),
            key = { it.id }
        ) { s ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.nome, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${s.precoBase.brl()} · ${s.duracaoMinutos} min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Tag(if (s.ativo) "Ativo" else "Inativo", if (s.ativo) SuccessGreen else MaterialTheme.colorScheme.outline)
                    }
                    IconButton(onClick = { ui.openEdit(s) }) { Icon(Icons.Filled.Edit, "Editar") }
                    IconButton(onClick = { ui.toDelete = s }) {
                        Icon(Icons.Filled.Delete, "Excluir", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (ui.showForm) {
        ServicoForm(
            servico = ui.editing,
            saving = saving,
            error = ui.formError,
            onDismiss = { ui.close() },
            onSave = { input ->
                ui.formError = null
                vm.salvar(ui.editing?.id, input)
            }
        )
    }

    ui.toDelete?.let { s ->
        ConfirmDialog(
            title = "Excluir serviço?",
            text = "${s.nome} será removido. Serviços usados em agendamentos não podem ser excluídos (marque como inativo).",
            onConfirm = { ui.clearDelete(); vm.excluir(s.id) },
            onDismiss = { ui.clearDelete() }
        )
    }
}

@Composable
private fun ServicoForm(
    servico: Servico?,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (ServicoInput) -> Unit
) {
    var nome by remember { mutableStateOf(servico?.nome ?: "") }
    var preco by remember { mutableStateOf(servico?.precoBase?.campo() ?: "") }
    var duracao by remember { mutableStateOf(servico?.duracaoMinutos?.toString() ?: "30") }
    var ativo by remember { mutableStateOf(servico?.ativo ?: true) }
    var tentou by remember { mutableStateOf(false) }

    val precoNum = Validators.dinheiro(preco)
    val duracaoNum = duracao.toIntOrNull()
    val erroNome = if (nome.isBlank()) "Informe o nome" else null
    val erroPreco = if (precoNum == null || precoNum < 0) "Informe um preço válido" else null
    val erroDuracao = if (duracaoNum == null || duracaoNum < 1 || duracaoNum > 600) "Entre 1 e 600 minutos" else null

    FormSheet(
        title = if (servico == null) "Novo serviço" else "Editar serviço",
        saving = saving,
        error = error,
        onDismiss = onDismiss,
        onSave = {
            tentou = true
            if (erroNome == null && erroPreco == null && erroDuracao == null) {
                onSave(ServicoInput(nome.trim(), precoNum!!, duracaoNum!!, ativo))
            }
        }
    ) {
        AppField(nome, { nome = it }, "Nome do serviço *", error = if (tentou) erroNome else null, capitalization = KeyboardCapitalization.Sentences)
        AppField(preco, { preco = it }, "Preço base (R$) *", error = if (tentou) erroPreco else null, keyboardType = KeyboardType.Decimal)
        AppField(duracao, { duracao = it.filter { c -> c.isDigit() } }, "Duração (minutos) *", error = if (tentou) erroDuracao else null, keyboardType = KeyboardType.Number)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Serviço ativo", modifier = Modifier.weight(1f))
            Switch(checked = ativo, onCheckedChange = { ativo = it })
        }
    }
}
