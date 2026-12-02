# Sprint 4 — Arquitetura do Sistema

> Fonte: [Notion — Sprint 4: Arquitetura do Sistema](https://app.notion.com/p/Sprint-4-Arquitetura-do-Sistema-e6b3e3d068708279a4fa81a0ffc5e860)

- **Status:** Concluída
- **Entrega central:** Refinamento de User Stories, Agrupamento Semântico, Mapeamento de Componentes Arquiteturais e Diagrama UML de Componentes.
- **Equipe:** Pedro, Alex, Kauã e Jeff.

---

# Atividade Acadêmica: Do Requisito à Arquitetura Moderna — Princípios, Estilos e Design Guiado por Prompts

## 1. Passo 1 — Refinamento de Requisitos (Prompt 1)

| ID | User Story original | User Story higienizada |
|---|---|---|
| **US 22** | Como usuária idosa, quero entrar no aplicativo de forma fácil para não me chatear. | Como paciente idoso, eu quero autenticar-me no sistema via biometria ou PIN de 4 dígitos, para que eu acesse a aplicação rapidamente sem memorizar senhas complexas. |
| **US 23** | Como usuária organizada, quero fixar minha receita médica na tela principal do aplicativo. | Como paciente, eu quero fixar a foto da minha receita médica mais recente no ecrã inicial, para que eu possa consultar as dosagens rapidamente sem navegar por múltiplos menus. |
| **US 10** | Como usuário, eu quero que os lembretes não mostrem o nome do medicamento por padrão na tela de bloqueio. | Como paciente, eu quero receber notificações de alarme nos horários da medicação que ocultem o nome do remédio no ecrã de bloqueio, para que a minha privacidade médica seja mantida em locais públicos. |
| **US 21** | Como usuária, quero receber alarmes e marcar se tomei ou não o remédio na hora. | Como paciente, eu quero marcar uma dose como “Concluída” ou “Adiada (15 min)” diretamente na notificação, para que o meu histórico de adesão fique atualizado sem esforço. |
| **US-RNF 05** | Como usuária, quero registrar e consultar informações essenciais mesmo sem internet e sincronizá-las depois. | Como paciente em área de baixa cobertura de internet, eu quero que os meus registos de doses tomadas sejam salvos localmente, para que o histórico seja sincronizado com o servidor automaticamente assim que a conexão retornar. |

**Validação Humana:** A equipa, sob a liderança de Pedro, reviu as histórias refinadas para garantir que seguem o padrão INVEST: independentes, negociáveis, valiosas, estimáveis, pequenas e testáveis. Foram descartadas métricas de tempo pouco realistas, e o foco retornou à clareza do objetivo (como biometria versus senha).

---

## 2. Passo 2 — Agrupamento Semântico e Tópicos Funcionais (Prompt 2)

### IAM / Autenticação
- **User Stories relacionadas:** US 22.
- **Observações:** Foco total em reduzir o atrito do login (biometria ou PIN). Gestão segura de tokens (JWT).

### Gestão Clínica / Receitas
- **User Stories relacionadas:** US 23, US 21.
- **Observações:** O “Core Domain”. Trata exclusivamente do histórico de doses e armazenamento da foto da prescrição.

### Notificações
- **User Stories relacionadas:** US 10.
- **Observações:** Componente guiado pelo *Privacy by Design*. Interliga o CRON/agendamento com o ecrã de bloqueio do SO móvel sem violar a LGPD.

### Sincronização Offline
- **User Stories relacionadas:** US-RNF 05.
- **Observações:** Vital para o PWA. Assegura a integridade (fila persistente) quando não há rede, sem sobreposição de dados (conflitos de sincronização).

---

## 3. Passo 3 — Decisão de Estilo Arquitetural (Prompt 3)

**Estilo arquitetural escolhido:** Monólito Modular em Três Camadas + Frontend PWA

### Mapeamento de componentes arquiteturais

| Componente / camada | Responsabilidade | User Stories / domínio | Interfaces e dependências |
|---|---|---|---|
| **Frontend PWA** | Interceptar conexões (Service Worker) e armazenar filas no IndexedDB (Offline Manager). | US-RNF 05 (Sincronização Offline) | Depende da API REST Backend (síncrona) via TLS 1.3. |
| **Camada de apresentação (Controllers)** | Expor os endpoints REST e validar os *payloads* e permissões de entrada. | Todas | Contratos REST JSON (recebem chamadas do PWA). |
| **Camada de aplicação / domínio (Services)** | Executar as lógicas de negócio separadas em Auth, Prescription e Notifications. | IAM, Gestão Clínica e Notificações | Chama Repositories. O componente Notificações escuta a agenda do Prescription. |
| **Camada de dados / infraestrutura (Repositories)** | Persistência criptografada em PostgreSQL (AES-256). | IAM e Gestão Clínica | Acoplado aos Models/Entities. |

### Justificativas de escalabilidade
- **Adoção do Monólito Modular:** Como o DoseCerta é um MVP, adotar Microsserviços geraria complexidade desnecessária (*overhead* de rede e DevOps). A separação rígida por pacotes (módulos) no monólito permite isolar o desenvolvimento de cada domínio sem “código espaguete”.
- **Frontend Desacoplado:** A decisão pelo PWA (Progressive Web App) transfere carga computacional leve para o lado do cliente (IndexedDB) e resolve de forma elegante a sincronização assíncrona.
- **Trade-off aceite:** A arquitetura terá que realizar sincronização de fila (*batching*) e lidar com possíveis conflitos em vez de chamadas 100% imediatas.

### Interfaces públicas planejadas (APIs)

| API / endpoint ou contrato | Método | Consumidor | Finalidade e dados envolvidos | Regras de segurança / erros |
|---|---|---|---|---|
| `/api/v1/auth/login` | POST | PWA | Autentica via PIN e devolve token. | Limite de 5 tentativas falhadas; bloqueio de 15 min. |
| `/api/v1/prescriptions/active` | GET | PWA | Devolve JSON com a agenda de medicamentos do dia. | Token JWT (Bearer) obrigatório. |
| `/api/v1/doses/history` | POST | PWA | Grava doses (aceita array para *batching* de envios offline). | JWT e validação de horário no Backend. |

---

## 4. Passo 4 — Diagrama de Componentes UML (Prompt 4)

![Diagrama de Arquitetura do Sistema](../arquitetura/diagrama-arquitetura.png)

Código-fonte PlantUML do diagrama de componentes:

```plantuml
@startuml
!theme plain
skinparam componentStyle rectangle

package "DoseCerta PWA (Frontend Mobile-First)" {
    [Interface UI (Acessível)] as UI
    [Service Worker (Offline Manager)] as SW
    database "Armazenamento Local (IndexedDB)" as LocalDB
}

package "DoseCerta API (Backend Java)" {
    interface "REST API" as API
    [Auth Manager] as Auth
    [Prescription Service] as Prescriptions
    [Notification Engine] as Notifications
}

database "Banco de Dados Central" {
    [PostgreSQL (Dados Encriptados AES-256)] as DB
}

' Relações Frontend
UI --> SW : Intercepta chamadas de rede
SW --> LocalDB : Lê/Grava em modo offline
SW --> API : Sincroniza fila de requisições (TLS 1.3)
UI --> API : Acesso direto (Online)

' Relações Backend
API --> Auth : Rota de Login/Tokens
API --> Prescriptions : Consulta/Registo de Doses
Prescriptions --> Notifications : Agenda horários
Notifications --> UI : Dispara Push Notifications

' Relações Banco de Dados
Auth --> DB : Valida utilizador
Prescriptions --> DB : Persiste dados de saúde
@enduml
```

---

## 5. Documentação de Prompts e Validação Humana

Aplicou-se o princípio *human-in-the-loop*: a equipa reviu as sugestões da IA, verificou a coerência com os requisitos e com o contexto do DoseCerta, e corrigiu inconsistências antes de incorporar na documentação.

### Registo de prompts e revisão

| Prompt | Objetivo | Resultado aproveitado | Revisão humana / correções |
|---|---|---|---|
| **Prompt 1** | Refinar requisitos e User Stories (padrão INVEST). | Clarificação da gramática para os critérios e eliminação de termos subjetivos. | Foram identificadas restrições éticas ausentes em algumas histórias; a equipa repôs a obrigatoriedade da ocultação de dados médicos da Persona. |
| **Prompt 2** | Agrupar histórias em tópicos funcionais. | Agrupamento central em “Gestão Clínica” e “IAM”. | Corrigimos o agrupamento da sincronização, isolando-a do domínio clínico para o domínio de infraestrutura/resiliência. |
| **Prompt 3** | Apoiar a decisão e o mapeamento arquitetural. | Desenho da solução via PWA + Service Workers. | A alternativa AWS SNS/SQS foi considerada excessivamente complexa para o MVP; a equipa optou por uma arquitetura de Monólito Modular com agendamento local. |
| **Prompt 4** | Gerar o diagrama UML de componentes. | Código sintático base em formatação PlantUML. | A equipa ajustou as setas de dependência no código-fonte, garantindo que o Auth Manager consultava diretamente o PostgreSQL e não passava pelos outros pacotes. |

### Complemento — prompts, IA e respostas (reconstrução editorial)

**IA utilizada:** Gemini.  
*Nota de rastreabilidade:* os prompts abaixo são reconstruções editoriais baseadas nos objetivos documentados, e as respostas são sínteses do conteúdo consolidado nesta página.

1. **Prompt 1 — Refinamento das User Stories:** *"Revise as User Stories do DoseCerta segundo o padrão INVEST. Preserve a intenção de cada requisito, torne as histórias claras e testáveis, elimine termos subjetivos e sinalize questões de privacidade e acessibilidade. Apresente a versão original e a versão refinada lado a lado."*
   - **Síntese:** refinamento de US 22, US 23, US 10, US 21 e US-RNF 05, com ajustes humanos em privacidade e critérios testáveis.
2. **Prompt 2 — Agrupamento semântico:** *"Organize as User Stories refinadas por domínio funcional do DoseCerta. Para cada domínio, liste os IDs relacionados e explique brevemente as responsabilidades e dependências. Sugira separações quando um requisito pertencer a outro domínio."*
   - **Síntese:** agrupamento em IAM/Autenticação, Gestão Clínica/Receitas, Notificações e Sincronização Offline.
3. **Prompt 3 — Estilo e componentes arquiteturais:** *"Com base nas User Stories e nos domínios do DoseCerta, recomende uma arquitetura adequada a um MVP. Compare os principais trade-offs, descreva camadas, componentes, responsabilidades, interfaces e dependências, considerando o uso offline por um PWA."*
   - **Síntese:** adoção de Monólito Modular em três camadas com frontend PWA, descartando microsserviços e SNS/SQS.
4. **Prompt 4 — Diagrama de componentes PlantUML:** *"Gere o código PlantUML de um diagrama de componentes para o DoseCerta, representando o PWA, o gerenciamento offline, a API, os serviços de autenticação, prescrições e notificações, o banco de dados e suas relações. Mantenha o diagrama coerente com a arquitetura definida."*
   - **Síntese:** código PlantUML gerado e corrigido pela equipa para ligar o `Auth Manager` diretamente ao PostgreSQL.

---

## 6. Atas da Sprint Review e da Sprint Retrospective

### Ata da Sprint Review
- **Data:** 8 de Novembro de 2026.
- **Participantes:** Pedro Henrique Trajano da Silva, Jefferson Souza de Paulo, Kauã Carlos e Alex Ian.
- **Pauta e demonstrações:** Apresentação das User Stories refinadas (padrão INVEST), agrupamento semântico de domínios, validação da arquitetura escolhida (Monólito Modular + PWA) e revisão do diagrama UML de componentes.
- **Feedback:** A equipa concluiu que o uso de IA acelerou a modelagem, mas exigiu forte revisão crítica. A sugestão inicial da IA de utilizar microsserviços e mensageria cloud (AWS SNS/SQS) foi rejeitada por adicionar complexidade desnecessária a um MVP.
- **Decisão:** O diagrama UML gerado pela IA foi aprovado após uma correção manual nas dependências (garantindo que o *Auth Manager* acede diretamente à base de dados sem passar por outros serviços).
- **Encaminhamento:** A arquitetura em 3 Camadas (Controllers, Services, Repositories) combinada com o PWA offline-first está oficialmente validada para o contexto da Dona Maria das Dores. Avançar para a configuração do repositório de código.

### Ata da Sprint Retrospective
- **Data:** 9 de Novembro de 2026.
- **Participantes:** Pedro Henrique Trajano da Silva, Jefferson Souza de Paulo, Kauã Carlos e Alex Ian.
- **O que funcionou bem:**
  - A divisão sequencial dos 4 prompts entre os membros da equipa funcionou perfeitamente e evitou sobrecarga.
  - A geração de código-base UML pelo PlantUML economizou muito tempo de desenho manual.
- **O que pode melhorar:**
  - A IA tende a "esquecer" restrições éticas de privacidade se não for constantemente lembrada no prompt. No futuro, os prompts devem carregar o contexto da LGPD de forma mais explícita.
- **Ações acordadas e responsáveis:**
  - **Pedro:** Criar o repositório no GitHub e inicializar a estrutura do projeto em Java (Spring Boot) respeitando a divisão de pacotes definida no diagrama.
  - **Jeff e Kauã:** Pesquisar a configuração básica do *Service Worker* e *IndexedDB* para o Frontend PWA.
  - **Alex:** Consolidar e exportar o PDF de toda a página do Notion para envio final no Google Classroom da disciplina.
- **Status final:** Atas preenchidas e Sprint 4 oficialmente encerrada.
