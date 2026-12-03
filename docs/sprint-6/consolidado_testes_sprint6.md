# Consolidado de Testes, Implementações e Evidências — Sprint 6

**Projeto:** DoseCerta - Backend API (UFPB Campus IV)  
**Sprint:** 6 (25/11/2026 a 02/12/2026) — US 10 e US 23  
**Responsável pelo documento:** Kauã  
**Fontes:** histórico do repositório (`git log`), [planejamento_sprint6.md](planejamento_sprint6.md) e [evidencias_tdd_us10.md](evidencias_tdd_us10.md)

> **Convenção deste documento:** resultados marcados como "obtido" vêm de execuções registradas pela equipe. Campos `[PREENCHER]` devem receber a saída real de `mvn` na máquina de quem executar, para não registrar resultado que não foi observado.

---

## 1. Visão geral da suíte de testes

Contagem por métodos `@Test` no código.

| Classe de teste | Tipo | US | Testes | Origem |
|---|---|---|---|---|
| `AuthServiceTest` | Unitário (JUnit 5 + Mockito) | US 22 | 3 | Sprint 5 (Pedro) |
| `DoseServiceTest` | Unitário (JUnit 5 + Mockito) | US 21 | 3 | Sprint 5 (Pedro) |
| `NotificacaoServiceTest` | Unitário (JUnit 5 + Mockito) | US 10 | 5 | RED: Pedro · bordas: Alex |
| `NotificacaoControllerTest` | `@WebMvcTest` / MockMvc | US 10 | 4 | Alex |
| `ReceitaServiceTest` | Unitário (JUnit 5 + Mockito) | US 23 | 7 | RED: Pedro · ampliado: Jefferson |
| `ReceitaControllerTest` | `@WebMvcTest` / MockMvc | US 23 | 4 | Jefferson |
| `NotificacaoRepositoryTest` | `@DataJpaTest` (H2) | US 10 | 5 | Kauã |
| `ReceitaRepositoryTest` | `@DataJpaTest` (H2) | US 23 | 8 | Kauã |
| **Total** | | | **39** | 6 da Sprint 5 + 33 da Sprint 6 |

---

## 2. Implementações da Sprint 6

| Artefato | US | Autor (commit) |
|---|---|---|
| `NotificacaoEntity`, `ReceitaEntity`, `NotificacaoRepository`, `ReceitaRepository` (com `findByPacienteIdAndFixadaTrue`), DTOs `AgendarNotificacaoRequest` e `FixarReceitaRequest`, esqueletos de serviço | US 10 e US 23 | Pedro (`3a23a81` a `c7b1321`, 25/11) |
| Testes RED de `NotificacaoServiceTest` e `ReceitaServiceTest` | US 10 e US 23 | Pedro (`adca24c`, 25/11) |
| `NotificacaoService` (GREEN + REFACTOR, `@Service`) e testes de borda | US 10 | Alex (`8803dff`, `8e0f45a`) |
| `NotificacaoController` (`POST /api/v1/notificacoes`) e `NotificacaoControllerTest` | US 10 | Alex (`1be8235`, `adef3f1`) |
| `ReceitaController` (`POST /api/v1/receitas/fixar`, `GET /api/v1/receitas/paciente/{pacienteId}/fixada`), `ReceitaNaoEncontradaException` e testes | US 23 | Jefferson (`e099629`) |
| `RepositoryTestConfig`, `NotificacaoRepositoryTest`, `ReceitaRepositoryTest` | US 10 e US 23 | Kauã |

---

## 3. Evidências RED / GREEN / REFACTOR

### 3.1. US 10 — Lembretes com privacidade (resultados obtidos, conforme `evidencias_tdd_us10.md`)

| Ciclo | Fase | Comando | Resultado obtido |
|---|---|---|---|
| 1 — `NotificacaoService` (CA01, CA02, CA03) | RED | `mvn -o test -Dtest=NotificacaoServiceTest` | 3 testes: 1 falha e 2 erros (`UnsupportedOperationException`) — `BUILD FAILURE` |
| 1 | GREEN | idem | 3 testes, 0 falhas, 0 erros — `BUILD SUCCESS` |
| 1 | REFACTOR (constantes e métodos privados por responsabilidade) | idem | 3 testes, 0 falhas, 0 erros — `BUILD SUCCESS` |
| 2 — casos de borda do serviço | RED | idem | 5 testes, 1 falha (nome do medicamento vazio sem privacidade) — `BUILD FAILURE` |
| 2 | GREEN / REFACTOR (`validarNomeMedicamento`) | idem | 5 testes, 0 falhas, 0 erros — `BUILD SUCCESS` |
| 3 — `NotificacaoController` | RED | `mvn -o test -Dtest=NotificacaoControllerTest` | erro de compilação (`NotificacaoController` inexistente) |
| 3 | GREEN / REFACTOR | idem | 4 testes cobrindo 201 e 400 |
| Execução final da frente do Alex | — | `mvn -o test -Dtest=AuthServiceTest,DoseServiceTest,NotificacaoServiceTest,NotificacaoControllerTest` | **15 testes, 0 falhas, 0 erros — `BUILD SUCCESS`** |

### 3.2. US 23 — Fixar receita na tela inicial

| Etapa | Evidência no repositório | Resultado |
|---|---|---|
| RED | `ReceitaServiceTest` (3 casos, commit `adca24c`) com esqueleto lançando `UnsupportedOperationException` | Registrado no [planejamento](planejamento_sprint6.md); saída de `mvn` não anexada |
| GREEN / REFACTOR | Commit `e099629` (Jefferson): `ReceitaController`, `ReceitaNaoEncontradaException`, `ReceitaServiceTest` ampliado para 7 casos e `ReceitaControllerTest` com 4 casos | `[PREENCHER]` saída de `mvn -Dtest=ReceitaServiceTest,ReceitaControllerTest` (`ReceitaService.java` já restaurado, ver seção 5) |
| Evidência formal (`evidencias_tdd_us23.md`) | Atribuída a Jefferson no planejamento | Pendente |

### 3.3. Persistência com H2 (Kauã)

Os testes de repositório validam o mapeamento JPA e a consulta derivada. Por serem testes de caracterização de código já existente (entidades e repositórios do Pedro), não há ciclo RED prévio: o objetivo é confirmar o comportamento real contra o banco.

| Verificação | Teste |
|---|---|
| `NotificacaoEntity` persiste e devolve `pacienteId`, `horarioAgendado`, `mensagemTelaBloqueio` e `ocultarNome` (valores `true` e `false`) | `NotificacaoRepositoryTest` (2 testes) |
| Ids gerados (IDENTITY), listagem e remoção | `NotificacaoRepositoryTest` (2 testes) |
| Tabela `notificacoes` tem exatamente as colunas `id`, `paciente_id`, `horario_agendado`, `mensagem_tela_bloqueio`, `ocultar_nome` (sem coluna própria para o nome do remédio) | `NotificacaoRepositoryTest` |
| `ReceitaEntity` persiste e devolve todos os campos; tabela `receitas` com as colunas esperadas | `ReceitaRepositoryTest` (2 testes) |
| `findByPacienteIdAndFixadaTrue`: retorna a fixada, vazio sem fixada, ignora não fixadas, isola por paciente | `ReceitaRepositoryTest` (4 testes) |
| Fluxo da US 23 CA01 na persistência: desfixar a antiga e fixar a nova deixa apenas a nova como fixada | `ReceitaRepositoryTest` |
| Risco documentado: duas receitas fixadas do mesmo paciente fazem a consulta falhar (`DataAccessException`) | `ReceitaRepositoryTest` |

Comando e resultado:

```bash
mvn test -Dtest=NotificacaoRepositoryTest,ReceitaRepositoryTest
```

- Resultado: `[PREENCHER]` (esperado: `Tests run: 13`)

---

## 4. Execução da suíte completa

```bash
mvn clean test
```

| Classe | Esperado | Obtido |
|---|---|---|
| `AuthServiceTest` | 3 | `[PREENCHER]` |
| `DoseServiceTest` | 3 | `[PREENCHER]` |
| `NotificacaoServiceTest` | 5 | `[PREENCHER]` |
| `NotificacaoControllerTest` | 4 | `[PREENCHER]` |
| `ReceitaServiceTest` | 7 | `[PREENCHER]` |
| `ReceitaControllerTest` | 4 | `[PREENCHER]` |
| `NotificacaoRepositoryTest` | 5 | `[PREENCHER]` |
| `ReceitaRepositoryTest` | 8 | `[PREENCHER]` |
| **Total** | **39** | `[PREENCHER]` — `BUILD [SUCCESS/FAILURE]` |

---

## 5. Achados e pendências técnicas

| # | Achado | Impacto | Sugestão |
|---|---|---|---|
| 1 | `ReceitaService.java` foi removido no commit `e099629`, mas `ReceitaController`, `ReceitaServiceTest` e `ReceitaControllerTest` o utilizam | Quebrava a compilação; `mvn clean test` falhava por inteiro | **Resolvido:** classe restaurada com `@Service` e commitada na Sprint 6 |
| 2 | `UsuarioRepository` estende `Repository<Object, Long>` e declara `buscarPinPorUsuarioId`, que o Spring Data não consegue derivar | Qualquer contexto que escaneie todos os repositórios falha; por isso os `@DataJpaTest` usam `RepositoryTestConfig` | Criar `UsuarioEntity` e corrigir o repositório (Sprint 7) |
| 3 | `AuthService` e `DoseService` sem `@Service` e sem implementação de `TokenProvider` | A aplicação não sobe com `@SpringBootApplication` | Anotar serviços e implementar JWT (Sprint 7) |
| 4 | Não há restrição no banco para "uma receita fixada por paciente" (`ReceitaRepositoryTest` documenta o efeito) | Dados inconsistentes derrubam `GET .../fixada` | Índice único parcial no PostgreSQL ou tratamento no serviço |
| 5 | Colunas sem `@Column(nullable = false)` (ex.: `paciente_id`, `url_imagem`) | O banco aceita registros incompletos | Avaliar restrições de nulidade |
| 6 | `pom.xml` usa Java 17; o Notion cita Java 21 | Documentação divergente | Padronizar |
| 7 | Rotas reais: `POST /api/v1/notificacoes` e `GET /api/v1/receitas/paciente/{id}/fixada`; o Notion e o protótipo do front citam `/notificacoes/agendar` e `/receitas/{id}/fixada` | O front não encontra os endpoints | Alinhar contratos (Alex) |
