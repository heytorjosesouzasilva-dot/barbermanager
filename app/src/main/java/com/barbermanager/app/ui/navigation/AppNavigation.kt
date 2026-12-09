package com.barbermanager.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.barbermanager.app.ui.agendamentos.AgendamentosScreen
import com.barbermanager.app.ui.clientes.ClientesScreen
import com.barbermanager.app.ui.config.ConfigScreen
import com.barbermanager.app.ui.financeiro.FinanceiroScreen
import com.barbermanager.app.ui.funcionarios.FuncionariosScreen
import com.barbermanager.app.ui.home.HomeScreen
import com.barbermanager.app.ui.servicos.ServicosScreen

object Routes {
    const val HOME = "home"
    const val CLIENTES = "clientes"
    const val SERVICOS = "servicos"
    const val FUNCIONARIOS = "funcionarios"
    const val AGENDAMENTOS = "agendamentos"
    const val FINANCEIRO = "financeiro"
    const val CONFIG = "config"
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val voltar: () -> Unit = { nav.popBackStack() }

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) { HomeScreen(onOpen = { rota -> nav.navigate(rota) }) }
        composable(Routes.CLIENTES) { ClientesScreen(onBack = voltar) }
        composable(Routes.SERVICOS) { ServicosScreen(onBack = voltar) }
        composable(Routes.FUNCIONARIOS) { FuncionariosScreen(onBack = voltar) }
        composable(Routes.AGENDAMENTOS) { AgendamentosScreen(onBack = voltar) }
        composable(Routes.FINANCEIRO) { FinanceiroScreen(onBack = voltar) }
        composable(Routes.CONFIG) { ConfigScreen(onBack = voltar) }
    }
}
