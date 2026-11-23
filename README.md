# DoseCerta - Backend API (UFPB Campus IV)

Sistema de apoio ao controle de medicamentos para pacientes, desenvolvido como projeto acadêmico na Universidade Federal da Paraíba - Campus IV.

---

## Equipe

| Membro | Papel |
|--------|-------|
| Pedro  | Desenvolvedor |
| Alex   | Desenvolvedor |
| Kaua   | Desenvolvedor |
| Jeff   | Desenvolvedor |

---

## Arquitetura

O backend segue o padrao de **Monolito Modular em 3 Camadas**, organizado pelo pacote base `com.dosecerta.api`:

```
com.dosecerta.api
├── controllers      (Camada de Apresentacao - endpoints REST)
├── services         (Camada de Negocio - regras e orquestracao)
├── repositories     (Camada de Dados - acesso ao banco via Spring Data JPA)
├── models           (Entidades JPA e enumeracoes de dominio)
└── security         (Contratos de seguranca, ex.: TokenProvider)
```

**Tecnologias principais:**

- Java 17 com Spring Boot 3
- Spring Data JPA com PostgreSQL (producao) e H2 (testes)
- Maven como gerenciador de dependencias e build
- JUnit 5 + Mockito para testes unitarios (ciclo TDD)

---

## Backlog - Sprint 5

**Capacidade da equipe:** 13 Story Points em 12 dias  
**Tecnica de estimativa:** Planning Poker - Escala de Fibonacci

| ID       | User Story                                                      | Prioridade           | Estimativa | Status na Sprint   |
|----------|-----------------------------------------------------------------|----------------------|------------|--------------------|
| US 21    | Marcar dose como "Concluida/Adiada" e consultar Historico       | Essencial            | 8 SP       | Selecionada        |
| US 22    | Autenticacao simples (PIN de 4 digitos / Biometria)             | Essencial            | 5 SP       | Selecionada        |
| US 10    | Lembretes de medicacao com Privacidade (LGPD)                   | Essencial            | 5 SP       | Fora da Sprint     |
| US 23    | Fixar foto da receita medica ativa na tela inicial              | Importante           | 3 SP       | Fora da Sprint     |
| US-RNF 05 | Sincronizacao offline e armazenamento local (PWA)              | Desejavel/Importante | 13 SP      | Fora da Sprint     |

> US 21 e US 22 foram selecionadas pois somam exatamente 13 SP, preenchendo a capacidade total da Sprint 5.

---

## Como executar os testes

### Pre-requisitos

- JDK 17 ou superior instalado e configurado no PATH
- Maven 3.8 ou superior instalado

### Executar todos os testes unitarios

```bash
mvn test
```

### Executar com limpeza de artefatos anteriores (recomendado na primeira execucao)

```bash
mvn clean test
```

### Resultado esperado

```
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Os testes cobrem os servicos `AuthService` (3 casos) e `DoseService` (3 casos) com mocks via Mockito, sem necessidade de banco de dados ativo.

---

## Endpoints da API

**Base URL:** `http://localhost:8080`

| Metodo | Rota                          | Descricao                        | Resposta de Sucesso |
|--------|-------------------------------|----------------------------------|---------------------|
| POST   | `/api/v1/auth/login`          | Autenticar usuario via PIN       | `200 {"token": "..."}` |
| PATCH  | `/api/v1/doses/{id}/concluir` | Registrar dose como concluida    | `200 OK`            |
| PATCH  | `/api/v1/doses/{id}/adiar`    | Adiar dose em 15 minutos         | `200 OK`            |

---

## Documentacao adicional

- [Validacao e Aceite da Sprint 5](docs/validacao_aceitacao_sprint5.md)
