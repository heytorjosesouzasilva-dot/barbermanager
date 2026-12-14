# BarberManager: roteiro da apresentação e texto de explicação

Texto para a apresentação de 11/12/2026 e para as seções 9 a 12 do PDF.
Segue a ordem pedida nas regras: problema → funcionalidades → demonstração →
integração e persistência → UX e organização do código → dificuldades → uso de IA.

---

## 1. Problema e solução (≈ 1 min)

> Barbearias pequenas ainda controlam horários, clientes e pagamentos em caderno
> ou no WhatsApp. Com isso o mesmo barbeiro recebe dois clientes no mesmo horário, ninguém
> sabe quanto entrou no mês e é difícil calcular a comissão de cada barbeiro.
>
> O **BarberManager** é o aplicativo Android do nosso projeto interdisciplinar. Ele usa o
> **mesmo banco de dados PostgreSQL (Aiven)** das disciplinas de Banco de Dados e Back-End,
> então tudo o que aparece no app são **dados reais do sistema**. Foi feito em
> **Kotlin + Jetpack Compose**.

## 2. Funcionalidades (≈ 1 min)

| Módulo | O que faz |
|---|---|
| Login | Entrada com usuário e senha; botão de sair na Home |
| Home | Saudação, faturamento do mês, agendamentos de hoje, nº de clientes, funcionários e serviços ativos |
| Agendamentos | Cadastrar, editar, excluir, filtrar por data e status, mudar status pelo menu ⋮, **bloqueio de conflito de horário** do barbeiro, soma de valor e duração dos serviços |
| Clientes | CRUD, busca por nome/telefone/e-mail/CPF, **validação de CPF e e-mail**, programa de fidelidade (pontos e nível), **botões Ligar e WhatsApp** |
| Serviços | CRUD com preço, duração e ativo/inativo |
| Funcionários | CRUD de barbeiros com especialidade e % de comissão |
| Financeiro | Resumo do mês (receita, comissões, despesas, lucro), pagamentos e despesas; ao pagar, o agendamento vira "Concluído" |

## 3. Demonstração (o vídeo)

O vídeo já mostra:

| Tempo | Mostra |
|---|---|
| 0:00 | Login |
| 0:20 | Home com os números reais do banco |
| 0:44 | Lista de agendamentos com filtros |
| 0:48 a 1:20 | Novo agendamento: cliente, data, hora, 2 serviços, total R$ 70,00 / 70 min |
| 1:36 a 5:00 | Novo cliente, **CPF inválido sendo recusado**, depois cadastro com sucesso |
| 5:08 | Novo serviço "Barba + Corte" |
| 5:36 | Edição de funcionário (comissão) |
| 5:48 | Financeiro: resumo e despesas |
| 6:00 | Mudança de status pelo menu e edição do agendamento |
| 6:52 a 7:20 | Novo pagamento (PIX), resumo atualizado (R$ 110,00, comissão R$ 27,50, lucro R$ 62,50) |
| 7:40 | Home atualizada com o faturamento novo |

**O que falta mostrar** (vale gravar mais 1 ou 2 minutos):

1. **Recurso do celular** (critério de 2 pontos): tocar em **Ligar** e em **WhatsApp** no card
   de um cliente e mostrar o discador ou o WhatsApp abrindo.
2. **Busca** de cliente (digitar parte do nome ou do CPF).
3. **Excluir com confirmação**, e o erro tratado ao excluir um cliente que tem agendamentos
   ("Este cliente possui agendamentos vinculados...").
4. **Conflito de horário**: agendar o mesmo barbeiro no mesmo horário e mostrar a mensagem
   "O barbeiro já tem um atendimento que se sobrepõe...". É a principal regra de negócio.
5. **Tratamento de erro de conexão**: desligar o Wi-Fi/dados, abrir um módulo, mostrar a tela
   de erro com "Tentar novamente", religar e tocar no botão.
6. **Lista vazia**: um filtro sem resultado (ex.: status "Faltou") mostra a mensagem de vazio.
7. **Cadastrar uma despesa** no Financeiro.
8. **Sair** (logout), terminando de volta na tela de login.

Dica: no calendário da data de nascimento, toque no **ano** no topo do calendário para
escolher o ano direto. Isso evita voltar mês a mês como no vídeo. Na versão nova o
calendário já abre em 2000.

## 4. Integração com os dados e persistência (≈ 1,5 min)

> O app se conecta ao **PostgreSQL do Aiven**, o mesmo banco do projeto interdisciplinar.
> O endereço, o usuário e a senha ficam no `local.properties`, que **não vai para o GitHub**.
> O Gradle transforma esses valores em `BuildConfig` na hora de compilar.
>
> Nós reescrevemos em Kotlin a lógica do back-end que tínhamos em PHP. Cada arquivo do
> back-end virou um arquivo Kotlin com as mesmas "rotas": `clientesGet`, `clientesPost`,
> `clientesPut`, `clientesDelete` e assim por diante, seguindo os verbos HTTP
> GET/POST/PUT/DELETE. O `Lib.kt` faz o papel do `lib.php`: `linhas()`, `linha()`,
> `escrever()` e `transacao()`.
>
> Todas as consultas usam **parâmetros (`?`)**, o que evita SQL injection. Operações com
> várias tabelas (agendamento + serviços, exclusão) rodam em **transação**: se algo falha,
> nada é gravado pela metade.
>
> O `Repository` roda tudo **fora da thread principal** (`Dispatchers.IO`) e transforma os
> erros do banco em mensagens em português: CPF repetido, registro em uso, senha do banco
> errada, sem internet.
>
> A **persistência** é o próprio banco na nuvem: o que é cadastrado no celular aparece no
> sistema web e vice-versa.

Arquivos para mostrar: `Banco.kt`, `Lib.kt`, `Agendamentos.kt` (função `conflito`),
`Repository.kt`. Eles estão no vídeo de código.

### ⚠ Ponto de atenção: a regra pede uma API HTTP

As regras dizem: *"consumir efetivamente a API do Back-End ... utilizando métodos HTTP
adequados"* (critério de 7 pontos, e a seção 11 do PDF pede endpoints e métodos HTTP).
Hoje o app fala **direto com o banco (JDBC)**, sem passar por uma API HTTP. Na apresentação,
expliquem assim:

> "A primeira versão consumia a nossa API PHP com Retrofit. Para o app funcionar sem
> depender de um servidor PHP publicado, levamos a mesma lógica das rotas para dentro do app,
> com os mesmos nomes de rota (GET/POST/PUT/DELETE), e ligamos o app direto ao banco do
> projeto."

Se der tempo, o mais seguro é **perguntar ao professor** se isso é aceito. Se a API PHP
estiver publicada em algum endereço, dá para voltar a usar Retrofit (a primeira versão do
repositório já tinha isso).

## 5. Interface, UX e organização do código (≈ 1 min)

> **UX:** tema escuro e âmbar, a cor de barbearia. Cards com ícones coloridos por módulo e
> avatar com as iniciais do cliente. Formulários em *bottom sheet* com campos obrigatórios
> marcados com `*` e erro embaixo do campo (ex.: "CPF inválido"). Calendário e relógio do
> Android para datas. Mensagem de sucesso em *snackbar*. Confirmação antes de excluir.
> Indicador de carregamento no botão Salvar. Telas de **carregando**, **lista vazia** e
> **erro com "Tentar novamente"**.
>
> **Navegação:** Navigation Compose. Login → Home → módulos, com voltar no topo. Ao sair, a
> pilha é limpa e o botão voltar não retorna para dentro do app.
>
> **Organização:** separado por camadas:
> - `data/backend`: SQL e regras de negócio (equivale ao PHP)
> - `data/repository`: ponte entre telas e banco, com tratamento de erros
> - `data/model`: classes de dados
> - `ui/<módulo>`: uma tela (`Screen`) e um `ViewModel` por módulo (MVVM com `StateFlow`)
> - `ui/common`: componentes reutilizados (formulário, lista com estados, campos, tags)
>
> **Versionamento:** GitHub com histórico de commits e pull requests (#1 a #7), cada um com
> uma etapa: conexão, correções, schema real, login e interface.

## 6. Dificuldades (≈ 1 min)

1. **MySQL x PostgreSQL:** achávamos que o Aiven era MySQL. Era PostgreSQL. Trocamos o driver
   e ajustamos o SQL (`lastval()`, `ILIKE`, `INTERVAL`, `DATE_TRUNC`).
2. **App fechando sozinho ("keeps stopping"):** o driver PostgreSQL novo usa
   `java.lang.management.ManagementFactory`, que **não existe no Android**. Descobrimos pelo
   erro `NoClassDefFoundError` e fixamos a versão **42.2.8**, a última que não usa essa classe.
3. **"column ... does not exist":** o SQL usava nomes de coluna diferentes do nosso banco
   (`id` em vez de `id_cliente`, `fk_cliente_id_cliente`...). Reescrevemos as consultas
   com base no script real (`database/schema.sql`).
4. **SSL do Aiven:** a conexão exige SSL (`sslmode=require`).
5. **Segurança:** a senha do banco não pode ir para o GitHub. Por isso o `local.properties`.

## 7. Uso de IA (seção 12 do PDF)

> Usamos o assistente Claude (Claude Code) para converter o back-end PHP para Kotlin, sugerir a
> estrutura de telas em Compose e ajudar a investigar erros. Todo código foi testado no
> Android Studio com o nosso banco, e entendemos cada parte.
>
> **Correções que tivemos que fazer na resposta da IA:**
> - A IA assumiu que o banco era **MySQL** e gerou o código com o driver MySQL. Mostramos a
>   tela do Aiven (PostgreSQL) e o código foi refeito.
> - A IA escreveu o SQL com nomes de colunas que **não existiam** no nosso banco. O app
>   mostrou "column a.id_cliente does not exist". Passamos o script real e as consultas foram
>   corrigidas.
> - A versão do driver sugerida **fazia o app fechar** no Android (`ManagementFactory`).
>   Mostramos o erro e a versão foi fixada em 42.2.8.
> - No vídeo, o calendário de nascimento abria no mês atual e o valor do agendamento quebrava
>   em várias linhas. Pedimos a correção: o calendário passou a abrir em 2000 e o valor
>   ficou em linha própria.

(Cada integrante deve conseguir explicar com as próprias palavras pelo menos: `Banco.kt`,
uma função do backend, o `Repository`, um `ViewModel` e uma tela. O critério "domínio técnico
individual" vale 5 pontos.)

---

## Checklist de entrega (Moodle)

- [ ] PDF com as seções 9 a 12 (prints das telas: login, home, cada módulo, erro, lista vazia)
- [ ] Link do GitHub (`heytorjosesouzasilva-dot/barbermanager`)
- [ ] README com instruções de execução e configuração do banco (já está no repositório)
- [ ] Vídeo completo, com os itens da seção 3 que faltam
- [ ] **Trocar a senha do banco no Aiven** depois da entrega (ela apareceu em print)
