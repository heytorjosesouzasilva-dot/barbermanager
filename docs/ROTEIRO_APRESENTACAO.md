# BarberManager: roteiro de narração do vídeo

Este roteiro acompanha o vídeo **BarberManager_video_completo.mp4** (11:05):

- **0:00 a 7:43**: o app funcionando (o vídeo gravado por vocês, sem cortes)
- **7:44 a 11:05**: o código-fonte, com uma legenda em cada trecho

**Como gravar o áudio:** deixe o vídeo rodando e leia cada fala quando o tempo dela chegar.
Cada fala cabe no trecho dela, num ritmo calmo de cerca de 2 palavras por segundo, e só fala
do que está aparecendo na tela naquele momento. Se terminar antes do próximo tempo, fique em
silêncio até ele. Não adiante a fala seguinte.

---

## Parte 1: o app funcionando

**0:00 a 0:19 · Login**
> Este é o BarberManager, o aplicativo Android do nosso projeto interdisciplinar, feito em
> Kotlin com Jetpack Compose. Primeiro, entramos com usuário e senha.

**0:19 a 0:44 · Home**
> Esta é a tela inicial. Os números vêm do nosso banco PostgreSQL no Aiven, o mesmo do projeto:
> faturamento do mês, agendamentos de hoje, clientes, funcionários e serviços ativos.
> Logo abaixo ficam os módulos do sistema.

**0:44 a 1:30 · Novo agendamento**
> Em Agendamentos, vemos a lista com os filtros por status. Vamos criar um agendamento:
> escolho o cliente, o barbeiro, a data e a hora, e marco os serviços Barba e Corte.
> O app soma o valor e a duração: setenta reais e setenta minutos.
> Ao salvar, aparece a mensagem de sucesso e o agendamento entra na lista.

**1:30 a 2:18 · Clientes**
> Agora o módulo de Clientes. Cada cliente tem um avatar com as iniciais, o nível de fidelidade
> e os botões Ligar e WhatsApp. Vamos cadastrar um novo cliente: nome, telefone, e-mail e CPF.
> Os campos com asterisco são obrigatórios.

**2:18 a 4:26 · Data de nascimento** (trecho longo: aproveitamos para explicar a conexão com o banco)
> Enquanto escolho a data de nascimento, explico como o app se conecta aos dados.
>
> O aplicativo usa o mesmo banco PostgreSQL do Aiven que usamos em Banco de Dados e em
> Back-End, então tudo o que aparece aqui são dados reais do sistema.
>
> A lógica do nosso back-end em PHP foi reescrita em Kotlin. Cada rota virou uma função com o
> nome do método HTTP, como clientesGet, clientesPost, clientesPut e clientesDelete.
>
> A conexão usa SSL, e a senha do banco fica no arquivo local.properties, que não vai para o
> GitHub. As consultas usam parâmetros, o que evita SQL injection, e as operações que mexem em
> várias tabelas rodam em transação: ou grava tudo, ou não grava nada.
>
> Todo acesso ao banco acontece fora da thread principal, então a tela não trava, e os erros do
> banco viram mensagens em português.
>
> Escolher a data voltando mês a mês ficou demorado. Por isso, na versão final, o calendário
> de nascimento já abre no ano 2000.

**4:26 a 5:02 · Validação do CPF**
> Agora, a validação. Com o CPF vazio, o app pede para informar. Com um CPF inválido, aparece
> "CPF inválido" e não dá para salvar. Com um CPF válido, o botão mostra o carregamento e o
> cliente é cadastrado no banco.

**5:02 a 5:32 · Serviços**
> Voltando à tela inicial, abrimos Serviços. Cadastro o serviço Barba mais Corte, com preço de
> sessenta e cinco reais e duração de quarenta e cinco minutos.

**5:32 a 5:47 · Funcionários**
> Em Funcionários, edito o barbeiro e altero o percentual de comissão.

**5:47 a 6:00 · Financeiro**
> No Financeiro, o resumo do mês mostra receita, comissões, despesas e lucro.
> Na aba Despesas ficam os gastos.

**6:00 a 6:44 · Status do agendamento**
> De volta aos Agendamentos, filtro por status. Pelo menu de três pontos, mudo o status
> rapidamente. Também posso abrir o agendamento completo, editar e marcar como concluído.

**6:44 a 7:22 · Pagamento**
> Agora registramos o pagamento. No Financeiro, na aba Pagamentos, escolho o agendamento
> pendente, a forma de pagamento PIX, o valor e a hora. O pagamento foi registrado.

**7:22 a 7:43 · Resultado**
> O resumo já mostra a receita de cento e dez reais, a comissão do barbeiro e o lucro.
> Na tela inicial, o faturamento do mês também foi atualizado.

## Parte 2: o código

**7:44 a 7:47 · Cartão "Parte 2"**
> Agora, o código.

**7:47 a 8:00 · 1. README**
> O README explica como rodar o projeto: é só preencher o local.properties com os dados do
> banco e executar no Android Studio.

**8:00 a 8:12 · 2. Credenciais**
> Os dados do banco ficam no local.properties, que não vai para o GitHub. O Gradle transforma
> esses valores em BuildConfig na compilação.

**8:12 a 8:26 · 3. Driver**
> Usamos o driver do PostgreSQL na versão 42.2.8. As versões mais novas usam uma classe do
> Java que não existe no Android e faziam o app fechar.

**8:26 a 8:38 · 4. Banco.kt**
> O Banco.kt abre a conexão com o PostgreSQL do Aiven, com SSL obrigatório, e reaproveita a
> conexão enquanto ela estiver válida.

**8:38 a 8:56 · 5. Lib.kt**
> O Lib.kt faz o papel do lib.php: linhas e linha para consultas, escrever para inserir,
> alterar e excluir, e transacao para gravar tudo ou nada. Todas as consultas usam parâmetros.

**8:56 a 9:10 · 6. Conflito de horário**
> Esta é a principal regra de negócio. Antes de salvar, a função conflito verifica se o
> barbeiro já tem um atendimento que se sobrepõe ao novo horário.

**9:10 a 9:24 · 7. Rotas do agendamento**
> Cada rota do PHP virou uma função com o nome do método HTTP: agendamentosPost, Put e Delete.
> O agendamento e os seus serviços são gravados na mesma transação.

**9:24 a 9:39 · 8. Repository**
> O Repository executa tudo fora da thread principal e traduz os erros do PostgreSQL em
> mensagens em português, como CPF repetido, registro em uso ou falta de internet.

**9:39 a 9:53 · 9. ViewModel**
> Cada tela tem um ViewModel que guarda os estados de carregando, erro e dados em StateFlow,
> e envia as mensagens de sucesso que aparecem na parte de baixo da tela.

**9:53 a 10:05 · 10. Estados da lista**
> Estes componentes mostram os estados de uma lista: carregando, erro com o botão "tentar
> novamente", lista vazia e lista com itens.

**10:05 a 10:17 · 11. Navegação**
> A navegação usa Navigation Compose: começa no login, vai para a tela inicial e dela para os
> módulos. Ao sair, o histórico de telas é limpo.

**10:17 a 10:27 · 12. Login**
> O login compara o usuário e a senha com os valores do local.properties.

**10:27 a 10:38 · 13. Home**
> A tela inicial é uma LazyColumn com a saudação, o faturamento, os contadores e os módulos.

**10:38 a 10:53 · 14. Validações e recurso do celular**
> Aqui estão as validações de CPF e e-mail e o recurso do celular: os botões Ligar e WhatsApp
> abrem o discador e o WhatsApp com o número do cliente.

**10:53 a 11:05 · 15. Script do banco**
> Por fim, o script do banco, com as tabelas pessoa, cliente, barbeiro, serviço, agendamento,
> pagamento e despesa. Obrigado!

---

## Fora do vídeo: material para a apresentação e para o PDF

Nada daqui é narração. Use na fala ao vivo e no documento.

### ⚠ A regra pede uma API HTTP
As regras pedem para *"consumir efetivamente a API do Back-End ... utilizando métodos HTTP
adequados"* (critério de 7 pontos; a seção 11 do PDF pede endpoints e métodos). O app fala
**direto com o banco**, sem passar por uma API. Se o professor perguntar:

> "A primeira versão consumia a nossa API PHP com Retrofit. Para o app funcionar sem depender
> de um servidor PHP publicado, levamos a mesma lógica das rotas para dentro do app, com os
> mesmos nomes (GET/POST/PUT/DELETE), ligado direto ao banco do projeto."

O mais seguro é **confirmar com o professor** antes da entrega.

### O que o vídeo ainda não mostra
Se quiserem gravar um trecho extra (ele entra **depois** de 11:05, com a fala própria dele):

| Mostrar | Fala |
|---|---|
| Tocar em **Ligar** e **WhatsApp** num cliente | "Este é o recurso do celular: o app abre o discador e o WhatsApp com o número do cliente." |
| Agendar o mesmo barbeiro no mesmo horário | "Se o horário bate com outro atendimento do barbeiro, o app não deixa salvar." |
| Desligar a internet e abrir um módulo | "Sem internet, o app mostra o erro e o botão para tentar de novo." |
| Excluir cliente com agendamentos | "O app pede confirmação e não deixa excluir um cliente que tem agendamentos." |
| Buscar cliente / tocar em Sair | "A busca funciona por nome, telefone, e-mail ou CPF. E aqui saímos do app." |

O botão Ligar/WhatsApp vale **2 pontos** (recurso do dispositivo). É o mais importante de gravar.

### Dificuldades (fala ao vivo)
1. Achávamos que o Aiven era MySQL, mas era PostgreSQL: trocamos o driver e ajustamos o SQL.
2. O app fechava sozinho: o driver novo usa `ManagementFactory`, que não existe no Android.
   Fixamos a versão 42.2.8.
3. Erro "column ... does not exist": o SQL usava nomes de coluna diferentes do nosso banco.
   Reescrevemos com base no `database/schema.sql`.
4. A conexão com o Aiven exige SSL, e a senha não pode ir para o GitHub, por isso usamos o
   `local.properties`.

### Organização do código (PDF)
- `data/backend`: SQL e regras de negócio (equivale ao PHP)
- `data/repository`: ponte entre telas e banco, com tratamento de erros
- `data/model`: classes de dados
- `ui/<módulo>`: uma tela e um ViewModel por módulo (MVVM com StateFlow)
- `ui/common`: componentes reutilizados
- Versionamento: GitHub com commits e pull requests (#1 a #7)

### Uso de IA (seção 12 do PDF)
> Usamos o assistente Claude (Claude Code) para converter o back-end PHP para Kotlin, sugerir as
> telas em Compose e investigar erros. Todo código foi testado no Android Studio com o nosso
> banco.
>
> **Correções que tivemos que fazer:**
> - A IA assumiu que o banco era MySQL. Mostramos a tela do Aiven (PostgreSQL) e o código foi
>   refeito.
> - A IA usou nomes de coluna que não existiam ("column a.id_cliente does not exist").
>   Passamos o script real e as consultas foram corrigidas.
> - A versão do driver sugerida fazia o app fechar no Android. Mostramos o erro e a versão foi
>   fixada em 42.2.8.
> - No vídeo, o valor do agendamento quebrava em várias linhas e o calendário de nascimento
>   abria no mês atual. Pedimos a correção dos dois.

Cada integrante deve saber explicar com as próprias palavras: `Banco.kt`, uma função do backend,
o `Repository`, um `ViewModel` e uma tela (critério "domínio técnico individual", 5 pontos).

### Checklist de entrega (Moodle)
- [ ] PDF com as seções 9 a 12 e prints das telas
- [ ] Link do GitHub
- [ ] README com instruções de execução (já está no repositório)
- [ ] Vídeo com a narração
- [ ] Trocar a senha do banco no Aiven depois da entrega
