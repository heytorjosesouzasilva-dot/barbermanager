<?php
/* /api/funcionarios (barbeiros) — GET, POST, PUT /{id}, DELETE /{id} */

function funcionario_dados($b)
{
    $nome  = texto($b, 'nome');
    $tel   = texto($b, 'telefone');
    $email = texto($b, 'email');
    $espec = texto($b, 'especialidade');
    $com   = isset($b['percentual_comissao']) ? (float) $b['percentual_comissao'] : -1.0;

    if ($nome === '' || mb_strlen($nome) > 100) fail('Informe o nome (até 100 caracteres).');
    if ($tel === '' || mb_strlen($tel) > 20)    fail('Informe o telefone (até 20 caracteres).');
    if ($email !== '' && (mb_strlen($email) > 120 || !filter_var($email, FILTER_VALIDATE_EMAIL))) fail('E-mail inválido.');
    if (mb_strlen($espec) > 100) fail('Especialidade muito longa (até 100 caracteres).');
    if ($com < 0 || $com > 100) fail('A comissão deve ficar entre 0 e 100%.');
    return array($nome, $tel, $email === '' ? null : $email, $espec, $com);
}

function rota_funcionarios($metodo, $id)
{
    if ($metodo === 'GET') {
        $saida = array();
        foreach (linhas("SELECT p.id_pessoa AS id, p.nome, p.telefone, p.email, b.percentual_comissao, b.especialidade
                         FROM pessoa p INNER JOIN barbeiro b ON b.id = p.id_pessoa ORDER BY p.nome") as $f) {
            $saida[] = array(
                'id'                  => (int) $f['id'],
                'nome'                => $f['nome'],
                'telefone'            => $f['telefone'],
                'email'               => $f['email'],
                'especialidade'       => $f['especialidade'],
                'percentual_comissao' => (float) $f['percentual_comissao'],
            );
        }
        json_saida($saida);
    }

    if ($metodo === 'POST') {
        list($nome, $tel, $email, $espec, $com) = funcionario_dados(corpo());
        $novo = transacao(function () use ($nome, $tel, $email, $espec, $com) {
            escrever("INSERT INTO pessoa (nome, telefone, email) VALUES (?, ?, ?)", array($nome, $tel, $email));
            $novo = ultimo_id();
            escrever("INSERT INTO barbeiro (id, percentual_comissao, especialidade) VALUES (?, ?, ?)", array($novo, $com, $espec));
            return $novo;
        });
        ok('Funcionário cadastrado com sucesso!', 201, array('id' => $novo));
    }

    $id = (int) $id;
    if ($id <= 0) fail('Informe o id do funcionário.');

    if ($metodo === 'PUT') {
        if (!linha("SELECT id FROM barbeiro WHERE id = ?", array($id))) fail('Funcionário não encontrado.', 404);
        list($nome, $tel, $email, $espec, $com) = funcionario_dados(corpo());
        transacao(function () use ($id, $nome, $tel, $email, $espec, $com) {
            escrever("UPDATE pessoa SET nome = ?, telefone = ?, email = ? WHERE id_pessoa = ?", array($nome, $tel, $email, $id));
            escrever("UPDATE barbeiro SET percentual_comissao = ?, especialidade = ? WHERE id = ?", array($com, $espec, $id));
        });
        ok('Funcionário atualizado com sucesso!', 200, array('id' => $id));
    }

    if ($metodo === 'DELETE') {
        try {
            transacao(function () use ($id) {
                escrever("DELETE FROM barbeiro WHERE id = ?", array($id));
                escrever("DELETE FROM pessoa WHERE id_pessoa = ? AND NOT EXISTS (SELECT 1 FROM cliente WHERE id = ?)", array($id, $id));
            });
        } catch (mysqli_sql_exception $e) {
            if ((int) $e->getCode() === 1451) fail('Este funcionário possui agendamentos vinculados e não pode ser excluído.', 409);
            throw $e;
        }
        ok('Funcionário excluído com sucesso!');
    }
}
