package com.barbermanager.app.ui.financeiro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barbermanager.app.data.model.AgendamentoPendente
import com.barbermanager.app.data.model.Comissao
import com.barbermanager.app.data.model.Despesa
import com.barbermanager.app.data.model.DespesaInput
import com.barbermanager.app.data.model.Pagamento
import com.barbermanager.app.data.model.PagamentoInput
import com.barbermanager.app.ui.common.AppField
import com.barbermanager.app.ui.common.CollectEvents
import com.barbermanager.app.ui.common.ConfirmDialog
import com.barbermanager.app.ui.common.DropdownField
import com.barbermanager.app.ui.common.ErrorState
import com.barbermanager.app.ui.common.FORMAS_PAGAMENTO
import com.barbermanager.app.ui.common.FORMA_ROTULO
import com.barbermanager.app.ui.common.FormSheet
import com.barbermanager.app.ui.common.ListState
import com.barbermanager.app.ui.common.LoadingBox
import com.barbermanager.app.ui.common.ModuleScaffold
import com.barbermanager.app.ui.common.PickerField
import com.barbermanager.app.ui.common.StateList
import com.barbermanager.app.ui.common.Validators
import com.barbermanager.app.ui.common.api
import com.barbermanager.app.ui.common.br
import com.barbermanager.app.ui.common.brl
import com.barbermanager.app.ui.common.campo
import com.barbermanager.app.ui.common.dataBr
import com.barbermanager.app.ui.common.dataHoraBr
import com.barbermanager.app.ui.common.parseData
import com.barbermanager.app.ui.common.parseDataHora
import com.barbermanager.app.ui.common.rememberCrudUi
import com.barbermanager.app.ui.common.showDatePicker
import com.barbermanager.app.ui.common.showDateTimePicker
import com.barbermanager.app.ui.theme.DangerRed
import com.barbermanager.app.ui.theme.SuccessGreen
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private fun YearMonth.rotulo(): String =
    month.getDisplayName(TextStyle.FULL, Locale("pt", "BR")).replaceFirstChar { it.uppercase() } + " / " + year

@Composable
fun FinanceiroScreen(onBack: () -> Unit, vm: FinanceiroViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val saving by vm.saving.collectAsStateWithLifecycle()
    val mes by vm.mes.collectAsStateWithLifecycle()
    val pendentes by vm.pendentes.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val pagUi = rememberCrudUi<Pagamento>()
    val despUi = rememberCrudUi<Despesa>()
    var aba by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        vm.load()
        vm.loadPendentes()
    }
    CollectEvents(vm.events, snackbar, pagUi, despUi)

    ModuleScaffold(
        title = "Financeiro",
        onBack = onBack,
        snackbar = snackbar,
        floatingActionButton = {
            if (aba == 1) {
                FloatingActionButton(onClick = { vm.loadPendentes(); pagUi.openNew() }) { Icon(Icons.Filled.Add, "Novo pagamento") }
            } else if (aba == 2) {
                FloatingActionButton(onClick = { despUi.openNew() }) { Icon(Icons.Filled.Add, "Nova despesa") }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.mesAnterior() }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Mês anterior") }
                Text(mes.rotulo(), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                IconButton(onClick = { vm.mesSeguinte() }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Próximo mês") }
            }
            TabRow(selectedTabIndex = aba) {
                listOf("Resumo", "Pagamentos", "Despesas").forEachIndexed { i, titulo ->
                    Tab(selected = aba == i, onClick = { aba = i }, text = { Text(titulo) })
                }
            }
            when (aba) {
                0 -> ResumoTab(state, onRetry = { vm.load() })
                1 -> StateList(
                    state = ListState(state.loading, state.pagamentos, state.error),
                    emptyText = "Nenhum pagamento neste mês.",
                    onRetry = { vm.load() },
                    key = { it.id }
                ) { p -> PagamentoCard(p, onEdit = { pagUi.openEdit(p) }, onDelete = { pagUi.toDelete = p }) }
                else -> StateList(
                    state = ListState(state.loading, state.despesas, state.error),
                    emptyText = "Nenhuma despesa neste mês.",
                    onRetry = { vm.load() },
                    key = { it.id }
                ) { d -> DespesaCard(d, onEdit = { despUi.openEdit(d) }, onDelete = { despUi.toDelete = d }) }
            }
        }
    }

    if (pagUi.showForm) {
        PagamentoForm(
            pagamento = pagUi.editing,
            pendentes = pendentes,
            saving = saving,
            error = pagUi.formError,
            onDismiss = { pagUi.close() },
            onSave = { input ->
                pagUi.formError = null
                vm.salvarPagamento(pagUi.editing?.id, input)
            }
        )
    }
    if (despUi.showForm) {
        DespesaForm(
            despesa = despUi.editing,
            saving = saving,
            error = despUi.formError,
            onDismiss = { despUi.close() },
            onSave = { input ->
                despUi.formError = null
                vm.salvarDespesa(despUi.editing?.id, input)
            }
        )
    }

    pagUi.toDelete?.let { p ->
        ConfirmDialog(
            title = "Excluir pagamento?",
            text = "Pagamento de ${p.valorPago.brl()} (${p.agendamento}).",
            onConfirm = { pagUi.clearDelete(); vm.excluirPagamento(p.id) },
            onDismiss = { pagUi.clearDelete() }
        )
    }
    despUi.toDelete?.let { d ->
        ConfirmDialog(
            title = "Excluir despesa?",
            text = "${d.descricao} (${d.valor.brl()}).",
            onConfirm = { despUi.clearDelete(); vm.excluirDespesa(d.id) },
            onDismiss = { despUi.clearDelete() }
        )
    }
}

/* ------------------------------------------------------------------ resumo */
@Composable
private fun ResumoTab(state: com.barbermanager.app.ui.financeiro.FinanceiroState, onRetry: () -> Unit) {
    val r = state.resumo
    when {
        state.loading && r == null -> LoadingBox()
        state.error != null && r == null -> ErrorState(state.error, onRetry)
        r == null -> LoadingBox()
        else -> Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kpi("Receita do mês", r.receita.brl(), Modifier.weight(1f))
                Kpi("Comissões", r.comissoes.brl(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kpi("Despesas", r.despesas.brl(), Modifier.weight(1f))
                Kpi(
                    "Lucro líquido", r.lucro.brl(), Modifier.weight(1f),
                    if (r.lucro < 0) DangerRed else SuccessGreen
                )
            }
            Text("Comissões por barbeiro", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            if (state.comissoes.isEmpty()) {
                Text("Nenhum funcionário cadastrado.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            state.comissoes.forEach { c -> ComissaoCard(c) }
        }
    }
}

@Composable
private fun Kpi(rotulo: String, valor: String, modifier: Modifier = Modifier, cor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, style = MaterialTheme.typography.titleLarge, color = cor)
        }
    }
}

@Composable
private fun ComissaoCard(c: Comissao) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(c.nome, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${c.percentualComissao.campo().replace('.', ',')}% · ${c.atendimentos} atendimento(s) · ${c.receita.brl()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(c.comissao.brl(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/* -------------------------------------------------------------- pagamentos */
@Composable
private fun PagamentoCard(p: Pagamento, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(p.valorPago.brl(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(p.agendamento, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${FORMA_ROTULO[p.formaPagamento] ?: p.formaPagamento} · ${dataHoraBr(p.dataPagamento)} · ${p.barbeiro}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Editar") }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Excluir", tint = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun PagamentoForm(
    pagamento: Pagamento?,
    pendentes: List<AgendamentoPendente>,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (PagamentoInput) -> Unit
) {
    val context = LocalContext.current
    var agId by remember { mutableStateOf(pagamento?.idAgendamento) }
    var forma by remember { mutableStateOf(pagamento?.formaPagamento ?: "pix") }
    var valor by remember { mutableStateOf(pagamento?.valorPago?.campo() ?: "") }
    var dataHora by remember { mutableStateOf<LocalDateTime?>(parseDataHora(pagamento?.dataPagamento) ?: LocalDateTime.now().withSecond(0).withNano(0)) }
    var tentou by remember { mutableStateOf(false) }

    val valorNum = Validators.dinheiro(valor)
    val erroAg = if (pagamento == null && agId == null) "Selecione o agendamento" else null
    val erroValor = if (valorNum == null || valorNum <= 0) "Informe um valor maior que zero" else null
    val erroData = if (dataHora == null) "Informe a data e a hora" else null

    FormSheet(
        title = if (pagamento == null) "Novo pagamento" else "Editar pagamento",
        saving = saving,
        error = error,
        onDismiss = onDismiss,
        onSave = {
            tentou = true
            if (erroAg == null && erroValor == null && erroData == null) {
                onSave(PagamentoInput(if (pagamento == null) agId else null, forma, valorNum!!, dataHora!!.api()))
            }
        }
    ) {
        if (pagamento == null) {
            DropdownField(
                label = "Agendamento (sem pagamento) *",
                options = pendentes,
                selected = pendentes.firstOrNull { it.id == agId },
                optionLabel = { it.rotulo + " · " + it.total.brl() },
                onSelected = { agId = it.id; valor = it.total.campo() },
                error = if (tentou) erroAg else null
            )
        } else {
            Text(pagamento.agendamento, style = MaterialTheme.typography.bodyMedium)
        }
        DropdownField(
            label = "Forma de pagamento *",
            options = FORMAS_PAGAMENTO,
            selected = forma,
            optionLabel = { FORMA_ROTULO[it] ?: it },
            onSelected = { forma = it }
        )
        AppField(valor, { valor = it }, "Valor pago (R$) *", error = if (tentou) erroValor else null, keyboardType = KeyboardType.Decimal)
        PickerField(
            value = dataHora?.br() ?: "",
            label = "Data e hora do pagamento *",
            onClick = { showDateTimePicker(context, dataHora) { dataHora = it } },
            error = if (tentou) erroData else null
        )
    }
}

/* ---------------------------------------------------------------- despesas */
@Composable
private fun DespesaCard(d: Despesa, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(d.descricao, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${d.tipoDespesa} · ${dataBr(d.dataRegistro)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(d.valor.brl(), style = MaterialTheme.typography.titleSmall, color = DangerRed)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Editar") }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Excluir", tint = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun DespesaForm(
    despesa: Despesa?,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (DespesaInput) -> Unit
) {
    val context = LocalContext.current
    var descricao by remember { mutableStateOf(despesa?.descricao ?: "") }
    var tipo by remember { mutableStateOf(despesa?.tipoDespesa ?: "") }
    var valor by remember { mutableStateOf(despesa?.valor?.campo() ?: "") }
    var data by remember { mutableStateOf<LocalDate?>(parseData(despesa?.dataRegistro) ?: LocalDate.now()) }
    var tentou by remember { mutableStateOf(false) }

    val valorNum = Validators.dinheiro(valor)
    val erroDesc = if (descricao.isBlank()) "Informe a descrição" else null
    val erroTipo = if (tipo.isBlank()) "Informe o tipo (ex.: Aluguel, Produtos)" else null
    val erroValor = if (valorNum == null || valorNum <= 0) "Informe um valor maior que zero" else null

    FormSheet(
        title = if (despesa == null) "Nova despesa" else "Editar despesa",
        saving = saving,
        error = error,
        onDismiss = onDismiss,
        onSave = {
            tentou = true
            if (erroDesc == null && erroTipo == null && erroValor == null && data != null) {
                onSave(DespesaInput(descricao.trim(), valorNum!!, data.toString(), tipo.trim()))
            }
        }
    ) {
        AppField(descricao, { if (it.length <= 255) descricao = it }, "Descrição *", error = if (tentou) erroDesc else null, capitalization = KeyboardCapitalization.Sentences)
        AppField(tipo, { if (it.length <= 50) tipo = it }, "Tipo *", error = if (tentou) erroTipo else null, capitalization = KeyboardCapitalization.Sentences)
        AppField(valor, { valor = it }, "Valor (R$) *", error = if (tentou) erroValor else null, keyboardType = KeyboardType.Decimal)
        PickerField(
            value = data?.br() ?: "",
            label = "Data *",
            onClick = { showDatePicker(context, data) { data = it } }
        )
    }
}
