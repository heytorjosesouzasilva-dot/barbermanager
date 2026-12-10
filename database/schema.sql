-- ============================================================================
-- BarberManager — esquema PostgreSQL (Aiven), reconstruído a partir do sistema PHP.
-- Se as tabelas JÁ existem no seu banco, NÃO execute este arquivo.
-- Se o banco está vazio, execute uma vez (Aiven Console > Query editor, ou psql/DBeaver).
-- ============================================================================

CREATE TABLE IF NOT EXISTS pessoa (
  id_pessoa SERIAL PRIMARY KEY,
  nome      VARCHAR(100) NOT NULL,
  telefone  VARCHAR(20)  NOT NULL,
  email     VARCHAR(120) NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS cliente (
  id              INT PRIMARY KEY REFERENCES pessoa(id_pessoa),
  cpf             CHAR(11) NULL UNIQUE,
  data_nascimento DATE NULL
);

CREATE TABLE IF NOT EXISTS barbeiro (
  id                  INT PRIMARY KEY REFERENCES pessoa(id_pessoa),
  percentual_comissao NUMERIC(5,2) NOT NULL DEFAULT 0,
  especialidade       VARCHAR(100) NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS servico (
  id_servico      SERIAL PRIMARY KEY,
  nome            VARCHAR(100) NOT NULL,
  preco_base      NUMERIC(10,2) NOT NULL,
  duracao_minutos INT NOT NULL DEFAULT 30,
  ativo           SMALLINT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS agendamento (
  id_agendamento SERIAL PRIMARY KEY,
  data_hora      TIMESTAMP NOT NULL,
  status         VARCHAR(20) NOT NULL DEFAULT 'agendado'
                 CHECK (status IN ('agendado','confirmado','concluido','cancelado','faltou')),
  id_cliente     INT NOT NULL REFERENCES cliente(id),
  id_barbeiro    INT NOT NULL REFERENCES barbeiro(id)
);

CREATE TABLE IF NOT EXISTS agendamento_servico (
  id_agendamento INT NOT NULL REFERENCES agendamento(id_agendamento) ON DELETE CASCADE,
  id_servico     INT NOT NULL REFERENCES servico(id_servico),
  PRIMARY KEY (id_agendamento, id_servico)
);

CREATE TABLE IF NOT EXISTS pagamento (
  id_pagamento    SERIAL PRIMARY KEY,
  id_agendamento  INT NOT NULL UNIQUE REFERENCES agendamento(id_agendamento),
  forma_pagamento VARCHAR(20) NOT NULL
                  CHECK (forma_pagamento IN ('dinheiro','pix','cartao_debito','cartao_credito')),
  valor_pago      NUMERIC(10,2) NOT NULL,
  data_pagamento  TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS despesa (
  id_despesa    SERIAL PRIMARY KEY,
  descricao     VARCHAR(150) NOT NULL,
  valor         NUMERIC(10,2) NOT NULL,
  data_registro DATE NOT NULL,
  tipo_despesa  VARCHAR(50) NOT NULL
);
