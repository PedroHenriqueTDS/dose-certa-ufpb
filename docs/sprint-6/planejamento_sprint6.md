# Planejamento da Sprint 6 — Projeto DoseCerta

**Projeto:** DoseCerta - Backend API (UFPB Campus IV)  
**Sprint:** 6 (duração de 7 dias)  
**Responsável pelo documento:** Alex  
**Equipe:** Pedro, Alex, Jefferson e Kauã  

---

## 1. Diagnóstico Inicial do Repositório

### 1.1 Base já entregue na Sprint 5 (Pedro)
- Arquitetura em 3 camadas em Spring Boot 3.3.0 / Java 17 (`controllers`, `services`, `repositories`, `models`, `security`).
- **US 22 (Autenticação via PIN — 5 SP):** `LoginRequest`, `TokenProvider`, `UsuarioRepository`, `AuthService`, `AuthController` (`POST /api/v1/auth/login`) e `AuthServiceTest` (3/3 testes unitários aprovados).
- **US 21 (Marcar dose como Concluída/Adiada — 8 SP):** `StatusDose`, `DoseEntity`, `DoseRepository`, `DoseService`, `DoseController` (`PATCH /api/v1/doses/{id}/concluir` e `/adiar`) e `DoseServiceTest` (3/3 testes unitários aprovados).
- **Observação técnica:** `AuthService` e `DoseService` não possuem `@Service`, `UsuarioRepository` estende `Repository<Object, Long>` e não há bean concreto para `TokenProvider`, o que impede a subida de um contexto completo `@SpringBootTest` sem ajuste dessa camada da Sprint 5, embora não bloqueie testes unitários nem slices `@WebMvcTest`/`@DataJpaTest` da Sprint 6.

### 1.2 Trabalho da Sprint 6 já concluído por Pedro (~50% da Sprint)
Nos commits `8dfa1d9` a `adca24c`, Pedro entregou:
- **Entidades JPA:** `NotificacaoEntity` (`notificacoes`) e `ReceitaEntity` (`receitas`).
- **Repositórios Spring Data JPA:** `NotificacaoRepository` e `ReceitaRepository` (com `findByPacienteIdAndFixadaTrue`).
- **DTOs de entrada:** `AgendarNotificacaoRequest` e `FixarReceitaRequest`.
- **Esqueletos de serviço:** `NotificacaoService` e `ReceitaService` (lançando `UnsupportedOperationException("Não implementado")`).
- **Testes unitários na fase RED:** `NotificacaoServiceTest` (3 casos) e `ReceitaServiceTest` (3 casos).

---

## 2. Seleção das User Stories da Sprint 6

Com base no backlog atualizado registrado no `README.md`:

| ID | User Story | Prioridade | Story Points | Status | Decisão na Sprint 6 |
|---|---|---|---|---|---|
| **US 10** | Lembretes de medicacao com Privacidade (LGPD) | Essencial | 5 SP | Iniciada por Pedro (RED) | **Selecionada** |
| **US 23** | Fixar foto da receita medica ativa na tela inicial | Importante | 3 SP | Iniciada por Pedro (RED) | **Selecionada** |
| **US-RNF 05** | Sincronizacao offline e armazenamento local (PWA) | Desejavel/Importante | 13 SP | Backlog | **Fora da Sprint** (excede a capacidade de 7 dias e pertence à camada PWA/frontend) |

- **Total selecionado:** 8 SP (com ~50% já entregue por Pedro na fase estrutural e testes RED).

### Critérios de Aceitação Reais (codificados nos testes RED)

**US 10 — Lembretes de medicacao com Privacidade (LGPD):**
- **CA01 (`ocultarNome = true`):** deve gerar a mensagem genérica `"Hora da sua medicacao - DoseCerta"` sem conter o nome do medicamento e chamar `notificacaoRepository.save` 1 vez.
- **CA02 (`ocultarNome = false`):** deve gerar a mensagem `"Hora de tomar: <nomeMedicamento>"` e chamar `notificacaoRepository.save` 1 vez.
- **CA03 (horário no passado):** deve lançar `IllegalArgumentException("Horario de lembrete invalido")` e nunca chamar `notificacaoRepository.save`.

**US 23 — Fixar foto da receita medica ativa na tela inicial:**
- **CA01 (fixar nova receita com antiga ativa):** deve desativar a receita antiga (`fixada = false`, 1º `save`) e ativar a nova (`fixada = true`, 2º `save`).
- **CA02 (obter receita fixada):** deve retornar a receita com `fixada = true` e `urlImagem` correspondente.
- **CA03 (extensão inválida):** para extensões não permitidas (ex.: `.txt`), deve lançar `IllegalArgumentException("Formato de imagem invalido. Use JPG ou PNG")` sem interagir com `receitaRepository`.

---

## 3. Divisão Individual das Atividades (1 Responsável por Tarefa)

> **Pedro:** listado exclusivamente com as entregas já concluídas (seção 1.2), sem novas tarefas atribuídas.

### Alex *(US 10 + Planejamento e Seleção de US)*
- **Desenvolvimento:** implementar `NotificacaoService.agendarLembrete` (GREEN e REFACTOR com `@Service`) e criar `NotificacaoController` (`POST /api/v1/notificacoes` com `AgendarNotificacaoRequest`, retornando `201` e `400`).
- **Testes (TDD):** validar `NotificacaoServiceTest` (RED → GREEN → REFACTOR), adicionar testes de borda do serviço e criar `NotificacaoControllerTest` (`@WebMvcTest` / `MockMvc`).
- **Documentação (`docs/sprint-6/`):** elaborar este documento de planejamento/seleção/divisão e o registro de evidências TDD da US 10.

### Jefferson *(US 23 + Roteiros de Aceitação e DoD)*
- **Desenvolvimento:** implementar `ReceitaService.fixarReceita` e `ReceitaService.obterReceitaFixada` (GREEN e REFACTOR com `@Service`) e criar `ReceitaController` (`POST /api/v1/receitas/fixar` e `GET /api/v1/receitas/paciente/{pacienteId}/fixada`).
- **Testes (TDD):** validar `ReceitaServiceTest` (RED → GREEN → REFACTOR), adicionar testes de borda do serviço e criar `ReceitaControllerTest` (`@WebMvcTest` / `MockMvc`).
- **Documentação (`docs/sprint-6/`):** elaborar os roteiros de testes de aceitação (US 10 e US 23), os checklists Definition of Done (DoD) e as evidências TDD da US 23.

### Kauã *(Persistência H2, Consolidação Técnica, README e Atas)*
- **Desenvolvimento e Verificação:** validar o mapeamento JPA real de `NotificacaoEntity` e `ReceitaEntity` e a consulta `findByPacienteIdAndFixadaTrue` em H2, e atualizar o `README.md` com o backlog da Sprint 6, novos endpoints e contagem de testes.
- **Testes:** criar `NotificacaoRepositoryTest` e `ReceitaRepositoryTest` (`@DataJpaTest` com H2) e executar a suíte completa (`mvn clean test`) ao final das implementações.
- **Documentação (`docs/sprint-6/`):** consolidar o documento de testes unitários, implementações e evidências gerais RED/GREEN/REFACTOR, além de preparar as atas estruturadas de Sprint Review e Sprint Retrospective (sem registrar reuniões que ainda não ocorreram).

---

## 4. Riscos e Dependências
1. **Independência inicial:** Alex (US 10), Jefferson (US 23) e Kauã (`@DataJpaTest` nas entidades/repositórios já existentes) atuam sem bloqueios mútuos; apenas a consolidação final e atualização do `README.md` por Kauã aguardam o término dos controllers.
2. **Isolamento de testes Web/JPA:** uso de `@WebMvcTest` e `@DataJpaTest` evita dependência do contexto completo da Sprint 5 (`UsuarioRepository` e `TokenProvider`).
3. **Contrato da US 23:** `FixarReceitaRequest` recebe `String urlImagem`, sem upload multipart de arquivo físico.
