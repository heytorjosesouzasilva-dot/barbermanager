# 💈 BarberManager Mobile

Aplicativo Android (Kotlin + Jetpack Compose, mesma paleta do sistema web) de gestão de barbearia, convertido do sistema web em PHP.
Projeto Final — Desenvolvimento Mobile 2026/2.

## Arquitetura

```
 Telas (Compose)  ->  ViewModels  ->  Repository  ->  data/backend (Kotlin + JDBC)  --PostgreSQL + SSL-->  Aiven
```

Tudo é Kotlin: o app conecta direto no PostgreSQL do Aiven, sem servidor PHP no meio.
A pasta `data/backend` é o PHP reescrito em Kotlin, arquivo por arquivo,
com as mesmas tabelas, o mesmo SQL (ajustado para PostgreSQL), as mesmas validações e as mesmas mensagens:

| PHP (sistema original)        | Kotlin (este app)                    |
|-------------------------------|--------------------------------------|
| `config.local.php`            | `local.properties` (não vai pro GitHub) |
| `lib.php` → `db()`            | `data/backend/Banco.kt`              |
| `lib.php` (resto)             | `data/backend/Lib.kt`                |
| `public/index.php`            | `data/repository/Repository.kt`      |
| `routes/dashboard.php`        | `data/backend/Dashboard.kt`          |
| `routes/clientes.php`         | `data/backend/Clientes.kt`           |
| `routes/servicos.php`         | `data/backend/Servicos.kt`           |
| `routes/funcionarios.php`     | `data/backend/Funcionarios.kt`       |
| `routes/agendamentos.php`     | `data/backend/Agendamentos.kt`       |
| `routes/financeiro.php`       | `data/backend/Financeiro.kt`         |

Cada `rota_xxx($metodo, $id)` do PHP virou funções com o nome do método HTTP:
`clientesGet(busca)`, `clientesPost(dados)`, `clientesPut(id, dados)`, `clientesDelete(id)`.
Os auxiliares têm os mesmos nomes: `linhas()`, `linha()`, `escrever()`, `ultimoId()`, `transacao()`, `fail()`, `ok()`,
`cpfValido()`, `dataHoraValida()`, `mesParam()`...

## Funcionalidades (RFs)

| Módulo | O que faz |
|---|---|
| Login | Usuário e senha definidos no `local.properties` (`app.user` / `app.pass`); botão "Sair" na tela inicial |
| Início | Painel com contadores (clientes, funcionários, serviços ativos, agendamentos de hoje, faturamento do mês) |
| Clientes | CRUD, busca em tempo real, validação de CPF/e-mail, programa de fidelidade (pontos e níveis), ligar e WhatsApp |
| Serviços | CRUD (preço, duração, ativo) |
| Funcionários | CRUD de barbeiros (comissão, especialidade) |
| Agendamentos | CRUD com vários serviços, filtro por data/status, **bloqueio de conflito de horário**, troca rápida de status |
| Financeiro | Resumo mensal (receita, comissões, despesas, lucro), comissão por barbeiro, pagamentos e despesas (CRUD) |

Recurso do dispositivo: **discador e WhatsApp** (Intents) a partir do cadastro do cliente.

## Como executar

1. No painel do Aiven (serviço PostgreSQL → *Overview* → *Connection information*), copie hospedagem, porta, usuário, senha e banco.
2. Abra (ou crie) o arquivo `local.properties` na **pasta raiz do projeto** (o mesmo onde fica o `sdk.dir`) e acrescente:
   ```properties
   db.host=banco-de-dados-barbearia-01.k.aivencloud.com
   db.port=21648
   db.user=avnadmin
   db.pass=SUA_SENHA
   db.name=defaultdb

   # login do app (se não preencher, fica admin / admin123)
   app.user=admin
   app.pass=SUA_SENHA_DO_APP
   ```
   Esse arquivo está no `.gitignore` e **não vai para o GitHub** (igual ao `config.local.php`).
3. Se o banco ainda não tem as tabelas, execute `database/schema.sql` nele uma vez (no Aiven: *Query editor*, ou pelo DBeaver/psql).
   Se elas já existem, não precisa.
4. Android Studio → **Open** → pasta raiz deste repositório → aguarde o *Gradle Sync* → Run ▶.

Depois de mudar o `local.properties`, rode o app de novo (os dados entram no app na hora de compilar).

### Se aparecer erro de conexão

- **"Banco não configurado"**: faltou preencher o `local.properties` (passo 2), ou ele não está na pasta raiz.
- **"Sem conexão com o banco do Aiven"**: confira se o serviço está ligado (*Running*) no Aiven, o host/porta
  e a internet do celular/emulador. Se você restringiu *Allowed IP addresses* no Aiven, o celular precisa estar
  liberado (para testes, `0.0.0.0/0`).
- **"Usuário ou senha do banco incorretos"**: confira `db.user` e `db.pass`.
- **"Tabela não encontrada"**: faltou executar o `database/schema.sql` (passo 3).

## Estrutura

```
app/src/main/java/com/barbermanager/app/
  data/backend/      conexão com o PostgreSQL do Aiven + regras de negócio (o "PHP" em Kotlin)
  data/model/        modelos (dados de cada tela)
  data/repository/   Repository: chama o backend em segundo plano e converte erros em mensagens (papel do index.php)
  ui/common/         componentes reutilizáveis, ViewModel base, validadores, formatadores
  ui/login/          tela de login e sessão
  ui/{home,clientes,servicos,funcionarios,agendamentos,financeiro}/   Screen + ViewModel
  ui/navigation/     NavHost e rotas
database/schema.sql  esquema do PostgreSQL (criar as tabelas)
docs/                rascunho da documentação (seções 9–12) e registro de testes
```

## Segurança

- Conexão com o Aiven sempre criptografada (SSL obrigatório).
- Consultas preparadas (`?`), nunca concatenando o texto digitado no SQL.
- As credenciais ficam fora do GitHub (`local.properties`), mas vão dentro do APK. Isso é aceitável para o
  projeto da disciplina; num app publicado, o certo é ter um servidor entre o app e o banco.
