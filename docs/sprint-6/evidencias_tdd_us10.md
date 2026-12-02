# Evidências TDD (RED / GREEN / REFACTOR) — US 10

**User Story:** US 10 — Lembretes de medicacao com Privacidade (LGPD) (5 SP)  
**Responsável pela implementação e evidências:** Alex  
**Arquivos envolvidos:**
- `src/main/java/com/dosecerta/api/services/NotificacaoService.java`
- `src/main/java/com/dosecerta/api/controllers/NotificacaoController.java`
- `src/test/java/com/dosecerta/api/services/NotificacaoServiceTest.java`
- `src/test/java/com/dosecerta/api/controllers/NotificacaoControllerTest.java`

---

## 1. Ciclo 1 — `NotificacaoService` (CA01, CA02, CA03)

### 1.1 Fase RED (testes criados por Pedro)
Comando executado antes da implementação de `NotificacaoService`:
```bash
mvn -o test -Dtest=NotificacaoServiceTest
```
Resultado real obtido:
- `agendarLembrete_ocultarNomeTrue_deveMostrarMensagemGenerica` — **ERROR** (`UnsupportedOperationException: Não implementado`)
- `agendarLembrete_ocultarNomeFalse_deveMostrarMensagemComMedicamento` — **ERROR** (`UnsupportedOperationException: Não implementado`)
- `agendarLembrete_horarioPassado_deveLancarExcecaoSemSalvar` — **FAILURE** (`expected: <java.lang.IllegalArgumentException> but was: <java.lang.UnsupportedOperationException>`)
- **Resumo:** `Tests run: 3, Failures: 1, Errors: 2, Skipped: 0` (`BUILD FAILURE`)

### 1.2 Fase GREEN
Implementação mínima em `NotificacaoService.agendarLembrete(...)`:
- Validação de `horarioAgendado == null || !horarioAgendado.isAfter(LocalDateTime.now())` lançando `IllegalArgumentException("Horario de lembrete invalido")`.
- Definição de `mensagemTelaBloqueio`: `"Hora da sua medicacao - DoseCerta"` quando `ocultarNome == true`, ou `"Hora de tomar: " + nomeMedicamento` quando `ocultarNome == false`.
- Persistência via `notificacaoRepository.save(notificacao)` e anotação `@Service`.

Comando executado:
```bash
mvn -o test -Dtest=NotificacaoServiceTest
```
Resultado real obtido:
- **Resumo:** `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)

### 1.3 Fase REFACTOR
Refatoração aplicada em `NotificacaoService` mantendo os testes verdes:
- Extração de constantes: `MENSAGEM_PRIVACIDADE` e `PREFIXO_MENSAGEM_PUBLICA`.
- Decomposição por Responsabilidade Única (SRP) em métodos privados: `validarHorarioAgendamento`, `gerarMensagemTelaBloqueio` e `construirNotificacao`.

Resultado real após refatoração (`mvn -o test -Dtest=NotificacaoServiceTest`):
- **Resumo:** `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)

---

## 2. Ciclo 2 — Casos de Borda de `NotificacaoService`

### 2.1 Fase RED
Adicionados em `NotificacaoServiceTest`:
- `agendarLembrete_horarioNulo_deveLancarExcecaoSemSalvar`
- `agendarLembrete_ocultarNomeFalseENomeMedicamentoVazio_deveLancarExcecaoSemSalvar`

Comando executado antes da validação de nome do medicamento:
```bash
mvn -o test -Dtest=NotificacaoServiceTest
```
Resultado real obtido:
- `agendarLembrete_ocultarNomeFalseENomeMedicamentoVazio_deveLancarExcecaoSemSalvar` — **FAILURE** (`Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.`)
- **Resumo:** `Tests run: 5, Failures: 1, Errors: 0, Skipped: 0` (`BUILD FAILURE`)

### 2.2 Fase GREEN / REFACTOR
Adicionado o método privado `validarNomeMedicamento(String nomeMedicamento, boolean ocultarNome)` em `NotificacaoService`, lançando `IllegalArgumentException("Nome do medicamento obrigatorio")` quando `!ocultarNome` e `nomeMedicamento` é nulo ou em branco.

Resultado real obtido (`mvn -o test -Dtest=NotificacaoServiceTest`):
- **Resumo:** `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)

---

## 3. Ciclo 3 — `NotificacaoController` (`POST /api/v1/notificacoes`)

### 3.1 Fase RED
Criado `NotificacaoControllerTest` com `@WebMvcTest(NotificacaoController.class)` antes da criação do controller.

Comando executado:
```bash
mvn -o test -Dtest=NotificacaoControllerTest
```
Resultado real obtido:
- Erro de compilação (`COMPILATION ERROR`): `cannot find symbol: class NotificacaoController` (`BUILD FAILURE`).

### 3.2 Fase GREEN / REFACTOR
Criado `NotificacaoController` (`@RestController`, `@RequestMapping("/api/v1/notificacoes")`, `@PostMapping`) recebendo `AgendarNotificacaoRequest`, retornando `201 Created` com a `NotificacaoEntity` salva e `400 Bad Request` com `{"erro": ...}` quando `IllegalArgumentException` é lançada.  
No `NotificacaoControllerTest`, foram cobertos 4 cenários:
1. `agendar_requisicaoValidaComPrivacidade_deveRetornar201EMensagemGenerica`
2. `agendar_requisicaoValidaSemPrivacidade_deveRetornar201EMensagemComMedicamento`
3. `agendar_horarioInvalido_deveRetornar400ComMensagemErro`
4. `agendar_nomeMedicamentoVazioSemPrivacidade_deveRetornar400ComMensagemErro`

---

## 4. Execução Final dos Testes da Frente do Alex (+ Sprint 5)

Comando executado após a última alteração:
```bash
mvn -o test -Dtest=AuthServiceTest,DoseServiceTest,NotificacaoServiceTest,NotificacaoControllerTest
```
Resultado real observado:
- `NotificacaoControllerTest`: `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`
- `AuthServiceTest`: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`
- `DoseServiceTest`: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`
- `NotificacaoServiceTest`: `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`
- **Total:** `Tests run: 15, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)

> *Nota:* Os 3 testes de `ReceitaServiceTest` (US 23, atribuídos a Jefferson) permanecem na fase RED original, pois não fazem parte da frente do Alex.
