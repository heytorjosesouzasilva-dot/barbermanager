<?php
/*
 * /api/agendamentos          GET (?data=AAAA-MM-DD&status=...), POST, PUT /{id}, DELETE /{id}
 * /api/agendamentos-pendentes GET  (agendamentos sem pagamento, usados no Financeiro)
 */
function status_validos()
{
    return array('agendado', 'confirmado', 'concluido', 'cancelado', 'faltou');
}

/** O barbeiro já tem atendimento nesse intervalo? (duração = soma dos serviços) */
function conflito($barbeiro, $inicio, $fim, $ignorarId)
{
    return linha(
        "SELECT a.id_agendamento, a.data_hora
         FROM agendamento a
         INNER JOIN agendamento_servico ags ON ags.id_agendamento = a.id_agendamento
         INNER JOIN servico s ON s.id_servico = ags.id_servico
         WHERE a.id_barbeiro = ?
           AND a.id_agendamento <> ?
           AND a.status NOT IN ('cancelado', 'faltou')
           AND a.data_hora >= DATE_SUB(?, INTERVAL 1 DAY)
           AND a.data_hora <  ?
         GROUP BY a.id_agendamento, a.data_hora
         HAVING DATE_ADD(a.data_hora, INTERVAL SUM(s.duracao_minutos) MINUTE) > ?
         LIMIT 1",
        array($barbeiro, $ignorarId, $inicio, $fim, $inicio)
    );
}

function agendamento_listar()
{
    $where = '1=1';
    $params = array();

    $data = isset($_GET['data']) ? $_GET['data'] : '';
    if (preg_match('/^\d{4}-\d{2}-\d{2}$/', $data)) {
        $where .= " AND a.data_hora >= ? AND a.data_hora < DATE_ADD(?, INTERVAL 1 DAY)";
        $params[] = $data . ' 00:00:00';
        $params[] = $data;
    }
    $st = isset($_GET['status']) ? $_GET['status'] : '';
    if (in_array($st, status_validos(), true)) {
        $where .= " AND a.status = ?";
        $params[] = $st;
    }

    $ags = linhas(
        "SELECT a.id_agendamento AS id, a.data_hora, a.status, a.id_cliente, a.id_barbeiro,
                pc.nome AS cliente, pb.nome AS barbeiro, pg.id_pagamento
         FROM agendamento a
         INNER JOIN pessoa pc ON pc.id_pessoa = a.id_cliente
         INNER JOIN pessoa pb ON pb.id_pessoa = a.id_barbeiro
         LEFT JOIN pagamento pg ON pg.id_agendamento = a.id_agendamento
         WHERE $where
         ORDER BY a.data_hora DESC
         LIMIT 300",
        $params
    );

    // serviços de todos os agendamentos listados, numa única consulta
    $porAg = array();
    if (count($ags) > 0) {
        $ids = array();
        foreach ($ags as $a) $ids[] = (int) $a['id'];
        $marcas = implode(',', array_fill(0, count($ids), '?'));
        foreach (linhas(
            "SELECT ags.id_agendamento, s.id_servico, s.nome, s.preco_base, s.duracao_minutos
             FROM agendamento_servico ags
             INNER JOIN servico s ON s.id_servico = ags.id_servico
             WHERE ags.id_agendamento IN ($marcas)
             ORDER BY s.nome", $ids) as $s) {
            $porAg[(int) $s['id_agendamento']][] = array(
                'id'              => (int) $s['id_servico'],
                'nome'            => $s['nome'],
                'preco_base'      => (float) $s['preco_base'],
                'duracao_minutos' => (int) $s['duracao_minutos'],
            );
        }
    }

    $saida = array();
    foreach ($ags as $a) {
        $lista = isset($porAg[(int) $a['id']]) ? $porAg[(int) $a['id']] : array();
        $total = 0.0;
        $dur = 0;
        foreach ($lista as $s) { $total += $s['preco_base']; $dur += $s['duracao_minutos']; }
        $saida[] = array(
            'id'            => (int) $a['id'],
            'data_hora'     => $a['data_hora'],
            'status'        => $a['status'],
            'id_cliente'    => (int) $a['id_cliente'],
            'id_barbeiro'   => (int) $a['id_barbeiro'],
            'cliente'       => $a['cliente'],
            'barbeiro'      => $a['barbeiro'],
            'servicos'      => $lista,
            'total'         => $total,
            'duracao_total' => $dur,
            'pago'          => $a['id_pagamento'] !== null,
        );
    }
    json_saida($saida);
}

function agendamento_dados($b, $ignorarId)
{
    $idCliente  = isset($b['id_cliente']) ? (int) $b['id_cliente'] : 0;
    $idBarbeiro = isset($b['id_barbeiro']) ? (int) $b['id_barbeiro'] : 0;
    $status     = texto($b, 'status');
    if ($status === '') $status = 'agendado';

    $servicos = array();
    if (isset($b['servicos']) && is_array($b['servicos'])) {
        foreach ($b['servicos'] as $s) {
            if ((int) $s > 0) $servicos[(int) $s] = (int) $s;
        }
    }
    $servicos = array_values($servicos);

    if ($idCliente <= 0)  fail('Selecione o cliente.');
    if ($idBarbeiro <= 0) fail('Selecione o barbeiro.');
    if (!in_array($status, status_validos(), true)) fail('Status inválido.');
    if (count($servicos) === 0) fail('Marque pelo menos um serviço.');

    $inicio = data_hora_valida(texto($b, 'data_hora'));

    $marcas = implode(',', array_fill(0, count($servicos), '?'));
    $info = linha("SELECT COUNT(*) AS qtd, COALESCE(SUM(duracao_minutos), 0) AS dur
                   FROM servico WHERE id_servico IN ($marcas)", $servicos);
    if ((int) $info['qtd'] !== count($servicos)) fail('Algum serviço selecionado não existe.');

    $dtFim = new DateTime($inicio);
    $dtFim->modify('+' . (int) $info['dur'] . ' minutes');
    $fim = $dtFim->format('Y-m-d H:i:00');

    if ($status !== 'cancelado' && $status !== 'faltou') {
        $c = conflito($idBarbeiro, $inicio, $fim, $ignorarId);
        if ($c) {
            $quando = date('d/m/Y H:i', strtotime($c['data_hora']));
            fail("O barbeiro já tem um atendimento que se sobrepõe a esse horário (agendamento #{$c['id_agendamento']}, {$quando}).", 409);
        }
    }
    return array($idCliente, $idBarbeiro, $status, $inicio, $servicos);
}

function agendamento_itens($idAg, $servicos)
{
    $marcas = implode(',', array_fill(0, count($servicos), '(?, ?)'));
    $params = array();
    foreach ($servicos as $s) { $params[] = $idAg; $params[] = $s; }
    escrever("INSERT INTO agendamento_servico (id_agendamento, id_servico) VALUES $marcas", $params);
}

function rota_agendamentos_pendentes($metodo, $id)
{
    if ($metodo !== 'GET') fail('Método não permitido.', 405);
    $saida = array();
    foreach (linhas(
        "SELECT a.id_agendamento, a.data_hora, pc.nome AS cliente, COALESCE(SUM(s.preco_base), 0) AS total
         FROM agendamento a
         INNER JOIN pessoa pc ON pc.id_pessoa = a.id_cliente
         LEFT JOIN agendamento_servico ags ON ags.id_agendamento = a.id_agendamento
         LEFT JOIN servico s ON s.id_servico = ags.id_servico
         LEFT JOIN pagamento pg ON pg.id_agendamento = a.id_agendamento
         WHERE pg.id_pagamento IS NULL AND a.status NOT IN ('cancelado', 'faltou')
         GROUP BY a.id_agendamento, a.data_hora, pc.nome
         ORDER BY a.data_hora DESC
         LIMIT 200") as $a) {
        $saida[] = array(
            'id'      => (int) $a['id_agendamento'],
            'rotulo'  => '#' . $a['id_agendamento'] . ' · ' . date('d/m/Y H:i', strtotime($a['data_hora'])) . ' · ' . $a['cliente'],
            'total'   => (float) $a['total'],
        );
    }
    json_saida($saida);
}

function rota_agendamentos($metodo, $id)
{
    if ($metodo === 'GET') agendamento_listar();

    if ($metodo === 'POST') {
        list($cli, $bar, $status, $inicio, $servicos) = agendamento_dados(corpo(), 0);
        $novo = transacao(function () use ($cli, $bar, $status, $inicio, $servicos) {
            escrever("INSERT INTO agendamento (data_hora, status, id_cliente, id_barbeiro) VALUES (?, ?, ?, ?)",
                     array($inicio, $status, $cli, $bar));
            $novo = ultimo_id();
            agendamento_itens($novo, $servicos);
            return $novo;
        });
        ok('Agendamento cadastrado com sucesso!', 201, array('id' => $novo));
    }

    $id = (int) $id;
    if ($id <= 0) fail('Informe o id do agendamento.');

    if ($metodo === 'PUT') {
        if (!linha("SELECT id_agendamento FROM agendamento WHERE id_agendamento = ?", array($id))) fail('Agendamento não encontrado.', 404);
        list($cli, $bar, $status, $inicio, $servicos) = agendamento_dados(corpo(), $id);
        transacao(function () use ($id, $cli, $bar, $status, $inicio, $servicos) {
            escrever("UPDATE agendamento SET data_hora = ?, status = ?, id_cliente = ?, id_barbeiro = ? WHERE id_agendamento = ?",
                     array($inicio, $status, $cli, $bar, $id));
            escrever("DELETE FROM agendamento_servico WHERE id_agendamento = ?", array($id));
            agendamento_itens($id, $servicos);
        });
        ok('Agendamento atualizado com sucesso!', 200, array('id' => $id));
    }

    if ($metodo === 'DELETE') {
        try {
            escrever("DELETE FROM agendamento WHERE id_agendamento = ?", array($id)); // CASCADE limpa agendamento_servico
        } catch (mysqli_sql_exception $e) {
            if ((int) $e->getCode() === 1451) fail('Este agendamento possui pagamento registrado. Exclua o pagamento antes ou mude o status para Cancelado.', 409);
            throw $e;
        }
        ok('Agendamento excluído com sucesso!');
    }
}
