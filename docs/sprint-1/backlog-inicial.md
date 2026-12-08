# Backlog Inicial do Produto — DoseCerta

> Fonte: [Notion — Backlog Inicial do Produto](https://app.notion.com/p/42c3e3d0687081d58622efb97736be46)

Backlog inicial do DoseCerta, escrito a partir do [Documento de Visão do Produto](../visao-do-produto.md). Reúne as User Stories funcionais (`US-F01` a `US-F12`) com seus critérios de aceitação e mostra a rastreabilidade de qual delas cada User Story Ética ([backlog-etico.md](backlog-etico.md)) se originou. Depois da entrevista com a persona, foram acrescentadas as `US 21`, `US 22` e `US 23` (backlog v2.0).

---

## 1. Visão Geral do Backlog

| ID | User Story | Domínio | Prioridade |
|---|---|---|---|
| **US-F01** | Criar conta e acessar o aplicativo | Cadastro e acesso | Alta |
| **US-F02** | Cadastrar medicamentos e horários | Medicamentos | Alta |
| **US-F03** | Receber lembretes nos horários | Lembretes | Alta |
| **US-F04** | Registrar dose tomada, adiada ou não tomada | Doses | Alta |
| **US-F05** | Consultar o histórico de doses | Histórico | Média |
| **US-F06** | Guardar receita médica | Receitas | Média |
| **US-F07** | Compartilhar a agenda com cuidador ou familiar | Cuidadores | Média |
| **US-F08** | Excluir conta e dados | Privacidade | Média |
| **US-F09** | Usar o aplicativo sem internet | Offline | Média |
| **US-F10** | Usar uma interface acessível e com linguagem simples | Acessibilidade | Alta |
| **US-F11** | Ver avisos sobre os limites do aplicativo | Transparência | Alta |
| **US-F12** | Configurar lembrete para revisar ou renovar a receita | Receitas | Baixa |

---

## 2. User Stories e Critérios de Aceitação

### US-F01 · Criar conta e acessar o aplicativo
**História:** *Como usuário, quero criar uma conta informando poucos dados e acessar o aplicativo depois, para ter meu histórico de medicação salvo e protegido.*

**Critérios de aceitação:**
- O cadastro solicita apenas os dados necessários para criar a conta.
- Antes de concluir, o sistema exibe um aviso claro sobre o uso dos dados e pede o consentimento do usuário.
- Com a conta criada, o usuário consegue entrar no aplicativo e é levado à tela inicial.
- Dados inválidos ou incompletos geram mensagens de erro claras, sem apagar o que já foi preenchido.

### US-F02 · Cadastrar medicamentos e horários
**História:** *Como usuário, quero cadastrar meus medicamentos com dose, frequência e horários, para organizar minha rotina de medicação.*

**Critérios de aceitação:**
- É possível informar nome do medicamento, dosagem, frequência e horário(s).
- Nome e horário são obrigatórios, e a falta de qualquer um deles é sinalizada.
- O usuário pode editar e excluir um medicamento cadastrado.
- O medicamento cadastrado aparece na agenda do dia nos horários informados.
- O sistema não sugere nem altera doses automaticamente.

### US-F03 · Receber lembretes nos horários
**História:** *Como usuário, quero receber lembretes nos horários dos meus medicamentos, para não esquecer nenhuma dose.*

**Critérios de aceitação:**
- O lembrete é disparado no horário configurado, com alerta sonoro e visual.
- Na tela de bloqueio, o lembrete não exibe o nome do medicamento por padrão.
- O lembrete oferece as ações "Confirmar dose" e "Adiar".
- O aplicativo informa que os lembretes podem falhar com bateria descarregada ou notificações desativadas.

### US-F04 · Registrar dose tomada, adiada ou não tomada
**História:** *Como usuário, quero registrar se tomei, adiei ou não tomei uma dose, para manter o controle do meu tratamento.*

**Critérios de aceitação:**
- Cada dose permite os status "Tomada", "Adiada" e "Não tomada".
- O registro é salvo no histórico com data e horário.
- Marcar uma dose como adiada ou não tomada não altera a prescrição nem recalcula doses.
- O sistema exibe uma confirmação visual depois do registro.

### US-F05 · Consultar o histórico de doses
**História:** *Como usuário, quero consultar o histórico das minhas doses, para acompanhar minha adesão ao tratamento e levar as informações ao médico.*

**Critérios de aceitação:**
- O histórico lista as doses por data, com status e horário.
- Os status são diferenciados por ícone ou texto, e não apenas por cor.
- Um registro do histórico só é apagado após dupla confirmação.
- O usuário consegue navegar pelos dias anteriores.

### US-F06 · Guardar receita médica
**História:** *Como usuário, quero guardar a foto ou o arquivo da minha receita no aplicativo, para consultá-la quando tiver dúvidas.*

**Critérios de aceitação:**
- É possível anexar a foto ou o arquivo da receita e visualizá-lo depois.
- O arquivo é armazenado de forma protegida contra acesso não autorizado.
- O sistema apenas guarda o arquivo, sem interpretar nem diagnosticar o conteúdo.
- O usuário pode remover a receita guardada.

### US-F07 · Compartilhar a agenda com cuidador ou familiar
**História:** *Como usuário, quero compartilhar minha agenda com um cuidador ou familiar, para receber apoio no meu tratamento.*

**Critérios de aceitação:**
- O compartilhamento vem desativado por padrão e só é ativado por uma ação explícita do usuário.
- O usuário pode revogar o acesso a qualquer momento, com efeito imediato.
- O cuidador acessa com credenciais protegidas por senha forte.
- O acesso do cuidador se limita ao que o usuário compartilhou.

### US-F08 · Excluir conta e dados
**História:** *Como usuário, quero excluir minha conta e todos os meus dados, para manter o controle sobre minhas informações.*

**Critérios de aceitação:**
- A opção de exclusão está disponível nas configurações.
- O sistema pede confirmação antes de excluir.
- Após a confirmação, a conta e os dados associados são removidos permanentemente.
- O usuário recebe a confirmação de que a exclusão foi concluída.

### US-F09 · Usar o aplicativo sem internet
**História:** *Como usuário, quero registrar minhas doses mesmo sem internet, para não perder meu histórico.*

**Critérios de aceitação:**
- As doses registradas sem conexão ficam salvas no dispositivo.
- Quando a conexão volta, os registros são sincronizados automaticamente.
- O usuário é informado quando há registros ainda pendentes de sincronização.
- Nenhum registro é perdido ou duplicado após a sincronização.

### US-F10 · Usar uma interface acessível e com linguagem simples
**História:** *Como usuário idoso ou com deficiência visual, quero uma interface legível e acessível, para usar o aplicativo com autonomia.*

**Critérios de aceitação:**
- A interface tem contraste e tamanho de fonte adequados à leitura.
- Nenhuma informação importante depende apenas de cor.
- O aplicativo é compatível com leitores de tela padrão.
- Os textos não usam jargões técnicos nem termos complexos.

### US-F11 · Ver avisos sobre os limites do aplicativo
**História:** *Como usuário, quero ver um aviso claro de que o aplicativo é um apoio à rotina e não substitui orientação médica, para não depender dele em decisões críticas de saúde.*

**Critérios de aceitação:**
- O aviso é exibido no primeiro acesso e continua disponível para consulta nas configurações.
- O texto usa linguagem simples.
- O aviso deixa claro que o aplicativo não diagnostica nem altera prescrições.

### US-F12 · Configurar lembrete para revisar ou renovar a receita
**História:** *Como usuário, quero configurar um lembrete para revisar ou renovar minha receita, para não ficar sem o medicamento.*

**Critérios de aceitação:**
- O próprio usuário define a data do lembrete.
- Na data definida, o aplicativo envia a notificação.
- O usuário pode editar ou remover o lembrete a qualquer momento.
- O aplicativo não verifica a validade da receita nem agenda consultas.

---

## 3. Rastreabilidade: User Stories Éticas e US de Origem

Cada User Story Ética refina uma ou mais histórias deste backlog.

| US Ética | Tema | US de origem |
|---|---|---|
| 01 | Minimização de dados | US-F01, US-F02 |
| 02 | Exclusão permanente da conta e dos dados | US-F08 |
| 03 | Armazenamento seguro das receitas | US-F06 |
| 04 | Aviso claro sobre o uso dos dados | US-F01 |
| 05 | Dados fictícios em testes e demonstrações | Transversal (processo de desenvolvimento) |
| 06 | Aviso de que o app não substitui orientação médica | US-F11 |
| 07 | Limites técnicos dos lembretes | US-F03 |
| 08 | Registro de doses sem internet | US-F09 |
| 09 | Dose adiada ou não tomada sem alterar a prescrição | US-F04 |
| 10 | Lembrete sem o nome do medicamento na tela de bloqueio | US-F03 |
| 11 | Contraste e fontes legíveis | US-F10 |
| 12 | Status diferenciados além da cor | US-F05 |
| 13 | Compatibilidade com leitores de tela | US-F10 |
| 14 | Histórico protegido por dupla confirmação | US-F05 |
| 15 | Linguagem sem jargões | US-F10 |
| 16 | Compartilhamento com cuidador desativado por padrão | US-F07 |
| 17 | Remoção imediata do acesso do cuidador | US-F07 |
| 18 | Receitas armazenadas sem IA diagnóstica | US-F06 |
| 19 | Segurança de acesso do cuidador | US-F07 |
| 20 | Código organizado, documentado e seguro | Transversal (qualidade de software) |

---

## 4. Evolução Após a Entrevista

As histórias do backlog v2.0 detalham ou complementam estas:

| US do backlog v2.0 | Relacionada a |
|---|---|
| US 21 · Lembretes e Alertas Sonoros | US-F03, US-F04 |
| US 22 · Acesso Simplificado / Login Descomplicado | US-F01 |
| US 23 · Painel de Receita Ativa em Destaque | US-F06 |

---

## 5. Origem na Visão do Produto

Cada história deste backlog vem do [Documento de Visão do Produto](../visao-do-produto.md) (priorização MoSCoW e requisitos não funcionais).

| US | Origem na Visão do Produto |
|---|---|
| US-F01 | Must: acesso básico ao perfil |
| US-F02 | Must: cadastro e edição de medicamentos e horários |
| US-F03 | Must: lembretes para os horários cadastrados |
| US-F04 | Must: marcar dose como tomada, adiada ou não tomada |
| US-F05 | Must: histórico simples e agenda diária |
| US-F06 | Must: armazenamento e consulta de receitas |
| US-F07 | Should: compartilhamento com familiar ou cuidador |
| US-F08 | Must: editar ou excluir dados cadastrados |
| US-F09 | RNF: confiabilidade |
| US-F10 | RNF: usabilidade e acessibilidade |
| US-F11 | Restrições e premissas: o app não substitui orientação médica |
| US-F12 | Could: lembrete para revisar ou renovar a receita |
