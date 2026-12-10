package com.barbermanager.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barbermanager.app.ui.common.brl
import com.barbermanager.app.ui.login.Sessao
import com.barbermanager.app.ui.navigation.Routes
import com.barbermanager.app.ui.theme.Amber
import com.barbermanager.app.ui.theme.InfoBlue
import com.barbermanager.app.ui.theme.NavSlate
import com.barbermanager.app.ui.theme.SuccessGreen
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class Modulo(
    val titulo: String,
    val descricao: String,
    val icone: ImageVector,
    val cor: Color,
    val rota: String
)

private val modulos = listOf(
    Modulo("Agendamentos", "Horários e atendimentos", Icons.Filled.CalendarMonth, Amber, Routes.AGENDAMENTOS),
    Modulo("Clientes", "Cadastro e fidelidade", Icons.Filled.Groups, InfoBlue, Routes.CLIENTES),
    Modulo("Serviços", "Preços e durações", Icons.Filled.ContentCut, Color(0xFF7C3AED), Routes.SERVICOS),
    Modulo("Funcionários", "Barbeiros e comissões", Icons.Filled.Badge, Color(0xFF0891B2), Routes.FUNCIONARIOS),
    Modulo("Financeiro", "Pagamentos e despesas", Icons.Filled.AttachMoney, SuccessGreen, Routes.FINANCEIRO)
)

private val FMT_HOJE = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("pt", "BR"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onOpen: (String) -> Unit, onSair: () -> Unit, vm: HomeViewModel = viewModel()) {
    val st by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("💈 BarberManager", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onSair) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sair")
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
        // Tela inicial em LazyColumn: saudação, painel de números e a lista de módulos
        LazyColumn(
            modifier = Modifier.padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(Modifier.padding(bottom = 4.dp)) {
                    Text(
                        "Olá, ${Sessao.usuario ?: "bem-vindo"}!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        LocalDate.now().format(FMT_HOJE).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                when {
                    st.loading && st.data == null -> {
                        Row(Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator()
                        }
                    }
                    st.data != null -> {
                        val d = st.data!!
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DestaqueFaturamento(d.faturamentoMes.brl())
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatCard("Agendamentos hoje", d.agendamentosHoje.toString(), Icons.Filled.Event, Amber, Modifier.weight(1f))
                                StatCard("Clientes", d.clientes.toString(), Icons.Filled.Groups, InfoBlue, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatCard("Funcionários", d.funcionarios.toString(), Icons.Filled.Badge, Color(0xFF0891B2), Modifier.weight(1f))
                                StatCard("Serviços ativos", d.servicosAtivos.toString(), Icons.Filled.ContentCut, Color(0xFF7C3AED), Modifier.weight(1f))
                            }
                        }
                    }
                    st.error != null -> {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(st.error!!, color = MaterialTheme.colorScheme.onErrorContainer)
                                TextButton(onClick = { vm.load() }) { Text("Tentar novamente") }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Módulos",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(modulos, key = { it.rota }) { m ->
                ModuloCard(m, onOpen)
            }
        }
    }
}

/** Faturamento do mês em destaque (cartão escuro). */
@Composable
private fun DestaqueFaturamento(valor: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavSlate),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Faturamento do mês", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.7f))
                Text(valor, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Amber)
            }
            IconeRedondo(Icons.Filled.Payments, Amber, tamanho = 48)
        }
    }
}

@Composable
private fun StatCard(rotulo: String, valor: String, icone: ImageVector, cor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IconeRedondo(icone, cor)
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModuloCard(m: Modulo, onOpen: (String) -> Unit) {
    Card(
        onClick = { onOpen(m.rota) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconeRedondo(m.icone, m.cor, tamanho = 44)
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(m.titulo, style = MaterialTheme.typography.titleMedium)
                Text(m.descricao, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}

/** Ícone dentro de um círculo com a cor clarinha. */
@Composable
private fun IconeRedondo(icone: ImageVector, cor: Color, tamanho: Int = 40) {
    Surface(shape = RoundedCornerShape(50), color = cor.copy(alpha = 0.15f), modifier = Modifier.size(tamanho.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size((tamanho * 0.55f).dp))
        }
    }
}
