<?php
/*
 * /api/resumo?mes=AAAA-MM        GET  receita, comissões, despesas e lucro do mês
 * /api/comissoes?mes=AAAA-MM     GET  comissão por barbeiro
 * /api/pagamentos?mes=...        GET, POST, PUT /{id}, DELETE /{id}
 * /api/despesas?mes=...          GET, POST, PUT /{id}, DELETE /{id}
 */
function formas_pagamento()
{
    return array(
        'dinheiro'       => 'Dinheiro',
        'pix'            => 'PIX',
        'cartao_debito'  => 'Cartão de débito',
        'cartao_credito' => 'Cartão de crédito',
    );
}

function rota_resumo($metodo, $id)
{
    if ($metodo !== 'GET') fail('Método não permitido.', 405);
    $ini = mes_param();
    $r = linha(
        "SELECT COALESCE(SUM(pg.valor_pago), 0) AS receita,
                COALESCE(SUM(pg.valor_pago * b.percentual_comissao / 100), 0) AS comissoes
         FROM pagamento pg
         INNER JOIN agendamento a ON a.id_agendamento = pg.id_agendamento
         INNER JOIN barbeiro b ON b.id = a.id_barbeiro
         WHERE pg.data_pagamento >= ? AND pg.data_pagamento < DATE_ADD(?, INTERVAL 1 MONTH)",
        array($ini, $ini));
    $d = linha("SELECT COALESCE(SUM(valor), 0) AS total FROM despesa
                WHERE data_registro >= ? AND data_registro < DATE_ADD(?, INTERVAL 1 MONTH)", array($ini, $ini));

    $receita = (float) $r['receita'];
    $com = (float) $r['comissoes'];
    $desp = (float) $d['total'];
    json_saida(array('receita' => $receita, 'comissoes' => $com, 'despesas' => $desp, 'lucro' => $receita - $com - $desp));
}

function rota_comissoes($metodo, $id)
{
    if ($metodo !== 'GET') fail('Método não permitido.', 405);
    $ini = mes_param();
    $saida = array();
    foreach (linhas(
        "SELECT pb.nome, b.percentual_comissao,
                COUNT(pg.id_pagamento) AS atendimentos,
                COALESCE(SUM(pg.valor_pago), 0) AS receita,
                COALESCE(SUM(pg.valor_pago * b.percentual_comissao / 100), 0) AS comissao
         FROM barbeiro b
         INNER JOIN pessoa pb ON pb.id_pessoa = b.id
         LEFT JOIN agendamento a ON a.id_barbeiro = b.id
         LEFT JOIN pagamento pg ON pg.id_agendamento = a.id_agendamento
              AND pg.data_pagamento >= ? AND pg.data_pagamento < DATE_ADD(?, INTERVAL 1 MONTH)
         GROUP BY b.id, pb.nome, b.percentual_comissao
         ORDER BY comissao DESC, pb.nome", array($ini, $ini)) as $c) {
        $saida[] = array(
            'nome'                => $c['nome'],
            'percentual_comissao' => (float) $c['percentual_comissao'],
            'atendimentos'        => (int) $c['atendimentos'],
            'receita'             => (float) $c['receita'],
            'comissao'            => (float) $c['comissao'],
        );
    }
    json_saida($saida);
}

/* ------------------------------------------------------------ pagamentos */
function rota_pagamentos($metodo, $id)
{
    $formas = formas_pagamento();

    if ($metodo === 'GET') {
        $ini = mes_param();
        $saida = array();
        foreach (linhas(
            "SELECT pg.id_pagamento AS id, pg.id_agendamento, pg.forma_pagamento, pg.valor_pago, pg.data_pagamento,
                    a.data_hora, pc.nome AS cliente, pb.nome AS barbeiro
             FROM pagamento pg
             INNER JOIN agendamento a ON a.id_agendamento = pg.id_agendamento
             INNER JOIN pessoa pc ON pc.id_pessoa = a.id_cliente
             INNER JOIN pessoa pb ON pb.id_pessoa = a.id_barbeiro
             WHERE pg.data_pagamento >= ? AND pg.data_pagamento < DATE_ADD(?, INTERVAL 1 MONTH)
             ORDER BY pg.data_pagamento DESC", array($ini, $ini)) as $p) {
            $saida[] = array(
                'id'              => (int) $p['id'],
                'id_agendamento'  => (int) $p['id_agendamento'],
                'agendamento'     => '#' . $p['id_agendamento'] . ' · ' . date('d/m/Y H:i', strtotime($p['data_hora'])) . ' · ' . $p['cliente'],
                'cliente'         => $p['cliente'],
                'barbeiro'        => $p['barbeiro'],
                'forma_pagamento' => $p['forma_pagamento'],
                'valor_pago'      => (float) $p['valor_pago'],
                'data_pagamento'  => $p['data_pagamento'],
            );
        }
        json_saida($saida);
    }

    if ($metodo === 'POST' || $metodo === 'PUT') {
        $b = corpo();
        $forma = texto($b, 'forma_pagamento');
        $valor = isset($b['valor_pago']) ? (float) $b['valor_pago'] : 0.0;
        if (!isset($formas[$forma])) fail('Forma de pagamento inválida.');
        if ($valor <= 0) fail('Informe um valor maior que zero.');
        $dataPg = data_hora_valida(texto($b, 'data_pagamento'), 'Data do pagamento inválida.');

        if ($metodo === 'PUT') {
            $id = (int) $id;
            if (!linha("SELECT id_pagamento FROM pagamento WHERE id_pagamento = ?", array($id))) fail('Pagamento não encontrado.', 404);
            escrever("UPDATE pagamento SET forma_pagamento = ?, valor_pago = ?, data_pagamento = ? WHERE id_pagamento = ?",
                     array($forma, $valor, $dataPg, $id));
            ok('Pagamento atualizado com sucesso!', 200, array('id' => $id));
        }

        $idAg = isset($b['id_agendamento']) ? (int) $b['id_agendamento'] : 0;
        if ($idAg <= 0) fail('Selecione o agendamento.');
        $ag = linha("SELECT status FROM agendamento WHERE id_agendamento = ?", array($idAg));
        if (!$ag) fail('Agendamento não encontrado.', 404);
        if ($ag['status'] === 'cancelado' || $ag['status'] === 'faltou') {
            fail('Não é possível registrar pagamento de agendamento cancelado ou com falta.');
        }
        $novo = transacao(function () use ($idAg, $forma, $valor, $dataPg) {
            escrever("INSERT INTO pagamento (id_agendamento, forma_pagamento, valor_pago, data_pagamento) VALUES (?, ?, ?, ?)",
                     array($idAg, $forma, $valor, $dataPg));
            $novo = ultimo_id();
            // agendamento pago passa a "concluído"
            escrever("UPDATE agendamento SET status = 'concluido' WHERE id_agendamento = ? AND status IN ('agendado', 'confirmado')",
                     array($idAg));
            return $novo;
        });
        ok('Pagamento registrado com sucesso!', 201, array('id' => $novo));
    }

    if ($metodo === 'DELETE') {
        $id = (int) $id;
        if ($id <= 0) fail('Informe o id do pagamento.');
        escrever("DELETE FROM pagamento WHERE id_pagamento = ?", array($id));
        ok('Pagamento excluído com sucesso!');
    }
}

/* ------------------------------------------------------------- despesas */
function rota_despesas($metodo, $id)
{
    if ($metodo === 'GET') {
        $ini = mes_param();
        $saida = array();
        foreach (linhas(
            "SELECT id_despesa, descricao, valor, data_registro, tipo_despesa FROM despesa
             WHERE data_registro >= ? AND data_registro < DATE_ADD(?, INTERVAL 1 MONTH)
             ORDER BY data_registro DESC, id_despesa DESC", array($ini, $ini)) as $d) {
            $saida[] = array(
                'id'            => (int) $d['id_despesa'],
                'descricao'     => $d['descricao'],
                'valor'         => (float) $d['valor'],
                'data_registro' => substr($d['data_registro'], 0, 10),
                'tipo_despesa'  => $d['tipo_despesa'],
            );
        }
        json_saida($saida);
    }

    if ($metodo === 'POST' || $metodo === 'PUT') {
        $b = corpo();
        $desc  = texto($b, 'descricao');
        $tipo  = texto($b, 'tipo_despesa');
        $valor = isset($b['valor']) ? (float) $b['valor'] : 0.0;
        if ($desc === '' || mb_strlen($desc) > 150) fail('Informe a descrição (até 150 caracteres).');
        if ($tipo === '' || mb_strlen($tipo) > 50)  fail('Informe o tipo (até 50 caracteres).');
        if ($valor <= 0) fail('Informe um valor maior que zero.');
        $data = data_valida(texto($b, 'data_registro'));

        if ($metodo === 'PUT') {
            $id = (int) $id;
            if (!linha("SELECT id_despesa FROM despesa WHERE id_despesa = ?", array($id))) fail('Despesa não encontrada.', 404);
            escrever("UPDATE despesa SET descricao = ?, valor = ?, data_registro = ?, tipo_despesa = ? WHERE id_despesa = ?",
                     array($desc, $valor, $data, $tipo, $id));
            ok('Despesa atualizada com sucesso!', 200, array('id' => $id));
        }
        escrever("INSERT INTO despesa (descricao, valor, data_registro, tipo_despesa) VALUES (?, ?, ?, ?)",
                 array($desc, $valor, $data, $tipo));
        ok('Despesa cadastrada com sucesso!', 201, array('id' => ultimo_id()));
    }

    if ($metodo === 'DELETE') {
        $id = (int) $id;
        if ($id <= 0) fail('Informe o id da despesa.');
        try {
            escrever("DELETE FROM despesa WHERE id_despesa = ?", array($id));
        } catch (mysqli_sql_exception $e) {
            if ((int) $e->getCode() === 1451) fail('Esta despesa está vinculada a um serviço (insumo) e não pode ser excluída.', 409);
            throw $e;
        }
        ok('Despesa excluída com sucesso!');
    }
}
