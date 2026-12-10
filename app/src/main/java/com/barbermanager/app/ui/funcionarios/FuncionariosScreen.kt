package com.barbermanager.app.ui.funcionarios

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
import com.barbermanager.app.data.model.Funcionario
import com.barbermanager.app.data.model.FuncionarioInput
import com.barbermanager.app.ui.common.AppField
import com.barbermanager.app.ui.common.Avatar
import com.barbermanager.app.ui.common.CollectEvents
import com.barbermanager.app.ui.common.ConfirmDialog
import com.barbermanager.app.ui.common.FormSheet
import com.barbermanager.app.ui.common.ModuleScaffold
import com.barbermanager.app.ui.common.StateList
import com.barbermanager.app.ui.common.Tag
import com.barbermanager.app.ui.common.Validators
import com.barbermanager.app.ui.common.campo
import com.barbermanager.app.ui.common.rememberCrudUi

@Composable
fun FuncionariosScreen(onBack: () -> Unit, vm: FuncionariosViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val saving by vm.saving.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val ui = rememberCrudUi<Funcionario>()

    LaunchedEffect(Unit) { vm.load() }
    CollectEvents(vm.events, snackbar, ui)

    ModuleScaffold(
        title = "Funcionários",
        onBack = onBack,
        snackbar = snackbar,
        floatingActionButton = {
            FloatingActionButton(onClick = { ui.openNew() }) { Icon(Icons.Filled.Add, "Novo funcionário") }
        }
    ) { pad ->
        StateList(
            state = state,
            emptyText = "Nenhum funcionário cadastrado.\nToque em + para adicionar.",
            onRetry = { vm.load() },
            modifier = Modifier.padding(pad),
            key = { it.id }
        ) { f ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(f.nome)
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(f.nome, style = MaterialTheme.typography.titleMedium)
                        if (!f.especialidade.isNullOrBlank()) {
                            Text(f.especialidade, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            f.telefone + (if (!f.email.isNullOrBlank()) " · ${f.email}" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Tag("Comissão ${f.percentualComissao.campo().replace('.', ',')}%", MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { ui.openEdit(f) }) { Icon(Icons.Filled.Edit, "Editar") }
                    IconButton(onClick = { ui.toDelete = f }) {
                        Icon(Icons.Filled.Delete, "Excluir", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (ui.showForm) {
        FuncionarioForm(
            funcionario = ui.editing,
            saving = saving,
            error = ui.formError,
            onDismiss = { ui.close() },
            onSave = { input ->
                ui.formError = null
                vm.salvar(ui.editing?.id, input)
            }
        )
    }

    ui.toDelete?.let { f ->
        ConfirmDialog(
            title = "Excluir funcionário?",
            text = "${f.nome} será removido. Funcionários com agendamentos não podem ser excluídos.",
            onConfirm = { ui.clearDelete(); vm.excluir(f.id) },
            onDismiss = { ui.clearDelete() }
        )
    }
}

@Composable
private fun FuncionarioForm(
    funcionario: Funcionario?,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (FuncionarioInput) -> Unit
) {
    var nome by remember { mutableStateOf(funcionario?.nome ?: "") }
    var telefone by remember { mutableStateOf(funcionario?.telefone ?: "") }
    var email by remember { mutableStateOf(funcionario?.email ?: "") }
    var espec by remember { mutableStateOf(funcionario?.especialidade ?: "") }
    var comissao by remember { mutableStateOf(funcionario?.percentualComissao?.campo() ?: "") }
    var tentou by remember { mutableStateOf(false) }

    val comNum = Validators.dinheiro(comissao)
    val erroNome = if (nome.isBlank()) "Informe o nome" else null
    val erroTel = if (telefone.isBlank()) "Informe o telefone" else null
    val erroEmail = if (email.isNotBlank() && !Validators.emailValido(email.trim())) "E-mail inválido" else null
    val erroCom = if (comNum == null || comNum < 0 || comNum > 100) "Informe um valor entre 0 e 100" else null

    FormSheet(
        title = if (funcionario == null) "Novo funcionário" else "Editar funcionário",
        saving = saving,
        error = error,
        onDismiss = onDismiss,
        onSave = {
            tentou = true
            if (erroNome == null && erroTel == null && erroEmail == null && erroCom == null) {
                onSave(FuncionarioInput(nome.trim(), telefone.trim(), email.trim().ifEmpty { null }, espec.trim(), comNum!!))
            }
        }
    ) {
        AppField(nome, { nome = it }, "Nome *", error = if (tentou) erroNome else null, capitalization = KeyboardCapitalization.Words)
        AppField(telefone, { telefone = it }, "Telefone *", error = if (tentou) erroTel else null, keyboardType = KeyboardType.Phone)
        AppField(email, { email = it }, "E-mail", error = if (tentou) erroEmail else null, keyboardType = KeyboardType.Email)
        AppField(espec, { espec = it }, "Especialidade", capitalization = KeyboardCapitalization.Sentences)
        AppField(comissao, { comissao = it }, "Comissão (%) *", error = if (tentou) erroCom else null, keyboardType = KeyboardType.Decimal)
    }
}
