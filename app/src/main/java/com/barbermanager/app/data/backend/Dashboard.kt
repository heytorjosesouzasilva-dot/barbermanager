package com.barbermanager.app.data.backend

import com.barbermanager.app.data.model.Dashboard

/* Painel inicial — equivalente ao routes/dashboard.php */

fun dashboardGet() = Dashboard(
    clientes = linha("SELECT COUNT(*) AS t FROM cliente")!!.int("t"),
    funcionarios = linha("SELECT COUNT(*) AS t FROM barbeiro")!!.int("t"),
    servicosAtivos = linha("SELECT COUNT(*) AS t FROM servico WHERE ativo = 1")!!.int("t"),
    agendamentosHoje = linha("SELECT COUNT(*) AS t FROM agendamento WHERE date(data_hora) = ?", listOf(hoje()))!!.int("t"),
    faturamentoMes = linha("""SELECT COALESCE(SUM(valor_pago), 0) AS t FROM pagamento
                              WHERE data_pagamento >= ? AND data_pagamento < date(?, '+1 month')""",
                           listOf(mesParam(null), mesParam(null)))!!.float("t")
)
