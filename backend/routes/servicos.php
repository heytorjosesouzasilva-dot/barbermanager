<?php
/* /api/servicos — GET, POST, PUT /{id}, DELETE /{id} */

function servico_dados($b)
{
    $nome    = texto($b, 'nome');
    $preco   = isset($b['preco_base']) ? (float) $b['preco_base'] : -1.0;
    $duracao = isset($b['duracao_minutos']) ? (int) $b['duracao_minutos'] : 0;
    $ativo   = (!isset($b['ativo']) || $b['ativo'] === true || $b['ativo'] === 1 || $b['ativo'] === '1') ? 1 : 0;

    if ($nome === '' || mb_strlen($nome) > 100) fail('Informe o nome do serviço (até 100 caracteres).');
    if ($preco < 0)    fail('Informe um preço válido (zero ou maior).');
    if ($duracao < 1 || $duracao > 600) fail('A duração deve ficar entre 1 e 600 minutos.');
    return array($nome, $preco, $duracao, $ativo);
}

function rota_servicos($metodo, $id)
{
    if ($metodo === 'GET') {
        $saida = array();
        foreach (linhas("SELECT id_servico, nome, preco_base, duracao_minutos, ativo FROM servico ORDER BY nome") as $s) {
            $saida[] = array(
                'id'              => (int) $s['id_servico'],
                'nome'            => $s['nome'],
                'preco_base'      => (float) $s['preco_base'],
                'duracao_minutos' => (int) $s['duracao_minutos'],
                'ativo'           => ((int) $s['ativo']) === 1,
            );
        }
        json_saida($saida);
    }

    if ($metodo === 'POST') {
        list($nome, $preco, $duracao, $ativo) = servico_dados(corpo());
        escrever("INSERT INTO servico (nome, preco_base, duracao_minutos, ativo) VALUES (?, ?, ?, ?)",
                 array($nome, $preco, $duracao, $ativo));
        ok('Serviço cadastrado com sucesso!', 201, array('id' => ultimo_id()));
    }

    $id = (int) $id;
    if ($id <= 0) fail('Informe o id do serviço.');

    if ($metodo === 'PUT') {
        if (!linha("SELECT id_servico FROM servico WHERE id_servico = ?", array($id))) fail('Serviço não encontrado.', 404);
        list($nome, $preco, $duracao, $ativo) = servico_dados(corpo());
        escrever("UPDATE servico SET nome = ?, preco_base = ?, duracao_minutos = ?, ativo = ? WHERE id_servico = ?",
                 array($nome, $preco, $duracao, $ativo, $id));
        ok('Serviço atualizado com sucesso!', 200, array('id' => $id));
    }

    if ($metodo === 'DELETE') {
        try {
            escrever("DELETE FROM servico WHERE id_servico = ?", array($id));
        } catch (mysqli_sql_exception $e) {
            if ((int) $e->getCode() === 1451) fail('Não é possível excluir este serviço (está em uso em agendamentos).', 409);
            throw $e;
        }
        ok('Serviço excluído com sucesso!');
    }
}
