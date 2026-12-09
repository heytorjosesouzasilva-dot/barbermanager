<?php
/* /api/clientes  — GET (lista + busca), POST, PUT /{id}, DELETE /{id} */

function nivel_fidelidade($pontos)
{
    if ($pontos >= (int) cfg('pontos_ouro', 100))  return 'Ouro';
    if ($pontos >= (int) cfg('pontos_prata', 50))  return 'Prata';
    return 'Bronze';
}

function cliente_dados($b)
{
    $nome  = texto($b, 'nome');
    $tel   = texto($b, 'telefone');
    $email = texto($b, 'email');
    $cpf   = preg_replace('/\D/', '', texto($b, 'cpf'));
    $nasc  = texto($b, 'data_nascimento');

    if ($nome === '' || mb_strlen($nome) > 100) fail('Informe o nome (até 100 caracteres).');
    if ($tel === '' || mb_strlen($tel) > 20)    fail('Informe o telefone (até 20 caracteres).');
    if ($email !== '' && (mb_strlen($email) > 120 || !filter_var($email, FILTER_VALIDATE_EMAIL))) fail('E-mail inválido.');
    if ($cpf !== '' && !cpf_valido($cpf)) fail('CPF inválido.');
    if ($nasc !== '') {
        data_valida($nasc, 'Data de nascimento inválida.');
        if ($nasc > date('Y-m-d')) fail('Data de nascimento inválida.');
    }
    // campos opcionais vazios viram NULL (a UNIQUE não aceita dois vazios)
    return array($nome, $tel, $email === '' ? null : $email, $cpf === '' ? null : $cpf, $nasc === '' ? null : $nasc);
}

function rota_clientes($metodo, $id)
{
    $reais = max(1, (int) cfg('reais_por_ponto', 10));

    if ($metodo === 'GET') {
        $busca = isset($_GET['busca']) ? trim($_GET['busca']) : '';
        $sql = "SELECT p.id_pessoa AS id, p.nome, p.telefone, p.email, c.cpf, c.data_nascimento,
                       COALESCE(f.gasto, 0) AS gasto, COALESCE(f.visitas, 0) AS visitas
                FROM pessoa p
                INNER JOIN cliente c ON c.id = p.id_pessoa
                LEFT JOIN (
                    SELECT a.id_cliente, SUM(pg.valor_pago) AS gasto, COUNT(*) AS visitas
                    FROM agendamento a
                    INNER JOIN pagamento pg ON pg.id_agendamento = a.id_agendamento
                    WHERE a.status <> 'cancelado'
                    GROUP BY a.id_cliente
                ) f ON f.id_cliente = c.id ";
        $params = array();
        if ($busca !== '') {
            $sql .= "WHERE p.nome LIKE ? OR p.telefone LIKE ? OR p.email LIKE ? ";
            $like = '%' . $busca . '%';
            $params = array($like, $like, $like);
        }
        $sql .= "ORDER BY p.nome";

        $saida = array();
        foreach (linhas($sql, $params) as $r) {
            $pontos = (int) floor(((float) $r['gasto']) / $reais);
            $saida[] = array(
                'id'              => (int) $r['id'],
                'nome'            => $r['nome'],
                'telefone'        => $r['telefone'],
                'email'           => $r['email'],
                'cpf'             => $r['cpf'],
                'data_nascimento' => $r['data_nascimento'],
                'visitas'         => (int) $r['visitas'],
                'gasto'           => (float) $r['gasto'],
                'pontos'          => $pontos,
                'nivel'           => nivel_fidelidade($pontos),
            );
        }
        json_saida($saida);
    }

    if ($metodo === 'POST') {
        list($nome, $tel, $email, $cpf, $nasc) = cliente_dados(corpo());
        $novo = transacao(function () use ($nome, $tel, $email, $cpf, $nasc) {
            escrever("INSERT INTO pessoa (nome, telefone, email) VALUES (?, ?, ?)", array($nome, $tel, $email));
            $novo = ultimo_id();
            escrever("INSERT INTO cliente (id, cpf, data_nascimento) VALUES (?, ?, ?)", array($novo, $cpf, $nasc));
            return $novo;
        });
        ok('Cliente cadastrado com sucesso!', 201, array('id' => $novo));
    }

    $id = (int) $id;
    if ($id <= 0) fail('Informe o id do cliente.');

    if ($metodo === 'PUT') {
        if (!linha("SELECT id FROM cliente WHERE id = ?", array($id))) fail('Cliente não encontrado.', 404);
        list($nome, $tel, $email, $cpf, $nasc) = cliente_dados(corpo());
        transacao(function () use ($id, $nome, $tel, $email, $cpf, $nasc) {
            escrever("UPDATE pessoa SET nome = ?, telefone = ?, email = ? WHERE id_pessoa = ?", array($nome, $tel, $email, $id));
            escrever("UPDATE cliente SET cpf = ?, data_nascimento = ? WHERE id = ?", array($cpf, $nasc, $id));
        });
        ok('Cliente atualizado com sucesso!', 200, array('id' => $id));
    }

    if ($metodo === 'DELETE') {
        try {
            transacao(function () use ($id) {
                escrever("DELETE FROM cliente WHERE id = ?", array($id));
                escrever("DELETE FROM pessoa WHERE id_pessoa = ? AND NOT EXISTS (SELECT 1 FROM barbeiro WHERE id = ?)", array($id, $id));
            });
        } catch (mysqli_sql_exception $e) {
            if ((int) $e->getCode() === 1451) fail('Este cliente possui agendamentos vinculados e não pode ser excluído.', 409);
            throw $e;
        }
        ok('Cliente excluído com sucesso!');
    }
}
