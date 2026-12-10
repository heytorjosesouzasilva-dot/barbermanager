-- ============================================================================
-- BarberManager — esquema MySQL (RECONSTRUÍDO a partir do código PHP enviado).
-- Se o seu banco no Aiven JÁ existe, NÃO execute este arquivo: ele serve apenas
-- como referência das tabelas/colunas que o app usa, ou para criar um banco novo.
-- Se algum nome de coluna do seu banco for diferente, ajuste em app/.../data/backend/*.kt
-- ============================================================================

CREATE TABLE IF NOT EXISTS pessoa (
  id_pessoa INT AUTO_INCREMENT PRIMARY KEY,
  nome      VARCHAR(100) NOT NULL,
  telefone  VARCHAR(20)  NOT NULL,
  email     VARCHAR(120) NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS cliente (
  id              INT PRIMARY KEY,
  cpf             CHAR(11) NULL UNIQUE,
  data_nascimento DATE NULL,
  FOREIGN KEY (id) REFERENCES pessoa(id_pessoa)
);

CREATE TABLE IF NOT EXISTS barbeiro (
  id                  INT PRIMARY KEY,
  percentual_comissao DECIMAL(5,2) NOT NULL DEFAULT 0,
  especialidade       VARCHAR(100) NOT NULL DEFAULT '',
  FOREIGN KEY (id) REFERENCES pessoa(id_pessoa)
);

CREATE TABLE IF NOT EXISTS servico (
  id_servico      INT AUTO_INCREMENT PRIMARY KEY,
  nome            VARCHAR(100) NOT NULL,
  preco_base      DECIMAL(10,2) NOT NULL,
  duracao_minutos INT NOT NULL DEFAULT 30,
  ativo           TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS agendamento (
  id_agendamento INT AUTO_INCREMENT PRIMARY KEY,
  data_hora      DATETIME NOT NULL,
  status         VARCHAR(20) NOT NULL DEFAULT 'agendado',
  id_cliente     INT NOT NULL,
  id_barbeiro    INT NOT NULL,
  CHECK (status IN ('agendado','confirmado','concluido','cancelado','faltou')),
  FOREIGN KEY (id_cliente)  REFERENCES cliente(id),
  FOREIGN KEY (id_barbeiro) REFERENCES barbeiro(id)
);

CREATE TABLE IF NOT EXISTS agendamento_servico (
  id_agendamento INT NOT NULL,
  id_servico     INT NOT NULL,
  PRIMARY KEY (id_agendamento, id_servico),
  FOREIGN KEY (id_agendamento) REFERENCES agendamento(id_agendamento) ON DELETE CASCADE,
  FOREIGN KEY (id_servico)     REFERENCES servico(id_servico)
);

CREATE TABLE IF NOT EXISTS pagamento (
  id_pagamento    INT AUTO_INCREMENT PRIMARY KEY,
  id_agendamento  INT NOT NULL UNIQUE,
  forma_pagamento VARCHAR(20) NOT NULL,
  valor_pago      DECIMAL(10,2) NOT NULL,
  data_pagamento  DATETIME NOT NULL,
  CHECK (forma_pagamento IN ('dinheiro','pix','cartao_debito','cartao_credito')),
  FOREIGN KEY (id_agendamento) REFERENCES agendamento(id_agendamento)
);

CREATE TABLE IF NOT EXISTS despesa (
  id_despesa    INT AUTO_INCREMENT PRIMARY KEY,
  descricao     VARCHAR(150) NOT NULL,
  valor         DECIMAL(10,2) NOT NULL,
  data_registro DATE NOT NULL,
  tipo_despesa  VARCHAR(50) NOT NULL
);
