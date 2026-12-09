<?php
/*
 * Funções de apoio da API do BarberManager (PHP 7.4+).
 * Conexão com o MySQL do Aiven, consultas preparadas, respostas JSON e validações.
 */
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT); // erros do MySQL viram exceções
date_default_timezone_set('America/Sao_Paulo');

class ApiError extends Exception
{
    public $status;
    public function __construct($msg, $status = 400)
    {
        parent::__construct($msg);
        $this->status = $status;
    }
}

/* ------------------------------------------------------------------ config */
function cfg($chave, $padrao = null)
{
    static $arquivo = null;
    if ($arquivo === null) {
        $f = __DIR__ . '/config.local.php';
        $arquivo = is_file($f) ? require $f : array();
    }
    $env = getenv(strtoupper($chave));
    if ($env !== false && $env !== '') return $env;
    return isset($arquivo[$chave]) ? $arquivo[$chave] : $padrao;
}

/* --------------------------------------------------------------- conexão   */
function db()
{
    static $con = null;
    if ($con !== null) return $con;

    $con = mysqli_init();
    $ca = cfg('db_ca');
    if ($ca && is_file($ca)) {
        $con->ssl_set(null, null, $ca, null, null);
        $flags = MYSQLI_CLIENT_SSL;
    } else {
        // Sem o ca.pem a conexão continua criptografada, mas sem verificar o servidor.
        $flags = MYSQLI_CLIENT_SSL | MYSQLI_CLIENT_SSL_DONT_VERIFY_SERVER_CERT;
    }
    $con->real_connect(
        cfg('db_host'), cfg('db_user'), cfg('db_pass'), cfg('db_name'),
        (int) cfg('db_port', 3306), null, $flags
    );
    $con->set_charset('utf8mb4');
    $con->query("SET time_zone = '-03:00'"); // CURDATE() no horário de Brasília
    return $con;
}

/* ------------------------------------------------- consultas preparadas    */
function tipos($params)
{
    $t = '';
    foreach ($params as $v) {
        $t .= is_int($v) ? 'i' : (is_float($v) ? 'd' : 's');
    }
    return $t;
}

function executar($sql, $params = array())
{
    $st = db()->prepare($sql);
    if (count($params) > 0) {
        $st->bind_param(tipos($params), ...$params);
    }
    $st->execute();
    return $st;
}

function linhas($sql, $params = array())
{
    $st = executar($sql, $params);
    $r = $st->get_result()->fetch_all(MYSQLI_ASSOC);
    $st->close();
    return $r;
}

function linha($sql, $params = array())
{
    $r = linhas($sql, $params);
    return count($r) > 0 ? $r[0] : null;
}

function escrever($sql, $params = array())
{
    $st = executar($sql, $params);
    $n = $st->affected_rows;
    $st->close();
    return $n;
}

function ultimo_id()
{
    return (int) db()->insert_id;
}

function transacao($fn)
{
    $c = db();
    $c->begin_transaction();
    try {
        $r = $fn();
        $c->commit();
        return $r;
    } catch (Throwable $e) {
        $c->rollback();
        throw $e;
    }
}

/* -------------------------------------------------------------- respostas  */
function json_saida($dados, $codigo = 200)
{
    http_response_code($codigo);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($dados, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_PRESERVE_ZERO_FRACTION);
    exit;
}

function ok($mensagem, $codigo = 200, $extra = array())
{
    json_saida(array_merge(array('mensagem' => $mensagem), $extra), $codigo);
}

function fail($mensagem, $codigo = 400)
{
    throw new ApiError($mensagem, $codigo);
}

function corpo()
{
    $raw = file_get_contents('php://input');
    if ($raw === '' || $raw === false) return array();
    $d = json_decode($raw, true);
    if (!is_array($d)) fail('JSON inválido.');
    return $d;
}

function texto($arr, $chave)
{
    return isset($arr[$chave]) && !is_array($arr[$chave]) ? trim((string) $arr[$chave]) : '';
}

/* ------------------------------------------------------------ validações   */
function cpf_valido($cpf)
{
    if (!preg_match('/^\d{11}$/', $cpf) || preg_match('/^(\d)\1{10}$/', $cpf)) return false;
    for ($t = 9; $t < 11; $t++) {
        $soma = 0;
        for ($i = 0; $i < $t; $i++) {
            $soma += ((int) $cpf[$i]) * (($t + 1) - $i);
        }
        if ((int) $cpf[$t] !== ((10 * $soma) % 11) % 10) return false;
    }
    return true;
}

/** Aceita "2026-12-11 14:30", "2026-12-11T14:30" ou com segundos; devolve "Y-m-d H:i:00". */
function data_hora_valida($txt, $msg = 'Data e hora inválidas.')
{
    $txt = str_replace('T', ' ', trim($txt));
    foreach (array('Y-m-d H:i', 'Y-m-d H:i:s') as $fmt) {
        $dt = DateTime::createFromFormat($fmt, $txt);
        if ($dt && $dt->format($fmt) === $txt) return $dt->format('Y-m-d H:i:00');
    }
    fail($msg);
}

function data_valida($txt, $msg = 'Data inválida.')
{
    $dt = DateTime::createFromFormat('Y-m-d', $txt);
    if (!$dt || $dt->format('Y-m-d') !== $txt) fail($msg);
    return $txt;
}

function mes_param()
{
    $mes = isset($_GET['mes']) ? $_GET['mes'] : date('Y-m');
    if (!preg_match('/^\d{4}-(0[1-9]|1[0-2])$/', $mes)) $mes = date('Y-m');
    return $mes . '-01';
}

function dinheiro_float($v)
{
    return (float) $v;
}
