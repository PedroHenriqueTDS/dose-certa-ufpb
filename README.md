# DoseCerta — UFPB Campus IV

Plataforma web responsiva de apoio à rotina de medicação, desenvolvida como projeto acadêmico da disciplina de Engenharia de Software na Universidade Federal da Paraíba (UFPB — Campus IV / BSI).

O DoseCerta auxilia pacientes na organização de horários, registro de doses (concluídas ou adiadas), lembretes com privacidade na tela de bloqueio e consulta rápida a receitas médicas fixadas — **sem substituir orientação médica, realizar diagnósticos ou alterar prescrições**.

---

## Equipe

| Membro | Foco / Domínio | E-mail |
|---|---|---|
| Jefferson Souza de Paulo | Dados & LGPD | jefferson.paulo@dcx.ufpb.br |
| Alex Ian Da Silva | Alertas & Limites | alex.silva@dcx.ufpb.br |
| Kauã Carlos Adriano Felix da Silva | Acessibilidade | kaua.silva@dcx.ufpb.br |
| Pedro Henrique Trajano da Silva | Receitas & Ética | pedro.trajano@dcx.ufpb.br |

---

## Localização dos Artefatos do Projeto

Todos os artefatos produzidos ao longo do projeto estão centralizados em [`docs/`](docs/README.md) e vinculados abaixo com suas referências originais no Notion.

### Documentação, Apresentação e Arquitetura

| Artefato | Local no Repositório | Arquivo Original |
|---|---|---|
| Índice Geral da Documentação | [docs/README.md](docs/README.md) | — |
| Documento de Visão do Produto | [docs/visao-do-produto.md](docs/visao-do-produto.md) | [Documento_de_Visao_do_Produto.pdf](docs/artefatos/Documento_de_Visao_do_Produto.pdf) |
| Apresentação / Pitch Detalhado | [docs/pitch-dosecerta.md](docs/pitch-dosecerta.md) | [Pitch_DoseCerta_Detalhado.pptx](docs/artefatos/Pitch_DoseCerta_Detalhado.pptx) |
| Apresentação / Defesa Técnica | [docs/defesa-tecnica-dosecerta.md](docs/defesa-tecnica-dosecerta.md) | [Defesa_Tecnica_DoseCerta.pptx](docs/artefatos/Defesa_Tecnica_DoseCerta.pptx) |
| Arquitetura do Sistema (UML) | [docs/arquitetura/README.md](docs/arquitetura/README.md) | [diagrama-arquitetura.png](docs/arquitetura/diagrama-arquitetura.png) |
| Cartão da Persona (Maria das Dores) | [docs/sprint-1/README.md](docs/sprint-1/README.md#6-template-e-cart%C3%A3o-da-persona) | [persona_maria_das_dores.png](docs/artefatos/persona_maria_das_dores.png) |

### Sprints e Backlog (Repositório + Notion)

| Artefato / Sprint | Local no Repositório | Link no Notion |
|---|---|---|
| **Backlog de User Stories Éticas (Sprint 1)** | [docs/sprint-1/backlog-etico.md](docs/sprint-1/backlog-etico.md) | [Abrir no Notion](https://app.notion.com/p/3f13e3d0687081eb85ccd86a07851650?v=3f13e3d0687081eea919000cbf98dfd3) |
| **Sprint 1** | [docs/sprint-1/README.md](docs/sprint-1/README.md) | [Abrir no Notion](https://app.notion.com/p/Sprint-1-DoseCerta-3bf3e3d068708025810ec3d8d0c4993e) |
| **Sprint 2** (+ protótipos em [prototipos/](docs/sprint-2/prototipos/)) | [docs/sprint-2/README.md](docs/sprint-2/README.md) | [Abrir no Notion](https://app.notion.com/p/Sprint-2-DoseCerta-03692abfa40049c3ab89f9fb3ac8e6bc) |
| **Sprint 3** | [docs/sprint-3/README.md](docs/sprint-3/README.md) | [Abrir no Notion](https://app.notion.com/p/Sprint-3-DoseCerta-398331c649b84561b3e5c5e88bef430c) |
| **Sprint 4** | [docs/sprint-4/README.md](docs/sprint-4/README.md) | [Abrir no Notion](https://app.notion.com/p/Sprint-4-Arquitetura-do-Sistema-e6b3e3d068708279a4fa81a0ffc5e860) |
| **Sprint 5** (+ [V&V / Aceitação](docs/validacao_aceitacao_sprint5.md)) | [docs/sprint-5/README.md](docs/sprint-5/README.md) | [Abrir no Notion](https://app.notion.com/p/Sprint-5-41b3e3d068708031927dfc7aa2507932) |
| **Sprint 6** (+ [Planejamento](docs/sprint-6/planejamento_sprint6.md) · [TDD US 10](docs/sprint-6/evidencias_tdd_us10.md)) | [docs/sprint-6/README.md](docs/sprint-6/README.md) | [Abrir no Notion](https://app.notion.com/p/Sprint-6-4233e3d0687080d38ea8d9306310397e) |

---

## Arquitetura do Backend

O backend utiliza o padrão **Monólito Modular em 3 Camadas** em Java 17 com Spring Boot 3.3.0 (`com.dosecerta.api`):

```
src/
├── main/java/com/dosecerta/api/
│   ├── controllers/     # Endpoints REST e DTOs de entrada
│   ├── services/        # Regras de negócio
│   ├── repositories/    # Persistência Spring Data JPA (PostgreSQL / H2)
│   ├── models/          # Entidades JPA e enums de domínio
│   └── security/        # Contratos de segurança (TokenProvider)
└── test/java/com/dosecerta/api/
    ├── controllers/     # Testes WebMvcTest / MockMvc
    └── services/        # Testes unitários TDD (JUnit 5 + Mockito)
```

### Principais Endpoints da API

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Autenticação simplificada via PIN |
| `PATCH` | `/api/v1/doses/{id}/concluir` | Registrar dose como concluída |
| `PATCH` | `/api/v1/doses/{id}/adiar` | Adiar dose em 15 minutos |
| `POST` | `/api/v1/notificacoes` | Agendar lembrete com privacidade |
| `POST` | `/api/v1/receitas/fixar` | Fixar receita médica na tela inicial |
| `GET` | `/api/v1/receitas/paciente/{pacienteId}/fixada` | Consultar receita fixada ativa |

---

## Como Executar os Testes

Pré-requisitos: **JDK 17+** e **Maven 3.8+**.

```bash
mvn clean test
```
