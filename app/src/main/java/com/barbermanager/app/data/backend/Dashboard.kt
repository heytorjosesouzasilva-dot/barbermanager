package com.barbermanager.app.data.backend

import com.barbermanager.app.data.model.Dashboard

/* Painel inicial — equivalente ao routes/dashboard.php */

fun dashboardGet(): Dashboard {
    val fat = linha("""SELECT COALESCE(SUM(valor_pago),0) AS t FROM pagamento
                       WHERE MONTH(data_pagamento)=MONTH(CURDATE()) AND YEAR(data_pagamento)=YEAR(CURDATE())""")!!

    return Dashboard(
        clientes = linha("SELECT COUNT(*) AS t FROM cliente")!!.int("t"),
        funcionarios = linha("SELECT COUNT(*) AS t FROM barbeiro")!!.int("t"),
        servicosAtivos = linha("SELECT COUNT(*) AS t FROM servico WHERE ativo=1")!!.int("t"),
        agendamentosHoje = linha("SELECT COUNT(*) AS t FROM agendamento WHERE DATE(data_hora)=CURDATE()")!!.int("t"),
        faturamentoMes = fat.float("t")
    )
}
