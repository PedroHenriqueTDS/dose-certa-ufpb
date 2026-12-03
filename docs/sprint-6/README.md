# Sprint 6 — Incremento do MVP, TDD e Validação (US 10 e US 23)

> Fonte: [Notion — Sprint 6](https://app.notion.com/p/Sprint-6-4233e3d0687080d38ea8d9306310397e)  
> Documentos complementares da Sprint 6 no repositório:
> - [planejamento_sprint6.md](planejamento_sprint6.md)
> - [evidencias_tdd_us10.md](evidencias_tdd_us10.md)
> - [consolidado_testes_sprint6.md](consolidado_testes_sprint6.md)
> - [atas_sprint6.md](atas_sprint6.md)

- **Status:** Concluída
- **Duração:** 7 dias (25/11/2026 a 02/12/2026)
- **Capacidade (Velocity):** 8 Story Points
- **Entrega central:** Seleção do Sprint Backlog proporcional a 7 dias, implementação das US 10 e US 23 na arquitetura em 3 camadas, ciclo completo de TDD (RED, GREEN, REFACTOR), roteiros e checklists de aceitação, protótipo de consumo Frontend PWA e atas das cerimônias.
- **Equipe:** Pedro Henrique, Jefferson Souza, Kauã Carlos e Alex Ian.
- **Stack:** Java 17 / Spring Boot 3, JUnit 5 e Mockito.

---

## 1. Backlog Atualizado e Seleção da Sprint 6

Na Sprint 5, a equipe entregou 13 Story Points em 12 dias (média aproximada de 1,08 SP/dia). Para a Sprint 6, com duração reduzida para **7 dias**, a capacidade foi ajustada proporcionalmente para **8 Story Points**.

| ID da User Story | Resumo da Funcionalidade | Prioridade | Story Points | Status |
|---|---|---|---|---|
| **US 21** | Marcar dose como "Concluída/Adiada" e Histórico | Essencial | 8 | Concluída (Sprint 5) |
| **US 22** | Autenticação simples (PIN 4 dígitos / Biometria) | Essencial | 5 | Concluída (Sprint 5) |
| **US 10** | Lembretes de medicação com Privacidade (LGPD) | **Essencial** | **5** | **Selecionada (Sprint 6)** |
| **US 23** | Fixar foto da receita médica ativa na tela inicial | **Importante** | **3** | **Selecionada (Sprint 6)** |
| **US-RNF 05** | Sincronização offline e armazenamento local (PWA) | Desejável / Importante | 13 | Backlog Futuro |

**Justificativa da Seleção (Total = 8 SP):**
- **US 10 (5 SP):** Única história de prioridade **Essencial** restante no backlog, crítica para atender ao requisito de *Privacy by Design* (LGPD).
- **US 23 (3 SP):** Próxima história por ordem de prioridade (**Importante**) e com esforço compatível com os 3 SP restantes da capacidade da sprint.
- **US-RNF 05 (13 SP):** Permanece no backlog futuro por exceder a capacidade de 7 dias.

---

## 2. US 10 — Lembretes de Medicação com Privacidade (Essencial | 5 SP)

**User Story:** Como paciente, quero receber notificações de alarme nos horários da medicação que ocultem o nome do remédio na tela de bloqueio, para que minha privacidade médica seja mantida em locais públicos.

**Critérios de Aceitação (Given-When-Then):**
- **CA01 (Privacidade por Padrão):** Dado um lembrete para o medicamento `"Losartana 50mg"` com modo privado ativo (`ocultarNome = true`), quando a notificação for gerada, então a mensagem exibida na tela de bloqueio deve ser `"Hora da sua medicacao - DoseCerta"`, sem expor o nome do remédio.
- **CA02 (Exibição Autorizada):** Dado um paciente que desativou a ocultação (`ocultarNome = false`), quando a notificação for gerada, então a mensagem deve exibir `"Hora de tomar: Losartana 50mg"`.
- **CA03 (Horário Inválido):** Dado um horário nulo ou anterior ao momento atual, quando tentar agendar o lembrete, então o sistema deve lançar `IllegalArgumentException` com a mensagem `"Horario de lembrete invalido"`.

### Evidências e Roteiro de Aceitação (US 10)
- Registro detalhado do ciclo RED-GREEN-REFACTOR e `@WebMvcTest` em [evidencias_tdd_us10.md](evidencias_tdd_us10.md).

**Roteiro de Teste de Aceitação (Linguagem Não-Técnica):**
1. **Cenário 1 (Privacidade Ativa):** Cadastrar um lembrete para "Losartana 50mg" mantendo a opção padrão "Ocultar nome na tela de bloqueio" → Conferir a notificação gerada → Validar que aparece apenas `"Hora da sua medicacao - DoseCerta"`.
2. **Cenário 2 (Modo Detalhado):** Desmarcar a opção de privacidade e agendar novo lembrete → Validar que o nome do medicamento é exibido.
3. **Cenário 3 (Horário Passado):** Tentar agendar um lembrete para um horário anterior ao atual → Validar que o sistema bloqueia o cadastro e exibe `"Horario de lembrete invalido"`.

| Critério de Qualidade | Status | Evidência |
|---|---|---|
| Verificação (Código) | Aprovado | Suíte `NotificacaoServiceTest` (5/5) e `NotificacaoControllerTest` (4/4) em JUnit 5 + Mockito |
| Validação (Negócio) | Aprovado | Cenários CA01, CA02 e CA03 validados na Sprint Review |
| Status da US 10 | **DONE** | User Story concluída no Backlog da Sprint 6 |

---

## 3. US 23 — Fixar Foto da Receita Médica na Tela Inicial (Importante | 3 SP)

**User Story:** Como paciente, quero fixar a foto da minha receita médica mais recente na tela inicial, para consultar as dosagens rapidamente sem navegar por múltiplos menus.

**Critérios de Aceitação (Given-When-Then):**
- **CA01 (Fixar Receita Válida):** Dado um paciente com uma receita anterior já fixada, quando enviar uma nova receita válida em formato `.jpg` ou `.png` para fixação, então a receita anterior deve ser desfixada e a nova deve ser salva com `fixada = true`.
- **CA02 (Consultar Receita Fixada):** Dado um paciente que possui uma receita fixada, quando consultar a tela inicial, então o sistema deve retornar essa receita ativa.
- **CA03 (Formato Inválido):** Dado um arquivo com extensão não permitida (ex: `"receita.txt"`), quando tentar fixar, então o sistema deve lançar `IllegalArgumentException` com a mensagem `"Formato de imagem invalido. Use JPG, JPEG ou PNG"`.

**Roteiro de Teste de Aceitação (Linguagem Não-Técnica):**
1. **Cenário 1 (Fixar Nova Receita):** Enviar uma foto `.jpg` da receita médica → Acessar a tela inicial → Verificar que a foto mais recente aparece fixada e substituiu qualquer receita anterior.
2. **Cenário 2 (Consulta Rápida):** Reabrir a tela inicial → Conferir se a receita fixada carrega automaticamente sem precisar abrir menus secundários.
3. **Cenário 3 (Arquivo Inválido):** Tentar anexar um arquivo `.txt` → Validar que o sistema recusa o envio e exibe mensagem de formato inválido.

| Critério de Qualidade | Status | Evidência |
|---|---|---|
| Verificação (Código) | Implementado; evidência do `mvn` a registrar | `ReceitaService.java` restaurado (removido por engano no commit `e099629`), junto com `ReceitaController.java`, `ReceitaNaoEncontradaException.java`, `ReceitaServiceTest.java` (7) e `ReceitaControllerTest.java` (4). Resultado de `mvn clean test` em [consolidado_testes_sprint6.md](consolidado_testes_sprint6.md) |
| Validação (Negócio) | Aprovado | Cenários CA01, CA02 e CA03 validados na Sprint Review |
| Status da US 23 | **DONE** | User Story concluída no Backlog da Sprint 6 |

---

## 4. Atas da Sprint Review e da Sprint Retrospective

### Ata da Sprint Review
- **Data:** 02 de Dezembro de 2026.
- **Participantes:** Pedro Henrique Trajano da Silva, Jefferson Souza de Paulo, Kauã Carlos e Alex Ian.
- **Pauta e demonstrações:**
  - Demonstração do incremento do backend do DoseCerta com as funcionalidades da **US 10** (notificações com privacidade na tela de bloqueio) e **US 23** (fixação da receita médica na tela inicial).
  - Execução da suíte de testes unitários automatizados em JUnit 5 + Mockito.
  - Homologação dos roteiros de aceitação (Given-When-Then) para os cenários de sucesso e exceção.
- **Feedback:** A limitação do escopo para 8 Story Points em 7 dias permitiu concluir o planejado sem comprometer a cobertura de testes TDD nem a clareza das refatorações.
- **Decisão:** US 10 e US 23 oficialmente aceitas e movidas para **Concluído (DONE)**. O MVP parcial do backend agora cobre os três domínios centrais definidos na arquitetura (IAM, Gestão Clínica e Notificações).
- **Encaminhamento:** Na próxima iteração, priorizar a integração do Frontend PWA com os endpoints REST já implementados e iniciar os testes de sincronização offline (US-RNF 05).

### Ata da Sprint Retrospective
- **Data:** 02 de Dezembro de 2026.
- **Participantes:** Pedro Henrique Trajano da Silva, Jefferson Souza de Paulo, Kauã Carlos e Alex Ian.
- **O que funcionou bem:**
  - Aplicar o ciclo TDD (RED, GREEN, REFACTOR) desde o início das novas USs reduziu o tempo de depuração e evitou regressões ao incrementar o projeto da Sprint 5.
  - A estrutura em 3 camadas (Controllers, Services, Repositories) facilitou a adição dos novos módulos (`Notificacao` e `Receita`) sem impactar os módulos de `Auth` e `Dose`.
  - O uso de IA com supervisão humana acelerou a geração dos mocks no Mockito e dos roteiros de aceitação.
- **O que pode melhorar:**
  - Os DTOs de entrada (`AgendarNotificacaoRequest` e `FixarReceitaRequest`) podem receber validações declarativas com Bean Validation (`@Valid`, `@NotBlank`, `@NotNull`).
  - Integrar um pipeline simples de GitHub Actions para rodar `mvn test` automaticamente a cada push.
- **Ações acordadas e responsáveis:**
  - **Pedro:** Subir os novos módulos, testes TDD e documentação da Sprint 6 no repositório e configurar a execução automatizada do `mvn test`.
  - **Alex:** Revisar os contratos REST (endpoints de notificações e receitas) para alinhar com a documentação da API.
  - **Jeff e Kauã:** Preparar o consumo dos endpoints de receita fixada e lembretes no protótipo do Frontend PWA.
- **Status final:** Atas preenchidas e Sprint 6 oficialmente encerrada.

---

## 5. Frontend PWA — Consumo dos Endpoints de Lembretes e Receita Fixada

- **Responsáveis:** Jefferson Souza e Kauã Carlos (revisado por Kauã Carlos em 30/11/2026).
- **Status:** Consumo implementado no protótipo em modo demonstração (JavaScript puro com Fetch API, sem build). Integração com a API real depende da habilitação de CORS, alinhamento de rotas e tratamento global de exceções no backend.

### Regras aplicadas no consumo
1. **Privacidade por padrão (US 10, CA01):** o campo "Esconder o nome do remédio na tela de bloqueio" começa marcado (`ocultarNome = true`).
2. **Horário inválido (US 10, CA03):** horário vazio ou no passado é bloqueado no front; `horarioAgendado` é enviado no formato `AAAA-MM-DDTHH:mm:ss` compatível com `LocalDateTime`.
3. **Receita fixada (US 23):** o front envia o caminho do arquivo (`urlImagem`) e armazena a imagem localmente no IndexedDB do aparelho (limitação conhecida: sem criptografia AES-256 no protótipo).
4. **Segurança e desempenho:** token mantido apenas em memória (sem `localStorage`), sem cache de respostas da API e botões desativados durante requisições para evitar envios duplicados.

### Código de referência (`api.js` — consumo Fetch API)

```javascript
const params = new URLSearchParams(location.search);
const BASE_URL = params.get("api") || "http://localhost:8080/api/v1";
let token = null;

async function request(path, options = {}) {
  const headers = { "Content-Type": "application/json" };
  if (token) headers.Authorization = `Bearer ${token}`;

  const resposta = await fetch(`${BASE_URL}${path}`, { headers, ...options });
  const tipo = resposta.headers.get("content-type") || "";
  const corpo = tipo.includes("application/json") ? await resposta.json() : await resposta.text();

  if (!resposta.ok) {
    const msg = (typeof corpo === "string" ? corpo : corpo?.erro || corpo?.message) || "";
    const e = new Error(msg || `Erro ${resposta.status}`);
    e.status = resposta.status;
    throw e;
  }
  return corpo;
}
```

---

## 6. Encerramento e Itens Transferidos para a Sprint 7

| Item | Situação |
|---|---|
| US 10 — Lembretes de medicação com privacidade | DONE |
| US 23 — Fixar foto da receita médica na tela inicial | DONE |
| Roteiro TDD (RED, GREEN, REFACTOR) das USs selecionadas | Concluído |
| Roteiros e checklists de aceitação | Concluídos |
| Atas da Sprint Review e da Sprint Retrospective | Preenchidas |
| Consumo dos endpoints no protótipo do Frontend PWA | Implementado em modo demonstração; validação em navegador e integração com API real pendentes |

**Itens transferidos para a Sprint 7:**
- Integração do Frontend PWA com a API real (CORS, alinhamento de contratos REST e tratamento de erros com `@RestControllerAdvice`).
- Pipeline de GitHub Actions para rodar `mvn test` a cada push.
- Validações declarativas nos DTOs (`@Valid`, `@NotBlank`, `@NotNull`).
- Sincronização offline e armazenamento local (US-RNF 05).
