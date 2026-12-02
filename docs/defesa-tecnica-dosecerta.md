# Defesa Técnica do DoseCerta

> Arquivo original anexado em [Defesa_Tecnica_DoseCerta.pptx](artefatos/Defesa_Tecnica_DoseCerta.pptx).

**Tema:** Arquitetura, Estrutura e Implementação de Software  
**Equipe DoseCerta:** Pedro Trajano, Alex Ian, Kauã Carlos e Jefferson Souza

---

## Slide 1 — Capa
- **DoseCerta:** Arquitetura, Estrutura e Implementação de Software.

## Slide 2 — Equipe DoseCerta
- Pedro Trajano · Alex Ian · Kauã Carlos · Jefferson Souza.

## Slide 3 — Tópicos
1. Arquitetura do sistema
2. Operação offline com PWA
3. Segurança e privacidade
4. Implementação em camadas
5. Próximos passos

## Slide 4 — Introdução / Contexto Visual
- Slide visual de abertura da arquitetura.

## Slide 5 — Modelagem de Domínios e Padrão INVEST
- User Stories são refinadas com foco em rastreabilidade e testes.
- A separação semântica organiza o sistema em três domínios principais:
  - **IAM (Autenticação)**
  - **Gestão Clínica (Core)**
  - **Notificações**

## Slide 6 — Trade-offs e Escolha do Padrão
- O padrão escolhido é um **Monólito Modular em Três Camadas com PWA**.
- Microsserviços foram descartados para evitar *overhead* prematuro no MVP.
- **Controllers**, **Services** e **Repositories** mantêm separação estrita de responsabilidades.

## Slide 7 — Resiliência e PWA (Progressive Web App)
- **Cliente offline:** Service Workers interceptam chamadas de rede para permitir funcionamento offline-first.
- **Fila local:** IndexedDB mantém localmente uma fila de requisições.
- A sincronização em lotes assíncronos comunica-se com a **API REST via TLS 1.3**.

## Slide 8 — Diagrama de Componentes (UML)
- Representação do diagrama de componentes UML do sistema (disponível também em [arquitetura/diagrama-arquitetura.png](arquitetura/diagrama-arquitetura.png)).

## Slide 9 — Estrutura de Dados e Privacidade
- O banco de dados relacional centralizado utiliza **PostgreSQL**.
- Dados sensíveis, incluindo prescrições, são cifrados via **AES-256**.
- A engine de notificações acoplada ao sistema operacional móvel oculta nomes médicos.

## Slide 10 — Dimensionamento e Core Domain
- A sequência de Fibonacci (1, 2, 3, 5, 8) no Planning Poker estima a complexidade arquitetural.
- A implementação prioriza **Autenticação (Segurança)** e **Registro de Doses (Regra de Negócio)**.
- Entregas isoladas garantem valor contínuo no pipeline.

## Slide 11 — Implementação: API REST
- `AuthController` (Java / Spring Boot) — Endpoint de validação de biometria/PIN.

## Slide 12 — Implementação: Regras de Negócio
- `DoseService` — Isolamento da regra de processamento de horários (`LocalDateTime`).

## Slide 13 — Implementação: Entidades e Repositórios
- `DoseEntity` mapeada via JPA/Hibernate conectada ao PostgreSQL.

## Slide 14 — Próximos Passos
- Implementar testes automatizados com JUnit/Mockito na camada Service.
- Estruturar o fluxo de CRON Jobs para notificações assíncronas.
- Integrar definitivamente a UI à fila de sincronização do IndexedDB.

## Slide 15 — Encerramento
- Obrigado!
