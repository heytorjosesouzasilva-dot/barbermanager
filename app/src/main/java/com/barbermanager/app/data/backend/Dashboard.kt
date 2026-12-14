package com.barbermanager.app.data.backend

import com.barbermanager.app.data.model.Dashboard

/* Painel inicial — equivalente ao routes/dashboard.php */

fun dashboardGet(): Dashboard {
    // usa a data do celular (hoje()), igual às outras telas, e não a do servidor
    val fat = linha("""SELECT COALESCE(SUM(valor_pago),0) AS t FROM pagamento
                       WHERE DATE_TRUNC('month', data_pagamento) = DATE_TRUNC('month', CAST(? AS DATE))""", listOf(hoje()))!!

    return Dashboard(
        clientes = linha("SELECT COUNT(*) AS t FROM cliente")!!.int("t"),
        funcionarios = linha("SELECT COUNT(*) AS t FROM barbeiro")!!.int("t"),
        servicosAtivos = linha("SELECT COUNT(*) AS t FROM servico WHERE COALESCE(CAST(ativo AS INT), 1) = 1")!!.int("t"),
        agendamentosHoje = linha("SELECT COUNT(*) AS t FROM agendamento WHERE CAST(data_hora AS DATE) = CAST(? AS DATE)", listOf(hoje()))!!.int("t"),
        faturamentoMes = fat.float("t")
    )
}
