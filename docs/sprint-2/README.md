# Sprint 2 — DoseCerta

> Fonte: [Notion — Sprint 2](https://app.notion.com/p/Sprint-2-DoseCerta-03692abfa40049c3ab89f9fb3ac8e6bc)

---

## 1. Planejamento

- **Período:** 29/10
- **Data do Sprint Planning:** 29/10
- **Objetivo da sprint:** Mapear, justificar e especificar os cenários BDD (Gherkin) e protótipos de média fidelidade para as 3 User Stories prioritárias do DoseCerta (US 21, US 22 e US 23), focando em resolver as principais dores da persona Maria das Dores (65 anos).
- **Critérios de sucesso:**
  - Seleção e justificativa estratégica de 3 User Stories focadas no MVP e na acessibilidade para a terceira idade.
  - Criação dos cenários de teste BDD no formato Gherkin (`Dado / Quando / Então`) para todas as USs selecionadas.
  - Desenvolvimento de protótipos de média fidelidade com paleta visual padronizada (branco, azul e botões interativos em verde) anexados à documentação.

---

## 2. Escopo, Justificativas Estratégicas e Backlog da Sprint

### 1. US 21 · Lembretes e Alertas Sonoros de Medicação
- **Prioridade:** Alta (Funcionalidade Central / MVP)
- **História de Usuário:** *Como usuária que organiza medicamentos de cabeça, quero receber alarmes sonoros e visuais nos horários exatos das doses, para que eu não precise sobrecarregar minha memória diária.*
- **Justificativa Estratégica:** É a funcionalidade central do produto (MVP). Na entrevista, Maria das Dores relatou que toma uma quantidade significativa de remédios e guarda todos os horários apenas na memória, além de confirmar que a ausência da medicação altera suas taxas de saúde. O alarme sonoro elimina o risco de esquecimento e a sobrecarga cognitiva.
- **Critérios de Aceite:**
  - Disparo de alarme sonoro e visual no horário exato da dose configurada.
  - Presença de botão verde de confirmação direta ("Confirmar Dose") e botão secundário ("Adiar 10 min").
  - Registro automático da dose confirmada no histórico diário.

### 2. US 22 · Acesso Simplificado / Login Descomplicado
- **Prioridade:** Alta (Eliminação de Barreira de Entrada)
- **História de Usuário:** *Como usuária idosa, quero entrar no aplicativo através de um fluxo de autenticação rápido e com poucas etapas (ex.: biometria ou PIN simples), para evitar burocracias que desmotivam o uso.*
- **Justificativa Estratégica:** Ataca diretamente a maior dor e barreira de uso apontada pela usuária. Maria das Dores destacou categoricamente que o excesso de burocracia e etapas de acesso em aplicativos gera desmotivação e abandono. Garantir um acesso em um toque é pré-requisito para que o app seja utilizado no dia a dia.
- **Critérios de Aceite:**
  - Autenticação rápida por biometria (digital ou leitura facial) em 1 toque.
  - Alternativa de login por teclado numérico amplo com PIN de 4 dígitos.
  - Interface limpa sem exigência de senhas complexas ou burocracia.

### 3. US 23 · Painel de Receita Ativa em Destaque
- **Prioridade:** Média-Alta (Engajamento e Hábito Real)
- **História de Usuário:** *Como usuária organizada, quero fixar minha receita médica mais recente na tela principal do aplicativo, para que eu possa consultar dosagens e horários rapidamente sem precisar navegar por vários menus.*
- **Justificativa Estratégica:** Mapeia e digitaliza um hábito físico real da persona. Durante a entrevista, ela mencionou que deixa receitas novas sempre à vista na casa para tirar dúvidas. Trazer o documento fixado no topo do dashboard traz familiaridade e agilidade imediata.
- **Critérios de Aceite:**
  - Card fixo no topo da tela inicial com os dados da receita médica recente.
  - Botão para "Visualizar Receita Completa" abrindo o arquivo/imagem original em tela cheia com recurso de zoom.

---

## 3. Acompanhamento e Cerimônias

### Daily Scrum — Reunião 1 (29/10)
- **Progresso:** Definição do escopo da Sprint 2, priorização das 3 User Stories da persona Maria das Dores (65 anos) e escrita dos cenários BDD no formato Gherkin.
- **Próximo passo:** Padronização visual dos protótipos de média fidelidade com a paleta acessível do projeto.
- **Impedimentos:** Nenhum.

### Entregas e Decisões
- **Entregas concluídas:**
  - Justificativa estratégica das 3 User Stories priorizadas.
  - Especificação completa dos cenários BDD em Gherkin.
  - Protótipos de tela em média fidelidade anexados (`prototipo_us21_alarme.png`, `prototipo_us22_login.png` e `prototipo_us23_receita.png`).
- **Decisões tomadas:**
  - Foco na usabilidade para idosos (65 anos), priorizando a remoção de barreiras de acesso (login simplificado).
  - Padronização da paleta visual: fundo claro, estrutura em tons de azul e botões de ação interativos em verde vibrante.
- **Riscos ou pendências relevantes:** Nenhum risco identificado nesta fase de prototipação.

### Ata de Sprint Review (29/10)
- **O que foi demonstrado:** Apresentação da justificativa do backlog da Sprint 2, cenários BDD (Gherkin) e demonstração dos protótipos de média fidelidade para os fluxos de alarme de medicação, login biométrico e receita em destaque.
- **Ajustes no backlog:** Manter as 3 User Stories validadas para a etapa de desenvolvimento e implementação.

### Ata de Sprint Retrospective (29/10)
- **O que funcionou bem:** Boa distribuição das tarefas e rapidez na especificação BDD e criação dos protótipos visuais alinhados à persona.
- **O que pode melhorar:** Organização prévia das datas das cerimônias do Scrum no calendário da equipe.
- **Ações para a próxima sprint:** Iniciar o planejamento da Sprint 3 focado na arquitetura de software e componentes técnicos do aplicativo.

---

## 4. Cenários BDD (Formato Gherkin)

### US 21 — Lembretes e Alertas Sonoros de Medicação

```gherkin
Funcionalidade: Alertas e Lembretes de Medicação
  Como usuária do aplicativo DoseCerta
  Quero receber alarmes nos horários exatos das minhas doses
  Para garantir a adesão ao tratamento e manter minhas taxas de saúde equilibradas

  Cenário: Notificação de alarme no horário exato da dose
    Dado que a usuária Maria das Dores tem um alarme configurado para "Losartana 50mg" às 20:00
    E o aplicativo está instalado no smartphone com permissões de notificação ativas
    Quando o relógio do sistema atingir o horário de 20:00
    Então o aplicativo deve emitir um alerta sonoro característico e exibir um card de notificação em destaque
    E a notificação deve exibir o nome do medicamento, a dosagem e o botão "Confirmar Dose"
    E a tela deve oferecer a opção de "Adiar 10 minutos"

  Cenário: Confirmação e registro do cumprimento da dose
    Dado que a notificação de alarme do medicamento "Losartana 50mg" está ativa na tela do celular
    Quando a usuária tocar no botão "Confirmar Dose"
    Então o alarme sonoro deve ser interrompido imediatamente
    E o sistema deve registrar a dose como concluída no histórico diário
    E uma mensagem de confirmação visual "Dose registrada com sucesso" deve ser exibida
```

### US 22 — Acesso Simplificado / Login Descomplicado

```gherkin
Funcionalidade: Autenticação Direta e Simplificada
  Como usuária da terceira idade com preferência por navegação ágil
  Quero acessar o DoseCerta com poucas etapas e sem preenchimento de senhas complexas
  Para evitar burocracia e utilizar o aplicativo sem desmotivação

  Cenário: Autenticação bem-sucedida por biometria (Digital / Facial)
    Dado que a usuária Maria das Dores cadastrou previamente sua biometria no smartphone
    E o aplicativo DoseCerta está na tela inicial de login
    Quando a usuária tocar no botão central "Entrar com Biometria"
    E o leitor biométrico do celular reconhecer a digital cadastrada
    Então o aplicativo deve autenticar a sessão instantaneamente
    E direcionar a usuária diretamente para a tela principal (Dashboard) sem exigir senhas adicionais

  Cenário: Recuperação de acesso por PIN de 4 dígitos
    Dado que o leitor biométrico do dispositivo falhou ou não está disponível
    Quando a usuária optar pelo login alternativo por PIN
    Então o sistema deve exibir um teclado numérico com botões amplos e visíveis
    E ao digitar corretamente o PIN de 4 dígitos, a usuária deve ser redirecionada imediatamente para o dashboard do aplicativo
```

### US 23 — Painel de Receita Ativa em Destaque

```gherkin
Funcionalidade: Visualização de Receita Médica em Destaque
  Como usuária que gosta de manter prescrições médicas visíveis
  Quero acessar minha receita ativa no topo da tela inicial
  Para tirar dúvidas de dosagens e horários de forma imediata

  Cenário: Exibição da receita médica fixada na tela inicial
    Dado que a usuária Maria das Dores possui uma receita médica ativa cadastrada no DoseCerta
    Quando a usuária realizar o login e acessar a tela principal do aplicativo
    Então o topo do dashboard deve exibir o card "Receita em Destaque"
    E o card deve apresentar o nome do médico responsável, a lista de remédios e suas dosagens
    E deve haver o botão "Visualizar Receita Completa" para abrir a foto ou PDF do documento original

  Cenário: Acesso ao documento original da receita
    Dado que o card da receita ativa está visível na tela inicial
    Quando a usuária clicar no botão "Visualizar Receita Completa"
    Então o aplicativo deve abrir a imagem/PDF da receita em tela cheia
    E permitir ajuste de zoom para facilitar a leitura por pessoas idosas
```

---

## 5. Protótipos de Média Fidelidade

### Protótipo 1 — US 21 (Alarme de Medicação)
- **Arquivo:** [prototipos/prototipo_us21_alarme.png](prototipos/prototipo_us21_alarme.png)
- **Descrição da UI:** Tela de alarme em pop-up responsivo com tipografia ampliada, identificador do remédio ("Losartana 50mg"), botão verde de alta visibilidade ("Confirmar Dose") e botão secundário amarelo ("Adiar 10 min").

![Protótipo US 21 — Alarme de Medicação](prototipos/prototipo_us21_alarme.png)

### Protótipo 2 — US 22 (Acesso Simplificado / Login)
- **Arquivo:** [prototipos/prototipo_us22_login.png](prototipos/prototipo_us22_login.png)
- **Descrição da UI:** Tela de entrada minimalista com foco na acessibilidade para idosos, destacando o botão central para login por leitura biométrica e alternativa de teclado numérico simplificado.

![Protótipo US 22 — Acesso Simplificado](prototipos/prototipo_us22_login.png)

### Protótipo 3 — US 23 (Dashboard com Receita Ativa)
- **Arquivo:** [prototipos/prototipo_us23_receita.png](prototipos/prototipo_us23_receita.png)
- **Descrição da UI:** Dashboard da usuária apresentando a **Receita em Destaque** fixada no topo da tela com as prescrições do Dr. Roberto Silva, seguida do painel de "Próximas Doses do Dia".

![Protótipo US 23 — Receita em Destaque](prototipos/prototipo_us23_receita.png)
