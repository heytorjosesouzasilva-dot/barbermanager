# Rascunho para o template interdisciplinar (Seções 9 a 12)

> Este texto é um ponto de partida: confira com o app rodando, troque pelos nomes do seu grupo e
> acrescente as **capturas de tela** (obrigatórias). Só documente o que realmente funciona no seu teste.

## Seção 9 — Protótipos das interfaces

| Tela | Elementos | Ações / navegação |
|---|---|---|
| Início | Cards de contadores, grade de módulos | Toca num módulo → abre a tela |
| Clientes | Busca, cards com nível de fidelidade, FAB "+" | Novo/Editar (bottom sheet), Excluir (confirmação), Ligar, WhatsApp |
| Serviços | Lista com preço/duração/ativo | Novo/Editar/Excluir |
| Funcionários | Lista com comissão/especialidade | Novo/Editar/Excluir |
| Agendamentos | Filtro de data e status, cards | Novo/Editar, mudar status (menu ⋮), Excluir |
| Financeiro | Seletor de mês, abas Resumo/Pagamentos/Despesas | Registrar pagamento, lançar despesa |

Fluxo principal: **Início → Clientes → Novo → Agendamentos → Novo → Financeiro → Registrar pagamento**.

## Seção 10 — UX e decisões de interface

| Técnica | Onde | Justificativa |
|---|---|---|
| Validação em tempo real e mensagens por campo | Formulários | Evita enviar dados inválidos (CPF, e-mail, valores) |
| Estados de carregando / vazio / erro com "Tentar novamente" | Todas as listas | O usuário sempre sabe o que está acontecendo |
| Confirmação antes de excluir | Todos os módulos | Previne perda acidental de dados |
| Erro de validação dentro do formulário | Agendamento (conflito de horário) | A mensagem não some atrás da janela |
| Busca com *debounce* de 300 ms | Clientes | Menos consultas enquanto digita |
| Tema claro com barra slate e destaque âmbar (mesma paleta do sistema web), cards consistentes | App todo | Identidade visual de barbearia |

## Seção 11 — Integração com o banco de dados

- **Tecnologia:** JDBC (driver `org.postgresql:postgresql` 42.2.8) direto do app para o PostgreSQL do Aiven, com SSL;
  chamadas `suspend` em `ViewModel` (`viewModelScope`), executadas em segundo plano (`Dispatchers.IO`).
- **Origem:** o backend PHP foi reescrito em Kotlin em `data/backend/`, um arquivo para cada arquivo PHP
  (ver tabela no README), com o mesmo SQL (ajustado do MySQL para PostgreSQL), as mesmas validações e as mesmas mensagens.
- **Exemplos:**
  - `clientesGet("ana")` → lista de clientes com pontos e nível (mesmo SQL do `clientes.php`).
  - `agendamentosPost(AgendamentoInput(1, 2, "2026-12-11 14:30", "agendado", listOf(1, 3)))` → `"Agendamento cadastrado com sucesso!"`.
  - Conflito de horário → `"O barbeiro já tem um atendimento que se sobrepõe a esse horário..."`.
- **Código para explicar na defesa:** `data/backend/Banco.kt` (conexão), `data/repository/Repository.kt` (função `call`),
  `ui/common/BaseViewModel.kt` (`mutate`), `data/backend/Agendamentos.kt` (`conflito`).
- **Persistência:** os dados ficam no PostgreSQL do Aiven (nuvem); as credenciais ficam no `local.properties`, fora do GitHub.

## Seção 12 — Uso de IA

Preencha com o que **você realmente** fez: ferramenta (ex.: Claude), finalidade (conversão do PHP para Kotlin/Compose com JDBC),
prompts relevantes e **pelo menos uma situação em que a resposta precisou de correção** (ex.: erro de Gradle, ajuste de
conexão SSL com o Aiven). Todos do grupo devem conseguir explicar e alterar o código.

## Registro de testes (modelo)

| # | Cenário | Esperado | Obtido | Problema |
|---|---|---|---|---|
| 1 | Abrir o app com internet | Painel com os números do banco | | |
| 2 | Abrir sem internet | Mensagem de erro + "Tentar novamente" | | |
| 3 | Cadastrar cliente com CPF inválido | Erro no campo | | |
| 4 | Cadastrar cliente válido | Aparece na lista | | |
| 5 | Agendar no mesmo horário do mesmo barbeiro | Erro de conflito | | |
| 6 | Registrar pagamento | Agendamento vira "Concluído" | | |
| 7 | Excluir cliente com agendamentos | Mensagem de vínculo | | |
| 8 | Cadastrar no app e conferir no Aiven | Registro aparece na tabela | | |
