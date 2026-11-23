# Validacao e Aceite - Sprint 5

**Projeto:** DoseCerta - Backend API  
**Equipe:** Pedro, Alex, Kaua e Jeff - UFPB Campus IV  
**Sprint:** 5  
**User Stories cobertas:** US 22 e US 21

---

## 1. User Stories e Criterios de Aceitacao

### US 22 - Autenticacao simples (PIN de 4 digitos)

**Como** usuario do sistema DoseCerta,  
**Quero** me autenticar usando um PIN de 4 digitos numericos,  
**Para que** eu possa acessar minhas informacoes de forma rapida e segura.

#### Criterios de Aceitacao (formato Given-When-Then)

**CA01 - Autenticacao com PIN correto**

- **Dado** que sou um usuario cadastrado no sistema com o PIN "1234" registrado
- **Quando** envio uma requisicao de login informando o meu ID e o PIN "1234"
- **Entao** o sistema deve retornar um token de autenticacao valido gerado pelo TokenProvider

**CA02 - Autenticacao com PIN incorreto**

- **Dado** que sou um usuario cadastrado no sistema com o PIN "1234" registrado
- **Quando** envio uma requisicao de login informando o meu ID e o PIN "9999"
- **Entao** o sistema deve rejeitar a autenticacao com a mensagem "PIN incorreto" e nao deve gerar nenhum token

**CA03 - Autenticacao com formato de PIN invalido**

- **Dado** que informo um PIN que nao segue o formato de 4 digitos numericos (por exemplo, "12a")
- **Quando** envio a requisicao de login
- **Entao** o sistema deve rejeitar imediatamente com a mensagem "O PIN deve conter exatamente 4 digitos numericos", sem consultar o banco de dados

---

### US 21 - Marcar dose como "Concluida/Adiada" e consultar Historico

**Como** usuario do sistema DoseCerta,  
**Quero** registrar que tomei um medicamento ou adiar uma dose programada,  
**Para que** meu historico de medicacao fique atualizado e eu possa consultar doses futuras.

#### Criterios de Aceitacao (formato Given-When-Then)

**CA01 - Registrar dose como concluida**

- **Dado** que existe uma dose com ID 1 no estado "PENDENTE"
- **Quando** solicito o registro dessa dose como tomada
- **Entao** o status da dose deve mudar para "CONCLUIDA", o horario em que foi tomada deve ser preenchido com o momento atual e a dose deve ser salva no banco de dados

**CA02 - Adiar uma dose**

- **Dado** que existe uma dose com ID 1 no estado "PENDENTE" e com horario programado para as 08:00
- **Quando** solicito o adiamento dessa dose
- **Entao** o status deve mudar para "ADIADA", o novo horario programado deve ser 08:15 (acrescimo de 15 minutos) e a dose deve ser salva no banco de dados

**CA03 - Tentar registrar uma dose inexistente**

- **Dado** que nao existe nenhuma dose com o ID 999 no sistema
- **Quando** solicito o registro ou adiamento dessa dose
- **Entao** o sistema deve lancar um erro com a mensagem "Dose nao encontrada" e nao deve tentar salvar nenhum dado

---

## 2. Refatoracoes Realizadas no Ciclo TDD

As refatoracoes foram realizadas na fase REFACTOR do ciclo RED-GREEN-REFACTOR com o objetivo de melhorar a qualidade interna do codigo sem alterar o comportamento externo verificado pelos testes.

### Principio da Responsabilidade Unica (SRP)

Cada metodo publico dos servicos foi decomposto em metodos privados com responsabilidade unica e nomes descritivos:

**AuthService:**

| Metodo privado             | Responsabilidade                                             |
|----------------------------|--------------------------------------------------------------|
| `validarFormatoPin`        | Verificar se o PIN segue o formato de 4 digitos numericos    |
| `obterPinCadastrado`       | Buscar o PIN armazenado para o usuario ou lancar excecao     |
| `verificarCorrespondenciaPin` | Comparar PIN informado com o PIN cadastrado              |

**DoseService:**

| Metodo privado                  | Responsabilidade                                        |
|---------------------------------|---------------------------------------------------------|
| `buscarDoseObrigatoria`         | Buscar a dose pelo ID ou lancar excecao caso inexistente |
| `calcularNovoHorarioProgramado` | Calcular o horario apos o adiamento padrao              |

### Principio DRY (Don't Repeat Yourself)

A logica de busca de dose com tratamento de ausencia (`findById` seguido de `orElseThrow`) estava duplicada nos metodos `registrarDoseTomada` e `adiarDose`. Essa logica foi extraida para o metodo privado `buscarDoseObrigatoria`, compartilhado pelos dois fluxos.

### Eliminacao de numeros magicos

O valor `15` (minutos de adiamento padrao) foi extraido para uma constante de classe nomeada:

```java
private static final long MINUTOS_ADIAMENTO_PADRAO = 15L;
```

Isso torna o codigo auto-documentado e facilita ajustes futuros em um unico ponto.

### Uso de Pattern pre-compilado

A expressao regular de validacao do PIN foi extraida para uma constante estatica pre-compilada:

```java
private static final Pattern FORMATO_PIN = Pattern.compile("^\\d{4}$");
```

A pre-compilacao evita a recompilacao da expressao a cada chamada do metodo, melhorando a eficiencia em cenarios de alta frequencia.

---

## 3. Roteiro de Teste de Aceitacao para Demonstracao ao Cliente

Este roteiro descreve os cenarios que serao apresentados ao cliente ao final da Sprint 5 para validar as funcionalidades entregues. A linguagem e intencional nao tecnica para facilitar a compreensao.

### US 22 - Autenticacao por PIN

**Cenario 1 - Acesso com PIN correto (sucesso)**

1. O avaliador acessa o sistema com o ID do usuario e digita o PIN correto de 4 digitos.
2. O sistema processa a solicitacao.
3. Resultado esperado: o sistema confirma o acesso e retorna um token de autenticacao. A mensagem de sucesso aparece sem erros.

**Cenario 2 - Acesso com PIN errado (excecao)**

1. O avaliador acessa o sistema com o ID do usuario e digita um PIN incorreto (ex.: "9999" ao inves de "1234").
2. O sistema processa a solicitacao.
3. Resultado esperado: o sistema recusa o acesso e exibe a mensagem "PIN incorreto". Nenhum token e gerado.

**Cenario 3 - Acesso com PIN fora do formato (excecao)**

1. O avaliador tenta acessar o sistema digitando um PIN que contem letras ou tem numero diferente de 4 digitos (ex.: "12a" ou "123").
2. O sistema processa a solicitacao.
3. Resultado esperado: o sistema recusa imediatamente com a mensagem "O PIN deve conter exatamente 4 digitos numericos", sem nem consultar o cadastro do usuario.

---

### US 21 - Registro e Adiamento de Doses

**Cenario 1 - Marcar dose como tomada (sucesso)**

1. O avaliador localiza uma dose que esta com status "Pendente" no sistema.
2. O avaliador aciona a opcao de registrar a dose como tomada.
3. Resultado esperado: o status da dose muda para "Concluida" e o sistema registra automaticamente o horario em que a dose foi tomada. A alteracao e salva com sucesso.

**Cenario 2 - Adiar uma dose (sucesso)**

1. O avaliador localiza uma dose "Pendente" programada para as 08:00.
2. O avaliador aciona a opcao de adiar.
3. Resultado esperado: o status muda para "Adiada" e o novo horario programado passa a ser 08:15. A alteracao e salva com sucesso.

**Cenario 3 - Tentar registrar uma dose que nao existe (excecao)**

1. O avaliador tenta registrar ou adiar uma dose usando um ID que nao existe no sistema.
2. O sistema processa a solicitacao.
3. Resultado esperado: o sistema exibe a mensagem "Dose nao encontrada" e nao realiza nenhuma alteracao no banco de dados.

---

## 4. Checklist de Aceite - Definition of Done

### US 22 - Autenticacao simples (PIN de 4 digitos)

| Criterio de Qualidade                                              | Status | Evidencia                                                                                   |
|--------------------------------------------------------------------|--------|---------------------------------------------------------------------------------------------|
| Testes unitarios com JUnit 5 e Mockito 100% verdes                 | DONE   | `AuthServiceTest`: 3 testes, 0 falhas, 0 erros - `mvn test` com BUILD SUCCESS              |
| CA01 validado: PIN correto retorna token                           | DONE   | `autenticarComPin_pinCorreto_deveRetornarToken` - PASSED                                    |
| CA02 validado: PIN incorreto lanca IllegalArgumentException        | DONE   | `autenticarComPin_pinIncorreto_deveLancarExcecaoSemChamarToken` - PASSED                    |
| CA03 validado: Formato invalido lanca excecao sem acessar mocks    | DONE   | `autenticarComPin_pinFormatoInvalido_deveLancarExcecaoSemInteragirComMocks` - PASSED        |
| Endpoint REST POST /api/v1/auth/login criado                       | DONE   | `AuthController` com retorno 200 (sucesso) e 401 (falha de autenticacao)                    |
| Refatoracao SRP aplicada (metodos privados com responsabilidade unica) | DONE | Metodos `validarFormatoPin`, `obterPinCadastrado` e `verificarCorrespondenciaPin` extraidos |
| Pattern regex pre-compilado (sem recompilacao por chamada)         | DONE   | `private static final Pattern FORMATO_PIN = Pattern.compile("^\\d{4}$")`                   |

### US 21 - Marcar dose como "Concluida/Adiada" e consultar Historico

| Criterio de Qualidade                                              | Status | Evidencia                                                                                   |
|--------------------------------------------------------------------|--------|---------------------------------------------------------------------------------------------|
| Testes unitarios com JUnit 5 e Mockito 100% verdes                 | DONE   | `DoseServiceTest`: 3 testes, 0 falhas, 0 erros - `mvn test` com BUILD SUCCESS              |
| CA01 validado: dose concluida com status e horario preenchidos     | DONE   | `registrarDoseTomada_dosePendente_deveConcluirEPreencherHorario` - PASSED                   |
| CA02 validado: dose adiada com novo horario em +15 minutos         | DONE   | `adiarDose_dosePendente_deveAdiarEIncrementarHorario` - PASSED                              |
| CA03 validado: ID inexistente lanca excecao sem chamar save        | DONE   | `registrarDoseTomada_idInexistente_deveLancarExcecaoSemSalvar` - PASSED                     |
| Endpoints REST PATCH /concluir e /adiar criados                    | DONE   | `DoseController` com retorno 200 (sucesso) e 404 (dose nao encontrada)                      |
| Constante MINUTOS_ADIAMENTO_PADRAO elimina numero magico           | DONE   | `private static final long MINUTOS_ADIAMENTO_PADRAO = 15L`                                  |
| Metodo `buscarDoseObrigatoria` elimina codigo duplicado (DRY)      | DONE   | Reutilizado em `registrarDoseTomada` e `adiarDose`                                          |
| Entidade `DoseEntity` mapeada com `@Table(name = "historico_doses")` | DONE | Campos `id`, `pacienteId`, `idMedicamento`, `horarioProgramado`, `horarioTomado`, `status`  |
