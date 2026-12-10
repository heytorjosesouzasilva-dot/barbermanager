-- ============================================================================
-- BarberManager — esquema do banco PostgreSQL no Aiven (o mesmo que o app usa).
-- Se as tabelas JÁ existem no seu banco, NÃO execute este arquivo.
-- ============================================================================

-- 1. Tabela PESSOA (Base para cliente e barbeiro)
CREATE TABLE pessoa (
    id_pessoa SERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    telefone VARCHAR(20),
    email VARCHAR(100) UNIQUE
);

-- 2. Tabela CLIENTE
CREATE TABLE cliente (
    id_cliente SERIAL PRIMARY KEY,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    data_nascimento DATE,
    fk_pessoa_id_pessoa INT UNIQUE NOT NULL,
    CONSTRAINT fk_cliente_pessoa FOREIGN KEY (fk_pessoa_id_pessoa) REFERENCES pessoa(id_pessoa)
);

-- 3. Tabela BARBEIRO
CREATE TABLE barbeiro (
    id_barbeiro SERIAL PRIMARY KEY,
    especialidade VARCHAR(100),
    percentual_comissao DECIMAL(5,2),
    fk_pessoa_id_pessoa INT UNIQUE NOT NULL,
    CONSTRAINT fk_barbeiro_pessoa FOREIGN KEY (fk_pessoa_id_pessoa) REFERENCES pessoa(id_pessoa)
);

-- 4. Tabela SERVICO
CREATE TABLE servico (
    id_servico SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    preco_base DECIMAL(10,2) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE,
    duracao_minutos INT
);

-- 5. Tabela AGENDAMENTO
CREATE TABLE agendamento (
    id_agendamento SERIAL PRIMARY KEY,
    status VARCHAR(30) NOT NULL,
    data_hora TIMESTAMP NOT NULL,
    fk_cliente_id_cliente INT NOT NULL,
    fk_barbeiro_id_barbeiro INT NOT NULL,
    CONSTRAINT fk_agendamento_cliente FOREIGN KEY (fk_cliente_id_cliente) REFERENCES cliente(id_cliente),
    CONSTRAINT fk_agendamento_barbeiro FOREIGN KEY (fk_barbeiro_id_barbeiro) REFERENCES barbeiro(id_barbeiro)
);

-- 6. Tabela PAGAMENTO
CREATE TABLE pagamento (
    id_pagamento SERIAL PRIMARY KEY,
    forma_pagamento VARCHAR(50) NOT NULL,
    valor_pago DECIMAL(10,2) NOT NULL,
    data_pagamento TIMESTAMP NOT NULL,
    fk_agendamento_id_agendamento INT UNIQUE NOT NULL,
    CONSTRAINT fk_pagamento_agendamento FOREIGN KEY (fk_agendamento_id_agendamento) REFERENCES agendamento(id_agendamento)
);

-- 7. Tabela UTILIZA_ (Associação entre Agendamento e Serviço)
CREATE TABLE utiliza_ (
    fk_agendamento_id_agendamento INT NOT NULL,
    fk_servico_id_servico INT NOT NULL,
    PRIMARY KEY (fk_agendamento_id_agendamento, fk_servico_id_servico),
    CONSTRAINT fk_utiliza_agendamento FOREIGN KEY (fk_agendamento_id_agendamento) REFERENCES agendamento(id_agendamento),
    CONSTRAINT fk_utiliza_servico FOREIGN KEY (fk_servico_id_servico) REFERENCES servico(id_servico)
);

-- 8. Tabela DESPESA
CREATE TABLE despesa (
    id_despesa SERIAL PRIMARY KEY,
    descricao VARCHAR(255) NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    data_registro DATE NOT NULL,
    tipo_despesa VARCHAR(50)
);

-- 9. Tabela SERVICO_DESPESA (Associação entre Serviço e Despesa)
CREATE TABLE servico_despesa (
    fk_servico_id_servico INT NOT NULL,
    fk_despesa_id_despesa INT NOT NULL,
    quantidade_utilizada DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (fk_servico_id_servico, fk_despesa_id_despesa),
    CONSTRAINT fk_servicodespesa_servico FOREIGN KEY (fk_servico_id_servico) REFERENCES servico(id_servico),
    CONSTRAINT fk_servicodespesa_despesa FOREIGN KEY (fk_despesa_id_despesa) REFERENCES despesa(id_despesa)
);
