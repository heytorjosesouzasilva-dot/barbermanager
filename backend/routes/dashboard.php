<?php
function rota_dashboard($metodo, $id)
{
    if ($metodo !== 'GET') fail('Método não permitido.', 405);

    $fat = linha("SELECT COALESCE(SUM(valor_pago),0) AS t FROM pagamento
                  WHERE MONTH(data_pagamento)=MONTH(CURDATE()) AND YEAR(data_pagamento)=YEAR(CURDATE())");

    json_saida(array(
        'clientes'         => (int) linha("SELECT COUNT(*) AS t FROM cliente")['t'],
        'funcionarios'     => (int) linha("SELECT COUNT(*) AS t FROM barbeiro")['t'],
        'servicos_ativos'  => (int) linha("SELECT COUNT(*) AS t FROM servico WHERE ativo=1")['t'],
        'agendamentos_hoje'=> (int) linha("SELECT COUNT(*) AS t FROM agendamento WHERE DATE(data_hora)=CURDATE()")['t'],
        'faturamento_mes'  => (float) $fat['t'],
    ));
}
