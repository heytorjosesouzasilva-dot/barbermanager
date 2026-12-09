<?php
/*
 * Roteador da API REST do BarberManager.
 *   php -S 0.0.0.0:8000 -t public public/index.php
 * Rotas: /api/{recurso}[/{id}]   (JSON em todas as respostas)
 */
require __DIR__ . '/../lib.php';

header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Headers: Content-Type');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');

$metodo = $_SERVER['REQUEST_METHOD'];
if ($metodo === 'OPTIONS') { http_response_code(204); exit; }

$caminho = trim((string) parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH), '/');
$partes  = $caminho === '' ? array() : explode('/', $caminho);
$pos     = array_search('api', $partes, true);
$recurso = ($pos === false) ? '' : (isset($partes[$pos + 1]) ? $partes[$pos + 1] : '');
$id      = ($pos === false) ? null : (isset($partes[$pos + 2]) ? $partes[$pos + 2] : null);

$rotas = array(
    'dashboard'              => 'dashboard',
    'clientes'               => 'clientes',
    'servicos'               => 'servicos',
    'funcionarios'           => 'funcionarios',
    'agendamentos'           => 'agendamentos',
    'agendamentos-pendentes' => 'agendamentos',
    'pagamentos'             => 'financeiro',
    'despesas'               => 'financeiro',
    'comissoes'              => 'financeiro',
    'resumo'                 => 'financeiro',
);

try {
    if ($recurso === 'ping') {
        db(); // testa a conexão com o Aiven
        ok('API online e conectada ao banco.');
    }
    if (!isset($rotas[$recurso])) fail('Rota não encontrada.', 404);

    require __DIR__ . '/../routes/' . $rotas[$recurso] . '.php';
    $handler = 'rota_' . str_replace('-', '_', $recurso);
    $handler($metodo, $id);
    fail('Método não permitido.', 405);

} catch (ApiError $e) {
    json_saida(array('erro' => $e->getMessage()), $e->status);
} catch (mysqli_sql_exception $e) {
    error_log('SQL [' . $e->getCode() . ']: ' . $e->getMessage());
    $c = (int) $e->getCode();
    if ($c === 1062) {
        $m = $e->getMessage();
        if (stripos($m, 'cpf') !== false)            json_saida(array('erro' => 'Já existe um cliente com este CPF.'), 409);
        if (stripos($m, 'email') !== false)          json_saida(array('erro' => 'Já existe um cadastro com este e-mail.'), 409);
        if (stripos($m, 'id_agendamento') !== false) json_saida(array('erro' => 'Este agendamento já possui pagamento.'), 409);
        json_saida(array('erro' => 'Já existe um registro com esses dados.'), 409);
    }
    if ($c === 1451) json_saida(array('erro' => 'Este registro está vinculado a outros dados e não pode ser excluído.'), 409);
    if ($c === 1452) json_saida(array('erro' => 'Cliente, barbeiro ou serviço inválido.'), 400);
    if ($c === 2002 || $c === 2006 || $c === 1045) json_saida(array('erro' => 'API sem acesso ao banco de dados (verifique o config.local.php).'), 503);
    json_saida(array('erro' => 'Erro ao acessar o banco de dados.'), 500);
} catch (Throwable $e) {
    error_log('ERRO: ' . $e->getMessage());
    json_saida(array('erro' => 'Erro interno do servidor.'), 500);
}
