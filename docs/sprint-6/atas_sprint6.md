# Atas Estruturadas — Sprint 6 (Review e Retrospective)

**Responsável pelo documento:** Kauã  
**Equipe:** Pedro Henrique Trajano da Silva, Jefferson Souza de Paulo, Kauã Carlos e Alex Ian

> **Como usar:** este arquivo é o **modelo estruturado** das duas cerimônias. A pauta é a planejada; os campos `[PREENCHER NA REUNIÃO]` só devem ser completados com o que **realmente** for dito e decidido, depois que a reunião acontecer. Nenhum resultado, decisão ou feedback está registrado aqui como ocorrido.

---

## Ata da Sprint Review

- **Data e horário:** `[PREENCHER NA REUNIÃO]`
- **Local / meio:** `[PREENCHER NA REUNIÃO]`
- **Participantes:**
  - [ ] Pedro Henrique Trajano da Silva
  - [ ] Jefferson Souza de Paulo
  - [ ] Kauã Carlos
  - [ ] Alex Ian
- **Objetivo da Sprint:** entregar o incremento do MVP com a **US 10** (lembretes com privacidade) e a **US 23** (receita fixada na tela inicial), dentro da capacidade de 8 Story Points em 7 dias.

### Pauta planejada

| # | Item | Responsável pela demonstração | Observações registradas na reunião |
|---|---|---|---|
| 1 | Seleção do backlog e capacidade (8 SP) | Alex | `[PREENCHER NA REUNIÃO]` |
| 2 | Demonstração da US 10: `POST /api/v1/notificacoes` com e sem privacidade | Alex | `[PREENCHER NA REUNIÃO]` |
| 3 | Demonstração da US 23: fixar e consultar receita | Jefferson | `[PREENCHER NA REUNIÃO]` |
| 4 | Persistência: mapeamento JPA e consulta `findByPacienteIdAndFixadaTrue` em H2 | Kauã | `[PREENCHER NA REUNIÃO]` |
| 5 | Execução de `mvn clean test` (39 testes esperados) | Kauã | Resultado: `[PREENCHER NA REUNIÃO]` |
| 6 | Roteiros de aceitação (CA01, CA02 e CA03 de cada US) | Jefferson | `[PREENCHER NA REUNIÃO]` |
| 7 | Protótipo de consumo dos endpoints no Frontend PWA | Jeff e Kauã | `[PREENCHER NA REUNIÃO]` |

### Itens a verificar antes da demonstração

- [ ] `ReceitaService.java` restaurado e `mvn clean test` sem erro de compilação.
- [ ] Rotas documentadas iguais às rotas implementadas nos controllers.
- [ ] Evidências da US 23 anexadas em `docs/sprint-6/`.

### Resultado da revisão

| User Story | Aceita? | Justificativa |
|---|---|---|
| US 10 | `[ ] Sim  [ ] Não  [ ] Parcial` | `[PREENCHER NA REUNIÃO]` |
| US 23 | `[ ] Sim  [ ] Não  [ ] Parcial` | `[PREENCHER NA REUNIÃO]` |

- **Feedback recebido:** `[PREENCHER NA REUNIÃO]`
- **Decisões:** `[PREENCHER NA REUNIÃO]`
- **Encaminhamentos para a Sprint 7:** `[PREENCHER NA REUNIÃO]`

---

## Ata da Sprint Retrospective

- **Data e horário:** `[PREENCHER NA REUNIÃO]`
- **Participantes:**
  - [ ] Pedro Henrique Trajano da Silva
  - [ ] Jefferson Souza de Paulo
  - [ ] Kauã Carlos
  - [ ] Alex Ian

### O que funcionou bem

`[PREENCHER NA REUNIÃO]`

### O que pode melhorar

`[PREENCHER NA REUNIÃO]`

### Pontos levantados durante o desenvolvimento (candidatos à discussão, ainda não deliberados)

- Divisão do trabalho em um planejamento com um responsável por tarefa.
- Remoção do `ReceitaService.java` no commit `e099629`, que impede a compilação.
- `UsuarioRepository` e `TokenProvider` da Sprint 5 impedem a subida do contexto completo.
- Divergência entre rotas documentadas e rotas implementadas.
- Uso de Bean Validation nos DTOs e pipeline de `mvn test` automatizado (GitHub Actions).

### Ações acordadas

| Ação | Responsável | Prazo |
|---|---|---|
| `[PREENCHER NA REUNIÃO]` | `[PREENCHER NA REUNIÃO]` | `[PREENCHER NA REUNIÃO]` |
| `[PREENCHER NA REUNIÃO]` | `[PREENCHER NA REUNIÃO]` | `[PREENCHER NA REUNIÃO]` |

### Encerramento

- **Status final:** `[PREENCHER NA REUNIÃO]`
