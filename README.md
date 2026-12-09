# 💈 BarberManager Mobile

Aplicativo Android (Kotlin + Jetpack Compose, mesma paleta do sistema web) de gestão de barbearia, convertido do sistema web em PHP.
Projeto Final — Desenvolvimento Mobile 2026/2.

## Arquitetura

```
 App Android (Kotlin/Compose)  --HTTP/JSON (Retrofit)-->  API PHP (backend/)  --MySQL + SSL-->  Aiven
```

O app **não** acessa o Aiven diretamente: colocar usuário/senha do banco dentro de um APK expõe as
credenciais a qualquer pessoa. A API em `backend/` (reaproveitando o PHP do projeto) guarda as
credenciais e conversa com o MySQL do Aiven. O app só conhece a URL da API.

## Funcionalidades (RFs)

| Módulo | O que faz |
|---|---|
| Início | Painel com contadores (clientes, funcionários, serviços ativos, agendamentos de hoje, faturamento do mês) |
| Clientes | CRUD, busca em tempo real, validação de CPF/e-mail, programa de fidelidade (pontos e níveis), ligar e WhatsApp |
| Serviços | CRUD (preço, duração, ativo) |
| Funcionários | CRUD de barbeiros (comissão, especialidade) |
| Agendamentos | CRUD com vários serviços, filtro por data/status, **bloqueio de conflito de horário**, troca rápida de status |
| Financeiro | Resumo mensal (receita, comissões, despesas, lucro), comissão por barbeiro, pagamentos e despesas (CRUD) |
| Configurações | Troca a URL da API (salva em SharedPreferences) e testa a conexão |

Recurso do dispositivo: **discador e WhatsApp** (Intents) a partir do cadastro do cliente.

## Como executar

### 1) API PHP conectada ao Aiven

Requisitos: PHP 7.4+ com extensão `mysqli`.

1. No painel do Aiven: copie host, porta, usuário, senha e baixe o **CA certificate** (`ca.pem`).
2. Em `backend/`: copie `config.example.php` para `config.local.php`, preencha os dados e coloque o `ca.pem` na mesma pasta.
   (Esses dois arquivos estão no `.gitignore` e **não vão para o GitHub**.)
3. Em *Allowed IP addresses* do serviço Aiven, libere o IP de onde a API roda.
4. Se o banco ainda estiver vazio, execute `database/schema.sql` nele.
5. Suba a API:
   ```bash
   cd backend
   php -S 0.0.0.0:8000 -t public public/index.php
   ```
6. Teste no navegador: `http://localhost:8000/api/ping` → `{"mensagem":"API online e conectada ao banco."}`

### 2) App Android

1. Android Studio (Ladybird ou mais novo) → **Open** → escolha a pasta raiz deste repositório. Aguarde o *Gradle Sync*.
2. Emulador: já funciona com `http://10.0.2.2:8000/` (é o "localhost" do PC visto pelo emulador).
   Celular real: abra **Configurações** no app e informe `http://IP-DO-PC:8000/` (PC e celular na mesma rede).
3. Run ▶.

> O Android Studio baixa o Gradle 8.9 sozinho. Se quiser usar `./gradlew` no terminal, rode `gradle wrapper` uma vez.

## Estrutura

```
app/src/main/java/com/barbermanager/app/
  data/model/        modelos (DTOs) e entradas
  data/remote/       ApiService (Retrofit) + ApiProvider (URL salva em SharedPreferences)
  data/repository/   Repository: chama a API e converte erros em mensagens
  ui/common/         componentes reutilizáveis, ViewModel base, validadores, formatadores
  ui/{home,clientes,servicos,funcionarios,agendamentos,financeiro,config}/   Screen + ViewModel
  ui/navigation/     NavHost e rotas
backend/             API REST em PHP (routes/*.php)
database/schema.sql  esquema reconstruído a partir do PHP original (referência)
docs/                rascunho da documentação (seções 9–12) e registro de testes
```

## Endpoints da API

`GET /api/ping` · `GET /api/dashboard` · `/api/clientes` · `/api/servicos` · `/api/funcionarios` ·
`/api/agendamentos` · `GET /api/agendamentos-pendentes` · `/api/pagamentos` · `/api/despesas` ·
`GET /api/resumo?mes=AAAA-MM` · `GET /api/comissoes?mes=AAAA-MM`
(CRUD = `GET` lista, `POST` cria, `PUT /{id}` altera, `DELETE /{id}` exclui; erros em `{"erro":"..."}`).

## Segurança

- Credenciais do banco ficam só em `backend/config.local.php` / variáveis de ambiente.
- Consultas com *prepared statements* (o PHP original usava concatenação de SQL).
- `network_security_config.xml` libera HTTP apenas para desenvolvimento; em produção use HTTPS.

## Erro "Sem conexão com a API" — checklist

O app mostra o motivo real na linha **Detalhe:** da mensagem. Siga esta ordem:

1. **A API está rodando?** No PC, abra `http://localhost:8000/api/ping` no navegador.
   - Não abre → o servidor PHP não está no ar (passo 5 do "Como executar"). Deixe o terminal aberto.
   - Abre com `{"erro": ...}` → a API está no ar, mas o banco não: confira `backend/config.local.php`, o `ca.pem`
     e a liberação do seu IP em *Allowed IP addresses* no Aiven.
   - Abre com `{"mensagem":"API online e conectada ao banco."}` → tudo certo no PC.
2. **URL certa no app?** Emulador = `http://10.0.2.2:8000/`. Celular real = `http://IP-DO-PC:8000/` (mesmo Wi-Fi;
   libere a porta 8000 no firewall do Windows).
3. **Usa USBWebserver/Apache em vez de `php -S`?** Copie a pasta `backend` para a pasta do servidor (ex.: `root/barbermanager/backend`)
   e use no app `http://10.0.2.2:8080/barbermanager/backend/public/` (ajuste a porta). O Apache precisa de `mod_rewrite`
   e `AllowOverride All` para o `.htaccess` funcionar.
4. Depois de mudar a URL em **Configurações**, toque em **Testar conexão**.
