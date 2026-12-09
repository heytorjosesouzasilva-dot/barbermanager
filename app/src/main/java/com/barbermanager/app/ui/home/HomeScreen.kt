package com.barbermanager.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barbermanager.app.ui.common.brl
import com.barbermanager.app.ui.navigation.Routes
import com.barbermanager.app.ui.theme.Amber
import com.barbermanager.app.ui.theme.NavSlate

private data class Modulo(val titulo: String, val descricao: String, val icone: ImageVector, val rota: String)

private val modulos = listOf(
    Modulo("Agendamentos", "Horários e atendimentos", Icons.Filled.CalendarMonth, Routes.AGENDAMENTOS),
    Modulo("Clientes", "Cadastro e fidelidade", Icons.Filled.Groups, Routes.CLIENTES),
    Modulo("Serviços", "Preços e durações", Icons.Filled.ContentCut, Routes.SERVICOS),
    Modulo("Funcionários", "Barbeiros e comissões", Icons.Filled.Badge, Routes.FUNCIONARIOS),
    Modulo("Financeiro", "Pagamentos e despesas", Icons.Filled.AttachMoney, Routes.FINANCEIRO),
    Modulo("Configurações", "Endereço da API", Icons.Filled.Settings, Routes.CONFIG)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onOpen: (String) -> Unit, vm: HomeViewModel = viewModel()) {
    val st by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("💈 BarberManager") },
                actions = {
                    IconButton(onClick = { onOpen(Routes.CONFIG) }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Configurações")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavSlate,
                    titleContentColor = Amber,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Painel geral", style = MaterialTheme.typography.titleLarge)

            when {
                st.loading && st.data == null -> {
                    Row(Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator()
                    }
                }
                st.data != null -> {
                    val d = st.data!!
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Clientes", d.clientes.toString(), Modifier.weight(1f))
                        StatCard("Funcionários", d.funcionarios.toString(), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Serviços ativos", d.servicosAtivos.toString(), Modifier.weight(1f))
                        StatCard("Agendamentos hoje", d.agendamentosHoje.toString(), Modifier.weight(1f))
                    }
                    StatCard("Faturamento do mês", d.faturamentoMes.brl(), Modifier.fillMaxWidth())
                }
                st.error != null -> {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f))) {
                        Column(Modifier.padding(16.dp)) {
                            Text(st.error!!, color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = { vm.load() }) { Text("Tentar novamente") }
                        }
                    }
                }
            }

            Text("Módulos", style = MaterialTheme.typography.titleMedium)
            modulos.chunked(2).forEach { par ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    par.forEach { m -> ModuloCard(m, onOpen, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun StatCard(rotulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ModuloCard(m: Modulo, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable { onOpen(m.rota) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(m.icone, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            Text(m.titulo, style = MaterialTheme.typography.titleMedium)
            Text(m.descricao, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
