# 💈 BarberManager Mobile

Aplicativo Android (Kotlin + Jetpack Compose, mesma paleta do sistema web) de gestão de barbearia, convertido do sistema web em PHP.
Projeto Final — Desenvolvimento Mobile 2026/2.

## Arquitetura

```
 Telas (Compose)  ->  ViewModels  ->  Repository  ->  data/backend (Kotlin)  ->  SQLite no celular
```

Tudo é Kotlin e roda dentro do app: não precisa de servidor PHP, internet nem MySQL.
A pasta `data/backend` é a "API" do sistema PHP reescrita em Kotlin, arquivo por arquivo,
com as mesmas tabelas, as mesmas consultas SQL, as mesmas validações e as mesmas mensagens:

| PHP (sistema original)        | Kotlin (este app)                    |
|-------------------------------|--------------------------------------|
| `database/schema.sql`         | `data/backend/Banco.kt`              |
| `lib.php`                     | `data/backend/Lib.kt`                |
| `public/index.php`            | `data/repository/Repository.kt`      |
| `routes/dashboard.php`        | `data/backend/Dashboard.kt`          |
| `routes/clientes.php`         | `data/backend/Clientes.kt`           |
| `routes/servicos.php`         | `data/backend/Servicos.kt`           |
| `routes/funcionarios.php`     | `data/backend/Funcionarios.kt`       |
| `routes/agendamentos.php`     | `data/backend/Agendamentos.kt`       |
| `routes/financeiro.php`       | `data/backend/Financeiro.kt`         |

Cada `rota_xxx($metodo, $id)` do PHP virou funções com o nome do método HTTP:
`clientesGet(busca)`, `clientesPost(dados)`, `clientesPut(id, dados)`, `clientesDelete(id)`.
Os auxiliares têm os mesmos nomes: `linhas()`, `linha()`, `escrever()`, `transacao()`, `fail()`, `ok()`,
`cpfValido()`, `dataHoraValida()`, `mesParam()`...

## Funcionalidades (RFs)

| Módulo | O que faz |
|---|---|
| Início | Painel com contadores (clientes, funcionários, serviços ativos, agendamentos de hoje, faturamento do mês) |
| Clientes | CRUD, busca em tempo real, validação de CPF/e-mail, programa de fidelidade (pontos e níveis), ligar e WhatsApp |
| Serviços | CRUD (preço, duração, ativo) |
| Funcionários | CRUD de barbeiros (comissão, especialidade) |
| Agendamentos | CRUD com vários serviços, filtro por data/status, **bloqueio de conflito de horário**, troca rápida de status |
| Financeiro | Resumo mensal (receita, comissões, despesas, lucro), comissão por barbeiro, pagamentos e despesas (CRUD) |

Recurso do dispositivo: **discador e WhatsApp** (Intents) a partir do cadastro do cliente.

## Como executar

1. Android Studio (Ladybug ou mais novo) → **Open** → escolha a pasta raiz deste repositório. Aguarde o *Gradle Sync*.
2. Run ▶ (emulador ou celular).

O banco começa vazio. Os dados ficam salvos no aparelho (`barbermanager.db`) e continuam lá ao fechar o app.

## Estrutura

```
app/src/main/java/com/barbermanager/app/
  data/backend/      banco SQLite + regras de negócio (o "PHP" em Kotlin)
  data/model/        modelos (dados de cada tela)
  data/repository/   Repository: chama o backend em segundo plano e converte erros em mensagens
  ui/common/         componentes reutilizáveis, ViewModel base, validadores, formatadores
  ui/{home,clientes,servicos,funcionarios,agendamentos,financeiro}/   Screen + ViewModel
  ui/navigation/     NavHost e rotas
docs/                rascunho da documentação (seções 9–12) e registro de testes
```

## Segurança

- Consultas com parâmetros (`?`), nunca concatenando o texto digitado no SQL.
- Chaves estrangeiras ligadas: não dá para excluir cliente/barbeiro/serviço que está em uso.
