# BarberManager: roteiro de narração do vídeo

Vídeo: **BarberManager_video_completo.mp4** (11:05)
- **0:00 a 7:43**: o app funcionando
- **7:44 a 11:05**: o código-fonte

**Como gravar:** leia cada fala quando o tempo dela chegar. As falas são curtas de propósito.
Depois de terminar uma fala, fique em silêncio até o próximo tempo.

---

## Parte 1: o app funcionando

| Tempo | Tela | Fala |
|---|---|---|
| 0:00 | Login | "Este é o BarberManager, app Android feito em Kotlin com Jetpack Compose. Primeiro, o login." |
| 0:19 | Home | "A tela inicial mostra o faturamento do mês e o total de clientes, funcionários e serviços. Os dados vêm do nosso banco PostgreSQL no Aiven." |
| 0:44 | Agendamentos | "Em Agendamentos, vou criar um novo: cliente, barbeiro, data, hora e serviços." |
| 1:12 | Total do agendamento | "O app soma o valor e o tempo: setenta reais e setenta minutos. Salvo, e ele aparece na lista." |
| 1:30 | Clientes | "Em Clientes, cada cartão tem os botões Ligar e WhatsApp. Vou cadastrar um cliente novo." |
| 2:18 | Data de nascimento | "Enquanto escolho a data, explico a conexão." |
| 2:30 | (calendário) | "O app usa o mesmo banco do projeto interdisciplinar. Então os dados são reais." |
| 2:50 | (calendário) | "O back-end em PHP foi reescrito em Kotlin. Cada rota virou uma função: Get, Post, Put e Delete." |
| 3:15 | (calendário) | "A conexão usa SSL. A senha do banco fica fora do GitHub, no arquivo local.properties." |
| 3:40 | (calendário) | "O acesso ao banco roda em segundo plano, então a tela não trava. Os erros aparecem em português." |
| 4:05 | (calendário) | "Na versão final, este calendário já abre no ano 2000, para ser mais rápido." |
| 4:26 | CPF | "O app valida o CPF. CPF vazio ou inválido não é aceito. Com um CPF válido, o cliente é salvo." |
| 5:02 | Serviços | "Em Serviços, cadastro Barba mais Corte: sessenta e cinco reais, quarenta e cinco minutos." |
| 5:32 | Funcionários | "Em Funcionários, altero a comissão do barbeiro." |
| 5:47 | Financeiro | "No Financeiro: receita, comissões, despesas e lucro do mês." |
| 6:00 | Status | "Nos agendamentos, mudo o status pelo menu de três pontos ou pela edição." |
| 6:44 | Pagamento | "Registro o pagamento: escolho o agendamento, PIX, valor e hora." |
| 7:22 | Resultado | "A receita subiu para cento e dez reais. A tela inicial também foi atualizada." |

## Parte 2: o código

| Tempo | Legenda na tela | Fala |
|---|---|---|
| 7:44 | Parte 2 | "Agora, o código." |
| 7:47 | 1. README | "O README explica como configurar e rodar o projeto." |
| 8:00 | 2. Credenciais | "Os dados do banco ficam no local.properties, fora do GitHub." |
| 8:12 | 3. Driver | "Usamos o driver PostgreSQL 42.2.8. As versões mais novas fazem o app fechar no Android." |
| 8:26 | 4. Banco.kt | "O Banco.kt conecta ao Aiven com SSL." |
| 8:38 | 5. Lib.kt | "O Lib.kt tem as funções base, como no PHP: consultar, gravar e transação." |
| 8:56 | 6. Conflito | "Regra principal: o barbeiro não pode ter dois atendimentos no mesmo horário." |
| 9:10 | 7. Rotas | "Cada rota virou uma função: Post, Put e Delete. Tudo gravado em transação." |
| 9:24 | 8. Repository | "O Repository roda em segundo plano e traduz os erros do banco." |
| 9:39 | 9. ViewModel | "O ViewModel guarda os estados da tela: carregando, erro e dados." |
| 9:53 | 10. Estados | "A lista mostra carregando, erro com tentar novamente, ou lista vazia." |
| 10:05 | 11. Navegação | "A navegação vai do login para a tela inicial e dela para os módulos." |
| 10:17 | 12. Login | "O login confere usuário e senha do local.properties." |
| 10:27 | 13. Home | "A tela inicial usa LazyColumn." |
| 10:38 | 14. Recurso do celular | "Aqui ficam as validações e os botões Ligar e WhatsApp, que abrem os apps do celular." |
| 10:53 | 15. Banco de dados | "Por fim, o script das tabelas do banco. Obrigado!" |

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
