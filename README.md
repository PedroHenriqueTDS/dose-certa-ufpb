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
| **Backlog Inicial do Produto (US-F01 a US-F12 + Critérios e Rastreabilidade)** | [docs/sprint-1/backlog-inicial.md](docs/sprint-1/backlog-inicial.md) | [Abrir no Notion](https://app.notion.com/p/42c3e3d0687081d58622efb97736be46) |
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
    ├── repositories/    # Testes DataJpaTest com H2 (mapeamento JPA e consultas)
    └── services/        # Testes unitários TDD (JUnit 5 + Mockito)
```

### Principais Endpoints da API

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/v1/auth/register` | Criar conta com identificador numérico, PIN e consentimento LGPD |
| `POST` | `/api/v1/auth/login` | Autenticação simplificada via PIN |
| `PATCH` | `/api/v1/auth/pin` | Alterar PIN do usuário autenticado |
| `DELETE` | `/api/v1/auth/account` | Excluir permanentemente a conta e todos os dados associados |
| `GET` | `/api/v1/doses` | Consultar doses do paciente autenticado |
| `POST` | `/api/v1/doses` | Cadastrar dose para o paciente autenticado |
| `PATCH` | `/api/v1/doses/{id}/concluir` | Registrar dose como concluída |
| `PATCH` | `/api/v1/doses/{id}/adiar` | Adiar dose em 15 minutos |
| `GET` | `/api/v1/notificacoes` | Consultar lembretes do paciente autenticado |
| `POST` | `/api/v1/notificacoes` | Agendar lembrete com privacidade |
| `DELETE` | `/api/v1/notificacoes/{id}` | Remover lembrete próprio |
| `PATCH` | `/api/v1/notificacoes/{id}/notificada` | Registrar entrega de um lembrete próprio |
| `POST` | `/api/v1/receitas/fixar` | Fixar receita via imagem multipart (JPG, JPEG ou PNG, até 5 MB) |
| `GET` | `/api/v1/receitas/paciente/{pacienteId}/fixada` | Consultar metadados da receita fixada |
| `GET` | `/api/v1/receitas/paciente/{pacienteId}/fixada/imagem` | Acessar a foto com o token do próprio paciente |

---

## Interface Web

O frontend é servido pelo Spring Boot. Após iniciar a aplicação, acesse `http://localhost:8080/`.

- A aba **Criar conta** cria um usuário com identificador numérico escolhido e PIN de 4 dígitos; o PIN é armazenado com hash.
- O token de login fica na `sessionStorage` da aba: sobrevive à atualização da página e é apagado ao sair ou fechar a aba.
- A agenda, os lembretes e as receitas usam a API; lembretes e confirmações de dose têm suporte offline limitado documentado na interface.
- A foto de receita é armazenada como dado binário no PostgreSQL, limitada a JPG, JPEG ou PNG de até 5 MB.
- O acesso à receita e à foto exige token do paciente correspondente. Os tokens expiram após 8 horas e são invalidados quando a API reinicia.
- Imagens de receitas e campos sensíveis (medicamentos e mensagens de lembrete) são cifrados em repouso com **AES-256-GCM** (`AesGcmCryptoService`) antes da gravação no banco; em produção, configure a chave de 256 bits em Base64 na variável de ambiente `APP_ENCRYPTION_KEY`.

### Publicação gratuita para demonstração

Uma opção de demonstração é publicar a aplicação Java no [Render](https://render.com/) e usar PostgreSQL no [Neon](https://neon.com/). O serviço web gratuito do Render tem 512 MB de RAM e suspende a aplicação após 15 minutos sem tráfego; a primeira abertura pode demorar cerca de um minuto. O banco Neon também tem limites no plano gratuito. Consulte os limites atuais antes da apresentação.

1. Crie um projeto PostgreSQL no Neon e copie os dados de conexão.
2. No Render, crie um Blueprint a partir deste repositório GitHub e confirme a configuração de `render.yaml`.
3. Informe a variável `DATABASE_URL` quando solicitado, usando a URL agrupada (`DATABASE_URL`) do Neon. O Spring Boot converte essa URI PostgreSQL em JDBC e extrai usuário e senha sem exibi-los nos logs.
4. Aguarde o deploy e abra o domínio `.onrender.com` gerado. A interface e a API são publicadas no mesmo domínio; não é necessário configurar CORS.

Use somente dados fictícios na demonstração. A hospedagem gratuita serve para apresentação e avaliação, não para armazenar dados reais de saúde.

### Persistência

PostgreSQL em execução (`ddl-auto=update`) e **H2 em memória** nos testes de repositório (`@DataJpaTest`).

| Entidade | Tabela | Colunas |
|---|---|---|
| `NotificacaoEntity` | `notificacoes` | `id`, `paciente_id`, `horario_agendado`, `mensagem_tela_bloqueio`, `ocultar_nome`, `nome_medicamento`, `notificada` |
| `ReceitaEntity` | `receitas` | `id`, `paciente_id`, `url_imagem`, `imagem`, `tipo_imagem`, `fixada`, `data_upload` |
| `DoseEntity` | `historico_doses` | `id`, `paciente_id`, `id_medicamento`, `horario_programado`, `horario_tomado`, `status` |

A consulta `ReceitaRepository.findByPacienteIdAndFixadaTrue(pacienteId)` retorna a receita fixada ativa do paciente. A regra de que existe **uma única** receita fixada por paciente é garantida pelo `ReceitaService` (desfixa a anterior antes de fixar a nova); o banco ainda não impõe essa restrição.

---

## Backlog da Sprint 6

Sprint de 7 dias (25/11/2026 a 02/12/2026) com capacidade de **8 Story Points**.

| ID | User Story | Prioridade | SP | Situação |
|---|---|---|---|---|
| US 21 | Marcar dose como "Concluída/Adiada" e Histórico | Essencial | 8 | Concluída (Sprint 5) |
| US 22 | Autenticação simples (PIN 4 dígitos / Biometria) | Essencial | 5 | Concluída (Sprint 5) |
| **US 10** | Lembretes de medicação com Privacidade (LGPD) | Essencial | 5 | **Selecionada (Sprint 6)** |
| **US 23** | Fixar foto da receita médica ativa na tela inicial | Importante | 3 | **Selecionada (Sprint 6)** |
| US-RNF 05 | Sincronização offline e armazenamento local (PWA) | Desejável / Importante | 13 | Backlog futuro |

Detalhes em [docs/sprint-6/](docs/sprint-6/README.md): [planejamento](docs/sprint-6/planejamento_sprint6.md), [evidências TDD da US 10](docs/sprint-6/evidencias_tdd_us10.md), [consolidado de testes e evidências](docs/sprint-6/consolidado_testes_sprint6.md) e [modelo de atas](docs/sprint-6/atas_sprint6.md).

---

## Como Executar os Testes

Pré-requisitos: **JDK 17+** e **Maven 3.8+**.

```bash
mvn clean test
```

### Suíte de testes (contagem por métodos `@Test`)

| Classe de teste | Tipo | User Story | Testes |
|---|---|---|---|
| `AuthControllerTest` | `@WebMvcTest` | US 22 / US 02 / US 04 | 7 |
| `AuthServiceTest` | Unitário (Mockito) | US 22 / US 02 / US 04 | 10 |
| `DoseControllerTest` | `@WebMvcTest` | US 21 | 5 |
| `DoseServiceTest` | Unitário (Mockito) | US 21 | 8 |
| `NotificacaoServiceTest` | Unitário (Mockito) | US 10 | 9 |
| `NotificacaoControllerTest` | `@WebMvcTest` | US 10 | 9 |
| `ReceitaServiceTest` | Unitário (Mockito) | US 23 | 11 |
| `ReceitaControllerTest` | `@WebMvcTest` | US 23 | 9 |
| `ReceitaUploadIntegrationTest` | `@SpringBootTest` | US 23 / RNF 02 | 1 |
| `NotificacaoRepositoryTest` | `@DataJpaTest` (H2) | US 10 | 5 |
| `ReceitaRepositoryTest` | `@DataJpaTest` (H2) | US 23 | 9 |
| `AesGcmCryptoServiceTest` | Unitário | RNF 02 / US 03 | 3 |
| `OpaqueTokenProviderTest` | Unitário | US 22 | 3 |
| `PinHasherTest` | Unitário | US 22 | 2 |
| **Total** | | | **91** |

Para rodar somente os testes de persistência:

```bash
mvn test -Dtest=NotificacaoRepositoryTest,ReceitaRepositoryTest
```
