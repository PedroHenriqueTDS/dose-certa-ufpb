# Sprint 1 — DoseCerta

> Fonte: [Notion — Sprint 1](https://app.notion.com/p/Sprint-1-DoseCerta-3bf3e3d068708025810ec3d8d0c4993e)

- **Status:** Concluída
- **Entrega central:** 20 User Stories Éticas
- **Objetivo da sprint:** Definir a Visão do Produto, estruturar o escopo e alinhar o trabalho da equipe aos princípios da IEEE/ACM.
- **Resultado:** Backlog ético organizado, atas registradas e ambiente do Notion preparado para a continuidade do projeto.

---

## DoseCerta — Cuidado, Segurança e Acessibilidade

O DoseCerta é um aplicativo de apoio à rotina de medicação, desenvolvido para ajudar usuários a organizar horários, registrar doses e acompanhar seu histórico com mais segurança, autonomia e acessibilidade. O projeto prioriza a proteção de dados pessoais e de saúde, a inclusão de pessoas com diferentes necessidades e a transparência sobre os limites da tecnologia. Como ferramenta de apoio, o sistema não substitui orientações médicas, não realiza diagnósticos e não altera prescrições automaticamente.

---

## 1. Backlog Ético (v1.0)

> As User Stories Éticas abaixo refinam as User Stories do backlog inicial, com critérios de aceitação e a rastreabilidade de cada uma em [backlog-inicial.md](backlog-inicial.md).  
> 20 histórias · 5 por membro · foco em privacidade, segurança, acessibilidade e limites médicos.  
> Consulte também a visão tabular completa em [backlog-etico.md](backlog-etico.md).

### Membro 1 — Jefferson Souza de Paulo (Cadastro, dados e privacidade — LGPD)

1. **[US Ética 01 · Privacidade]** Como usuário, eu quero que o sistema colete apenas os dados estritamente necessários (nome do remédio, horário), para que minha privacidade seja respeitada e o sistema esteja em conformidade com o princípio de minimização de dados da LGPD (IEEE: Interesse Público).
2. **[US Ética 02 · Autonomia]** Como usuário, eu quero ter a opção de excluir permanentemente minha conta e todos os meus dados cadastrados a qualquer momento, para que eu mantenha o controle e a autonomia sobre minhas informações médicas (IEEE: Interesse Público / Autonomia).
3. **[US Ética 03 · Segurança]** Como usuário, eu quero que as fotos e arquivos das minhas receitas médicas sejam armazenadas de forma segura e protegida contra acessos não autorizados, para garantir a confidencialidade do meu tratamento (IEEE: Produto).
4. **[US Ética 04 · Transparência]** Como usuário, eu quero ler um aviso claro e em linguagem simples sobre como meus dados são usados antes de criar minha conta, para que eu possa dar um consentimento informado (IEEE: Interesse Público).
5. **[US Ética 05 · Integridade]** Como desenvolvedor, eu quero garantir que testes e demonstrações acadêmicas utilizem exclusivamente dados fictícios, para que nenhuma informação real de pacientes vaze ou seja exposta indevidamente (IEEE: Profissão).

### Membro 2 — Alex Ian Da Silva (Lembretes, limites médicos e confiabilidade)

1. **[US Ética 06 · Prevenção de Danos]** Como usuário, eu quero visualizar um aviso claro de que o aplicativo é um auxiliador de rotina e não substitui orientações médicas, para que eu não dependa exclusivamente do app para decisões críticas de saúde (IEEE: Interesse Público).
2. **[US Ética 07 · Transparência Técnica]** Como usuário, eu quero ser informado de que o recebimento de lembretes pode falhar caso meu celular esteja sem bateria ou com notificações desativadas, para que eu entenda os limites tecnológicos do software (IEEE: Produto / Transparência).
3. **[US Ética 08 · Confiabilidade]** Como usuário, eu quero que o sistema consiga salvar os registros de doses que eu tomar mesmo se a internet cair (modo offline), para que não haja perda de histórico e confusão no meu tratamento (IEEE: Produto).
4. **[US Ética 09 · Limites do Software]** Como usuário, eu quero poder marcar uma dose como “adiada” ou “não tomada” sem que o sistema tente alterar automaticamente a prescrição ou calcular novas doses, garantindo que o app não atue como um médico (IEEE: Julgamento).
5. **[US Ética 10 · Confidencialidade]** Como usuário, eu quero que os lembretes exibidos na tela de bloqueio do meu celular não mostrem o nome do medicamento por padrão, para que minha condição médica não seja exposta a terceiros em público (IEEE: Interesse Público).

### Membro 3 — Kauã Carlos Adriano Felix da Silva (Histórico, acessibilidade e inclusão)

1. **[US Ética 11 · Acessibilidade visual]** Como usuário, eu quero usar uma interface com contraste adequado e fontes legíveis, para que pessoas idosas ou com baixa visão possam navegar sem causar fadiga ou erro no uso (IEEE: Interesse Público / Não Discriminação).
2. **[US Ética 12 · Inclusão]** Como usuário, eu quero que os status de “dose tomada” e “pendente” sejam diferenciados não apenas por cor, mas também por ícones ou texto, para que pessoas daltônicas consigam interpretar o histórico perfeitamente (IEEE: Interesse Público).
3. **[US Ética 13 · Acessibilidade tecnológica]** Como usuário cego ou com deficiência visual severa, eu quero que a plataforma seja totalmente compatível com leitores de tela padrão, para que eu possa gerenciar minha medicação com independência (IEEE: Interesse Público).
4. **[US Ética 14 · Imutabilidade Ética]** Como usuário, eu quero que o meu histórico de doses não possa ser acidentalmente apagado sem uma dupla confirmação, para garantir que o relato que levarei ao médico seja íntegro e real (IEEE: Produto).
5. **[US Ética 15 · Usabilidade Simples]** Como usuário sem familiaridade com tecnologia, eu quero que a linguagem do aplicativo seja livre de jargões técnicos ou termos complexos de TI, para que eu não me sinta excluído do uso (IEEE: Interesse Público).

### Membro 4 — Pedro Henrique Trajano da Silva (Receitas, compartilhamento e consentimento)

1. **[US Ética 16 · Consentimento Explícito]** Como usuário, eu quero que a funcionalidade de compartilhar minha agenda com um cuidador ou familiar seja desativada por padrão (opt-in), para que ninguém monitore minha saúde sem minha autorização expressa (IEEE: Interesse Público).
2. **[US Ética 17 · Governança de Dados]** Como usuário, eu quero ter o poder de remover imediatamente o acesso de um familiar ou cuidador aos meus lembretes, devolvendo-me o total controle sobre quem acessa minha intimidade (IEEE: Autonomia).
3. **[US Ética 18 · Ausência de Viés Algorítmico]** Como usuário, eu quero que o recurso de armazenamento de receitas apenas guarde o arquivo de forma “burra” (sem I.A. tentando ler ou diagnosticar), para evitar que falhas algorítmicas sugiram dosagens incorretas (IEEE: Produto).
4. **[US Ética 19 · Segurança do Cuidador]** Como usuário secundário (cuidador), eu quero que meus dados de acesso ao perfil do paciente sigam padrões robustos de senha, para não me tornar o ponto fraco que permita vazamentos de informações sensíveis do meu familiar (IEEE: Produto).
5. **[US Ética 20 · Qualidade e Profissionalismo]** Como desenvolvedor, eu quero que o código-fonte seja bem organizado, documentado e livre de dependências maliciosas, para assegurar que a plataforma em que o usuário depositará sua rotina de saúde siga os mais altos padrões profissionais (IEEE: Produto).

---

## 2. Ata de Sprint Review

- **Projeto:** DoseCerta
- **Objetivo:** Definir a Visão do Produto, estruturar o escopo (MVP acadêmico) e realizar o planejamento de equipe focado em qualidade e ética no desenvolvimento de software.

### Entregáveis concluídos
- Elaboração do Documento de Visão do Produto ([visao-do-produto.md](../visao-do-produto.md)).
- Definição do escopo, necessidades, funcionalidades e restrições.
- Elaboração de 20 User Stories Éticas (5 por membro) alinhadas aos princípios da IEEE/ACM e voltadas a privacidade, segurança e acessibilidade.
- Ambiente no Notion preparado para armazenar os artefatos.

### O que não foi concluído
- N/A — o foco da sprint era planejamento e documentação, e todas as metas foram atingidas.

### Feedback e ajustes no backlog
- Ficou bem estabelecido que o sistema **não** emitirá diagnósticos ou prescrições automáticas. Qualquer desenvolvimento futuro deve respeitar esse limite de segurança para o usuário final.

---

## 3. Ata de Sprint Retrospective

- **Projeto:** DoseCerta

### O que funcionou bem
- O uso de ferramentas generativas (IAs) para apoiar a criação do Documento de Visão acelerou a estruturação do projeto.
- A divisão equitativa de tarefas (5 User Stories Éticas para cada membro) garantiu que todos participassem do planejamento.
- O foco na Ética trouxe insights importantes (acessibilidade, LGPD, limites médicos) logo na fase de concepção.

### O que poderia ser melhorado
- **Falta de tempo:** a equipe não teve tempo hábil para fazer um “Sprint Planning” tradicional completo com todos reunidos de forma demorada. Foi necessário adaptar o planejamento.
- Adequar a familiaridade da equipe com o Notion como ferramenta centralizadora de artefatos.

### Plano de ação para a próxima sprint
1. Agendar o planejamento (Sprint Planning) da próxima iteração com mais antecedência para alinhar os horários de todos.
2. Garantir que cada membro faça o upload/link de seus respectivos arquivos no Notion logo após a conclusão da atividade, evitando acúmulo de artefatos soltos.
3. Iniciar o detalhamento técnico ou prototipagem com base nessas User Stories estabelecidas.

---

## 4. Roteiro de Entrevista do Usuário

### Entrevista Reorganizada: Maria das Dores (61–65 anos)

Este roteiro reestrutura a conversa gravada com a entrevistada em **blocos temáticos**, preservando as perguntas feitas pelo apresentador e as respostas fornecidas por Maria das Dores.

#### Bloco 1: Apresentação e Consentimento
- **Apresentador:** Bom dia! Gostaria de saber se a senhora permite a gravação da sua voz para a pesquisa e se pode confirmar o seu nome.
- **Maria das Dores:** Sim, permito. Meu nome é **Maria das Dores**.

#### Bloco 2: Rotina e Organização dos Medicamentos
- **Apresentador:** Como a senhora organiza os horários dos seus medicamentos? A senhora organiza para si mesma ou também ajuda outra pessoa?
- **Maria das Dores:** Eu me organizo nos meus horários e também ajudo ao mesmo tempo.
- **Apresentador:** E em relação à organização das receitas e horários, a senhora costuma fazer anotações em papel ou escrever?
- **Maria das Dores:** Faço **de cabeça mesmo**. Já sei os horários certos de usar as medicações.
- **Apresentador:** A senhora toma muitos medicamentos durante o dia? Qual é a sua idade?
- **Maria das Dores:** Tomo uma quantidade **bem significativa** de remédios. Tenho **61 anos**.

#### Bloco 3: Impacto na Saúde e Equilíbrio das Taxas
- **Apresentador:** Como a senhora percebe que a sua rotina de medicação está funcionando bem? Se deixar de tomar algum remédio, o que acontece?
- **Maria das Dores:** Se não tomar, **as taxas aumentam**. Para manter as taxas de saúde equilibradas, é preciso manter a medicação tomada nos horários.
- **Apresentador:** A senhora já chegou a passar mal por não tomar o medicamento?
- **Maria das Dores:** Passar mal não passei, mas percebi que teve **alteração nas taxas**. Quando tomei a medicação, a sensação passou.

#### Bloco 4: Familiaridade com Tecnologia
- **Apresentador:** Como a senhora se sente usando o celular no seu dia a dia?
- **Maria das Dores:** Acho muito bom, é uma **ajuda muito grande**. Quando quero saber algo, vou na internet, pesquiso e tiro dúvidas, e tenho uma resposta positiva. É algo que usamos diariamente.

#### Bloco 5: Gestão de Receitas e Uso de Aplicativos de Saúde
- **Apresentador:** A senhora sente alguma dificuldade para localizar receitas ou consultar o médico quando precisa?
- **Maria das Dores:** Não tenho dificuldade porque sou organizada. Quando a **receita é nova, deixo sempre à vista** em um local onde possa ficar vendo. Se surge alguma dúvida de horário ou quantidade, consulto a receita.
- **Apresentador:** E no celular, a senhora utiliza algum aplicativo que ajuda a visualizar suas receitas ou histórico médico?
- **Maria das Dores:** Uso sim. É um aplicativo onde tudo o que é feito no médico fica registrado. Quando abro o aplicativo, consigo consultar meu histórico e tirar dúvidas.
- **Apresentador:** A senhora também realiza consultas médicas por esse aplicativo?
- **Maria das Dores:** Sim, faço **consultas totalmente on-line**. O aplicativo é bem explicativo.

#### Bloco 6: Oportunidades de Melhoria e Barreiras no Uso
- **Apresentador:** O que a senhora acha que poderia ser adicionado a um aplicativo para ajudar ainda mais na rotina?
- **Maria das Dores:** Um **lembrete com alarme** na hora de tomar o remédio seria uma ótima adição. Evitaria ter que ficar guardando tudo na mente.
- **Apresentador:** E existe algo nesses aplicativos que dificulta ou desmotiva o uso?
- **Maria das Dores:** O **acesso**. Às vezes há **muita burocracia para entrar no aplicativo**, o que dificulta e desmotiva um pouco. O acesso deveria ser mais fácil e direto.

---

## 5. Atualização do Backlog do Produto (v1.0 → v2.0)

### 5.1 Resumo do Versionamento
- **Backlog v1.0 (Sprint 1 - Inicial):** Composto pelas 20 User Stories Éticas focadas em diretrizes da IEEE/ACM, cobrindo privacidade (LGPD), segurança, acessibilidade e limites médicos do software.
- **Backlog v2.0 (Pós-Entrevista - Ajustado):** Incorpora as necessidades reais manifestadas pela persona Maria das Dores, adicionando requisitos de alarmes, acesso simplificado e destaque de receitas.

### 5.2 Mapeamento de Mudanças no Backlog

#### A. User Stories Incluídas (Novas)
- **[US 21 · Lembretes e Alertas Sonoros]**
  - **História:** *Como usuária que organiza medicamentos de cabeça, quero receber alarmes sonoros/visuais nos horários exatos das doses, para que eu não precise sobrecarregar minha memória diária.*
  - **Origem na Entrevista:** Maria das Dores confirmou que guarda os horários de cabeça e destacou que um alarme seria uma ótima adição para aliviar a mente.
- **[US 22 · Acesso Simplificado / Login Descomplicado]**
  - **História:** *Como usuária idosa, quero entrar no aplicativo através de um fluxo de autenticação rápido e com poucas etapas (ex.: biometria ou PIN simples), para evitar burocracias que desmotivam o uso.*
  - **Origem na Entrevista:** A entrevistada relatou que o excesso de burocracia e etapas para acessar aplicativos dificulta e desmotiva o uso constante.
- **[US 23 · Painel de Receita Ativa / Em Destaque]**
  - **História:** *Como usuária organizada, quero fixar minha receita médica mais recente na tela principal do aplicativo, para que eu possa consultar dosagens e horários rapidamente sem precisar navegar por vários menus.*
  - **Origem na Entrevista:** Maria das Dores mencionou o hábito físico de deixar receitas novas sempre à vista da casa para tirar dúvidas rápidas.

#### B. User Stories Modificadas (Refinadas)
- **[US Ética 01 · Minimização de Dados e Usabilidade]** *(Modificada)*: Mantém a minimização de dados da LGPD, mas ajusta o fluxo inicial de cadastro para exigir o menor número de telas e cliques possível, reduzindo a barreira de entrada apontada pela usuária.
- **[US Ética 10 · Notificações e Privacidade]** *(Modificada)*: O alarme sonoro/visual (US 21) deve tocar mesmo com a tela bloqueada, mantendo a regra ética de ocultar o nome específico do remédio na notificação padrão para preservar a privacidade do paciente.
- **[US Ética 15 · Usabilidade e Interface Simplificada]** *(Modificada)*: Incorpora elementos visuais claros e diretos para navegação de adultos mais velhos (61 anos ou mais), garantindo compatibilidade com o nível intermediário de familiaridade tecnológica da usuária.

#### C. User Stories Mantidas / Limites Confirmados
- **[US Ética 18 · Armazenamento Estático de Receitas]** *(Confirmada e Reforçada)*: A entrevista confirmou que a usuária já utiliza aplicativos de saúde para consultar históricos médicos e receitas com sucesso quando a interface é direta. Mantém-se a restrição de **não utilizar IA preditiva ou diagnóstica** sobre os arquivos das receitas.

### 5.3 Tabela de Versionamento do Backlog

| ID | Título da User Story | Categoria da Mudança | Impacto / Justificativa com Base na Entrevista |
|---|---|---|---|
| **US 01** | Minimização de Dados no Cadastro | Modificada | Redução de etapas no fluxo inicial para evitar burocracia excessiva de entrada. |
| **US 10** | Notificações Privadas na Tela de Bloqueio | Modificada | Integração com os novos alarmes sonoros solicitados pela entrevistada. |
| **US 15** | Usabilidade e Interface Simplificada | Modificada | Foco em navegação direta e explicativa para o público da terceira idade. |
| **US 18** | Armazenamento de Receitas Sem IA Diagnóstica | Mantida | Suporte à visualização de receitas digitais conforme hábito de uso da paciente. |
| **US 21** | Lembretes e Alertas Sonoros | Incluída (Nova) | Atende diretamente à dor de memorizar múltiplos horários de cabeça. |
| **US 22** | Acesso Simplificado / Login Descomplicado | Incluída (Nova) | Elimina barreiras e burocracia de autenticação relatadas pela usuária. |
| **US 23** | Painel de Receita Ativa em Destaque | Incluída (Nova) | Transpõe o hábito físico de manter receitas visíveis para a tela do app. |

---

## 6. Template e Cartão da Persona

![Persona Maria das Dores](../artefatos/persona_maria_das_dores.png)

Anexo da estrutura de persona preenchido com base nas experiências de Maria das Dores com o uso de medicações e tecnologia:
- [Cartão visual da Persona — Maria das Dores](../artefatos/persona_maria_das_dores.png)
- [Template de Persona — Maria das Dores (Google Drive)](https://drive.google.com/file/d/1nLqVbt53WAde8vaC1FDUi5hPwvpirjfC/view?usp=drivesdk)
