# Sprint 5 — Planning Poker, Implementação do MVP e V&V (US 21 e US 22)

> Fonte: [Notion — Sprint 5](https://app.notion.com/p/Sprint-5-41b3e3d068708031927dfc7aa2507932)  
> Documentação complementar no repositório: [validacao_aceitacao_sprint5.md](../validacao_aceitacao_sprint5.md)

- **Status:** Concluída
- **Capacidade (Velocity):** 13 Story Points em 12 dias
- **Entrega central:** Estrutura inicial do Monólito Modular em 3 Camadas (Java + Spring Boot), Testes de Unidade (Ciclo RED-GREEN-REFACTOR), Código Refatorado, Roteiro de Teste de Aceitação e Checklist de Aceite (Definition of Done).
- **Equipe:** Pedro Henrique, Jefferson Souza, Kauã Carlos e Alex Ian.
- **Stack:** Java, Spring Boot 3, JUnit 5 e Mockito.

---

## 1. Nova Versão do Backlog (Planning Poker — Fibonacci)

A equipe realizou a cerimônia de Planning Poker utilizando a sequência de Fibonacci (1, 2, 3, 5, 8, 13):

| ID da User Story | Resumo da Funcionalidade | Prioridade (Cliente) | Story Points |
|---|---|---|---|
| **US 22** | Autenticação simples via PIN (4 dígitos) ou biometria | Essencial | **5** |
| **US 21** | Marcar dose como "Concluída/Adiada" na notificação | Essencial | **8** |
| **US 10** | Lembretes de medicação com privacidade de dados (LGPD) | Essencial | 5 |
| **US 23** | Fixar foto da receita médica ativa na tela inicial | Importante | 3 |
| **US-RNF 05** | Sincronização offline e armazenamento local (PWA) | Desejável / Importante | 13 |

---

## 2. Seleção do Backlog da Sprint 5

- **US 22 (Autenticação) — 5 SP:** Prioridade Essencial. Sem a garantia de identidade, não é possível registrar dados médicos confidenciais da persona (Dona Maria).
- **US 21 (Registro de Doses) — 8 SP:** Prioridade Essencial. Representa o valor principal da aplicação. Sem o registro e manipulação do status da dose, o sistema perde o seu propósito central.
- **Total da Sprint 5:** 5 SP + 8 SP = **13 Story Points** (capacidade atingida).

---

## 3. Verificação e Validação (V&V) e TDD

Os detalhes completos dos ciclos TDD (RED, GREEN, REFACTOR), critérios de aceitação Given-When-Then, roteiro não técnico de demonstração e Definition of Done das US 21 e US 22 estão documentados em [validacao_aceitacao_sprint5.md](../validacao_aceitacao_sprint5.md) e implementados em:

- [AuthService.java](../../src/main/java/com/dosecerta/api/services/AuthService.java) e [AuthServiceTest.java](../../src/test/java/com/dosecerta/api/services/AuthServiceTest.java) (3/3 testes aprovados)
- [DoseService.java](../../src/main/java/com/dosecerta/api/services/DoseService.java) e [DoseServiceTest.java](../../src/test/java/com/dosecerta/api/services/DoseServiceTest.java) (3/3 testes aprovados)
- [AuthController.java](../../src/main/java/com/dosecerta/api/controllers/AuthController.java) (`POST /api/v1/auth/login`)
- [DoseController.java](../../src/main/java/com/dosecerta/api/controllers/DoseController.java) (`PATCH /api/v1/doses/{id}/concluir` e `/adiar`)

### Resumo das Refatorações Realizadas

- **US 22 (`AuthService`):**
  1. Pré-compilação da Regex (`Pattern.compile("^\\d{4}$")`) evitando recompilação a cada login.
  2. Princípio da Responsabilidade Única (SRP): `validarFormatoPin`, `obterPinCadastrado` e `verificarCorrespondenciaPin`.
- **US 21 (`DoseService`):**
  1. Eliminação de código duplicado (DRY): busca centralizada em `buscarDoseObrigatoria`.
  2. Eliminação de número mágico: constante `MINUTOS_ADIAMENTO_PADRAO = 15L`.
  3. Isolamento do cálculo de reagendamento em `calcularNovoHorarioProgramado`.

### Checklist de Aceite (Definition of Done)

| User Story | Critério de Qualidade | Status | Evidência |
|---|---|---|---|
| **US 22** | Verificação (Código) | Aprovado | Suíte `AuthServiceTest` (JUnit 5 + Mockito) executando com 100% de sucesso (3/3 testes passando). |
| **US 22** | Validação (Negócio) | Aprovado | Cenários CA01, CA02 e CA03 demonstrados e homologados na Sprint Review. |
| **US 22** | Status final | **DONE** | User Story aceita e movida para Concluído no Backlog da Sprint 5. |
| **US 21** | Verificação (Código) | Aprovado | Suíte `DoseServiceTest` (JUnit 5 + Mockito) executando com 100% de sucesso (3/3 testes passando). |
| **US 21** | Validação (Negócio) | Aprovado | Cenários CA01, CA02 e CA03 demonstrados e homologados visualmente na Sprint Review. |
| **US 21** | Status final | **DONE** | User Story aceita e movida para Concluído no Backlog da Sprint 5. |

---

## 4. Supervisão Humana no Uso da GenAI

A IA Generativa foi utilizada como apoio na geração do boilerplate inicial (3 camadas), estruturação dos testes (Arrange-Act-Assert), configuração de mocks com Mockito e sugestão de refatorações. A revisão humana garantiu:
- Que os testes unitários falharam na fase RED antes da implementação.
- Que o isolamento de dependências externas (`UsuarioRepository`, `TokenProvider` e `DoseRepository`) foi respeitado sem chamadas reais ao banco de dados.
- Que as exceções e mensagens de erro correspondem exatamente aos Critérios de Aceitação definidos para a persona Dona Maria das Dores.
