package com.barbermanager.app.ui.agendamentos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barbermanager.app.data.model.Agendamento
import com.barbermanager.app.data.model.AgendamentoInput
import com.barbermanager.app.ui.common.CollectEvents
import com.barbermanager.app.ui.common.ConfirmDialog
import com.barbermanager.app.ui.common.DropdownField
import com.barbermanager.app.ui.common.FormSheet
import com.barbermanager.app.ui.common.ModuleScaffold
import com.barbermanager.app.ui.common.PickerField
import com.barbermanager.app.ui.common.STATUS_AGENDAMENTO
import com.barbermanager.app.ui.common.STATUS_ROTULO
import com.barbermanager.app.ui.common.StateList
import com.barbermanager.app.ui.common.Tag
import com.barbermanager.app.ui.common.api
import com.barbermanager.app.ui.common.br
import com.barbermanager.app.ui.common.brl
import com.barbermanager.app.ui.common.dataHoraBr
import com.barbermanager.app.ui.common.parseDataHora
import com.barbermanager.app.ui.common.rememberCrudUi
import com.barbermanager.app.ui.common.showDatePicker
import com.barbermanager.app.ui.common.showDateTimePicker
import com.barbermanager.app.ui.theme.DangerRed
import com.barbermanager.app.ui.theme.Gold
import com.barbermanager.app.ui.theme.InfoBlue
import com.barbermanager.app.ui.theme.SuccessGreen
import com.barbermanager.app.ui.theme.WarningAmber
import java.time.LocalDateTime

private fun corStatus(s: String): Color = when (s) {
    "agendado" -> InfoBlue
    "confirmado" -> Gold
    "concluido" -> SuccessGreen
    "cancelado" -> DangerRed
    else -> WarningAmber
}

@Composable
fun AgendamentosScreen(onBack: () -> Unit, vm: AgendamentosViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val saving by vm.saving.collectAsStateWithLifecycle()
    val filtroData by vm.data.collectAsStateWithLifecycle()
    val filtroStatus by vm.status.collectAsStateWithLifecycle()
    val lookups by vm.lookups.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val ui = rememberCrudUi<Agendamento>()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.load()
        vm.loadLookups()
    }
    CollectEvents(vm.events, snackbar, ui)

    ModuleScaffold(
        title = "Agendamentos",
        onBack = onBack,
        snackbar = snackbar,
        floatingActionButton = {
            FloatingActionButton(onClick = { ui.openNew() }) { Icon(Icons.Filled.Add, "Novo agendamento") }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            PickerField(
                value = filtroData?.br() ?: "",
                label = "Filtrar por data",
                onClick = { showDatePicker(context, filtroData) { vm.filtrarData(it) } },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                trailing = if (filtroData != null) {
                    { IconButton(onClick = { vm.filtrarData(null) }) { Icon(Icons.Filled.Clear, "Limpar filtro de data") } }
                } else null
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = filtroStatus == null, onClick = { vm.filtrarStatus(null) }, label = { Text("Todos") })
                STATUS_AGENDAMENTO.forEach { s ->
                    FilterChip(
                        selected = filtroStatus == s,
                        onClick = { vm.filtrarStatus(if (filtroStatus == s) null else s) },
                        label = { Text(STATUS_ROTULO[s] ?: s) }
                    )
                }
            }
            StateList(
                state = state,
                emptyText = "Nenhum agendamento encontrado.",
                onRetry = { vm.load() },
                key = { it.id }
            ) { a ->
                AgendamentoCard(
                    a,
                    onEdit = { ui.openEdit(a) },
                    onDelete = { ui.toDelete = a },
                    onStatus = { novo -> vm.alterarStatus(a, novo) }
                )
            }
        }
    }

    if (ui.showForm) {
        AgendamentoForm(
            agendamento = ui.editing,
            lookups = lookups,
            saving = saving,
            error = ui.formError,
            onDismiss = { ui.close() },
            onSave = { input ->
                ui.formError = null
                vm.salvar(ui.editing?.id, input)
            }
        )
    }

    ui.toDelete?.let { a ->
        ConfirmDialog(
            title = "Excluir agendamento?",
            text = "Agendamento de ${a.cliente} em ${dataHoraBr(a.dataHora)}. Se já houver pagamento, mude o status para Cancelado.",
            onConfirm = { ui.clearDelete(); vm.excluir(a.id) },
            onDismiss = { ui.clearDelete() }
        )
    }
}

@Composable
private fun AgendamentoCard(
    a: Agendamento,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStatus: (String) -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(dataHoraBr(a.dataHora), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Tag(STATUS_ROTULO[a.status] ?: a.status, corStatus(a.status))
            }
            Text("${a.cliente}  ·  com ${a.barbeiro}", style = MaterialTheme.typography.bodyMedium)
            Text(
                if (a.servicos.isEmpty()) "Sem serviços" else a.servicos.joinToString(", ") { it.nome },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // valor em linha própria: assim não quebra em "R$ 70, / 00" quando a tag é grande
            Text(
                "${a.total.brl()} · ${a.duracaoTotal} min",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    if (a.pago) Tag("Pago", SuccessGreen)
                    else if (a.status != "cancelado" && a.status != "faltou") Tag("Pagamento pendente", WarningAmber)
                }
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Editar") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Excluir", tint = MaterialTheme.colorScheme.error) }
                IconButton(onClick = { menu = true }) {
                    Icon(Icons.Filled.MoreVert, "Alterar status")
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        STATUS_AGENDAMENTO.filter { it != a.status }.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("Marcar como ${STATUS_ROTULO[s] ?: s}") },
                                onClick = { menu = false; onStatus(s) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgendamentoForm(
    agendamento: Agendamento?,
    lookups: Lookups,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (AgendamentoInput) -> Unit
) {
    val context = LocalContext.current
    var clienteId by remember { mutableStateOf(agendamento?.idCliente) }
    var barbeiroId by remember { mutableStateOf(agendamento?.idBarbeiro) }
    var dataHora by remember { mutableStateOf<LocalDateTime?>(parseDataHora(agendamento?.dataHora)) }
    var status by remember { mutableStateOf(agendamento?.status ?: "agendado") }
    var servicoIds by remember { mutableStateOf(agendamento?.servicos?.map { it.id }?.toSet() ?: emptySet()) }
    var tentou by remember { mutableStateOf(false) }

    val erroCliente = if (clienteId == null) "Selecione o cliente" else null
    val erroBarbeiro = if (barbeiroId == null) "Selecione o barbeiro" else null
    val erroData = if (dataHora == null) "Informe a data e a hora" else null
    val erroServicos = if (servicoIds.isEmpty()) "Marque pelo menos um serviço" else null

    val disponiveis = lookups.servicos.filter { it.ativo || it.id in servicoIds }
    val escolhidos = lookups.servicos.filter { it.id in servicoIds }

    FormSheet(
        title = if (agendamento == null) "Novo agendamento" else "Editar agendamento",
        saving = saving,
        error = error ?: lookups.error,
        onDismiss = onDismiss,
        onSave = {
            tentou = true
            if (erroCliente == null && erroBarbeiro == null && erroData == null && erroServicos == null) {
                onSave(AgendamentoInput(clienteId!!, barbeiroId!!, dataHora!!.api(), status, servicoIds.toList()))
            }
        }
    ) {
        if (lookups.loading) {
            CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
        }
        DropdownField(
            label = "Cliente *",
            options = lookups.clientes,
            selected = lookups.clientes.firstOrNull { it.id == clienteId },
            optionLabel = { it.nome },
            onSelected = { clienteId = it.id },
            error = if (tentou) erroCliente else null
        )
        DropdownField(
            label = "Barbeiro *",
            options = lookups.funcionarios,
            selected = lookups.funcionarios.firstOrNull { it.id == barbeiroId },
            optionLabel = { it.nome },
            onSelected = { barbeiroId = it.id },
            error = if (tentou) erroBarbeiro else null
        )
        PickerField(
            value = dataHora?.br() ?: "",
            label = "Data e hora *",
            onClick = { showDateTimePicker(context, dataHora) { dataHora = it } },
            error = if (tentou) erroData else null
        )
        DropdownField(
            label = "Status",
            options = STATUS_AGENDAMENTO,
            selected = status,
            optionLabel = { STATUS_ROTULO[it] ?: it },
            onSelected = { status = it }
        )

        Text("Serviços *", style = MaterialTheme.typography.titleSmall)
        if (disponiveis.isEmpty() && !lookups.loading) {
            Text("Nenhum serviço ativo cadastrado.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        disponiveis.forEach { s ->
            val marcado = s.id in servicoIds
            Row(
                Modifier.fillMaxWidth().clickable {
                    servicoIds = if (marcado) servicoIds - s.id else servicoIds + s.id
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = marcado,
                    onCheckedChange = { servicoIds = if (it) servicoIds + s.id else servicoIds - s.id }
                )
                Column(Modifier.weight(1f)) {
                    Text(s.nome + if (!s.ativo) " (inativo)" else "")
                    Text(
                        "${s.precoBase.brl()} · ${s.duracaoMinutos} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (tentou && erroServicos != null) {
            Text(erroServicos, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        if (escolhidos.isNotEmpty()) {
            Text(
                "Total: ${escolhidos.sumOf { it.precoBase }.brl()} · Duração: ${escolhidos.sumOf { it.duracaoMinutos }} min",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
