<?php
/*
 * Copie este arquivo para "config.local.php" e preencha com os dados do seu
 * serviço MySQL no Aiven (aba "Overview" -> "Connection information").
 * O config.local.php e o ca.pem NÃO vão para o GitHub (estão no .gitignore).
 *
 * Em hospedagem na nuvem você pode usar variáveis de ambiente com os mesmos
 * nomes em maiúsculas (DB_HOST, DB_PORT, DB_USER, DB_PASS, DB_NAME, DB_CA).
 */
return [
    'db_host' => 'SEU-SERVICO-SEU-PROJETO.aivencloud.com',
    'db_port' => 12345,
    'db_user' => 'avnadmin',
    'db_pass' => 'COLE_A_SENHA_AQUI',
    'db_name' => 'defaultdb',                 // ou o nome do banco "barbearia" que você criou
    'db_ca'   => __DIR__ . '/ca.pem',         // baixe o "CA certificate" no painel do Aiven

    // Regras do programa de fidelidade (iguais às do clientes.php original)
    'reais_por_ponto' => 10,
    'pontos_prata'    => 50,
    'pontos_ouro'     => 100,
];
