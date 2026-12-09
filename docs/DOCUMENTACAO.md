# Rascunho para o template interdisciplinar (Seções 9 a 12)

> Este texto é um ponto de partida: confira com o app rodando, troque pelos nomes do seu grupo e
> acrescente as **capturas de tela** (obrigatórias). Só documente o que realmente funciona no seu teste.

## Seção 9 — Protótipos das interfaces

| Tela | Elementos | Ações / navegação |
|---|---|---|
| Início | Cards de contadores, grade de módulos | Toca num módulo → abre a tela; engrenagem → Configurações |
| Clientes | Busca, cards com nível de fidelidade, FAB "+" | Novo/Editar (bottom sheet), Excluir (confirmação), Ligar, WhatsApp |
| Serviços | Lista com preço/duração/ativo | Novo/Editar/Excluir |
| Funcionários | Lista com comissão/especialidade | Novo/Editar/Excluir |
| Agendamentos | Filtro de data e status, cards | Novo/Editar, mudar status (menu ⋮), Excluir |
| Financeiro | Seletor de mês, abas Resumo/Pagamentos/Despesas | Registrar pagamento, lançar despesa |
| Configurações | Campo de URL, Salvar, Testar conexão | Voltar |

Fluxo principal: **Início → Clientes → Novo → Agendamentos → Novo → Financeiro → Registrar pagamento**.

## Seção 10 — UX e decisões de interface

| Técnica | Onde | Justificativa |
|---|---|---|
| Validação em tempo real e mensagens por campo | Formulários | Evita enviar dados inválidos (CPF, e-mail, valores) |
| Estados de carregando / vazio / erro com "Tentar novamente" | Todas as listas | O usuário sempre sabe o que está acontecendo |
| Confirmação antes de excluir | Todos os módulos | Previne perda acidental de dados |
| Erro do servidor dentro do formulário | Agendamento (conflito de horário) | A mensagem não some atrás da janela |
| Busca com *debounce* de 300 ms | Clientes | Menos requisições enquanto digita |
| Tema claro com barra slate e destaque âmbar (mesma paleta do sistema web), cards consistentes | App todo | Identidade visual de barbearia |

## Seção 11 — Integração com a API

- **Tecnologia:** Retrofit 2 + OkHttp + Gson; chamadas `suspend` em `ViewModel` (`viewModelScope`).
- **Backend:** PHP (`backend/`) → MySQL no Aiven (SSL, `ca.pem`).
- **Endpoints:** ver README. Exemplos:
  - `GET /api/clientes?busca=ana` → lista de clientes com pontos e nível.
  - `POST /api/agendamentos` com `{"id_cliente":1,"id_barbeiro":2,"data_hora":"2026-12-11 14:30","status":"agendado","servicos":[1,3]}` → `201 {"mensagem":"...","id":10}`.
  - Conflito de horário → `409 {"erro":"O barbeiro já tem um atendimento..."}`.
- **Código para explicar na defesa:** `data/repository/Repository.kt` (função `call`), `ui/common/BaseViewModel.kt` (`mutate`), `backend/routes/agendamentos.php` (`conflito`).
- **Persistência:** dados de negócio no MySQL (Aiven), acessados pela API; URL da API em SharedPreferences.

## Seção 12 — Uso de IA

Preencha com o que **você realmente** fez: ferramenta (ex.: Claude), finalidade (conversão do PHP para Kotlin/Compose),
prompts relevantes e **pelo menos uma situação em que a resposta precisou de correção** (ex.: erro de Gradle, URL do
emulador, ajuste de coluna do banco). Todos do grupo devem conseguir explicar e alterar o código.

## Registro de testes (modelo)

| # | Cenário | Esperado | Obtido | Problema |
|---|---|---|---|---|
| 1 | Abrir o app com a API no ar | Painel com números | | |
| 2 | Abrir com a API desligada | Mensagem de erro + "Tentar novamente" | | |
| 3 | Cadastrar cliente com CPF inválido | Erro no campo | | |
| 4 | Cadastrar cliente válido | Aparece na lista | | |
| 5 | Agendar no mesmo horário do mesmo barbeiro | Erro de conflito | | |
| 6 | Registrar pagamento | Agendamento vira "Concluído" | | |
| 7 | Excluir cliente com agendamentos | Mensagem de vínculo | | |
| 8 | Fechar e reabrir o app | URL da API mantida | | |
