# Sprint 3 — DoseCerta

> Fonte: [Notion — Sprint 3](https://app.notion.com/p/Sprint-3-DoseCerta-398331c649b84561b3e5c5e88bef430c)

- **Status:** Concluída
- **Entrega Central:** User Stories de Requisitos Não-Funcionais (RNF), Versionamento do Backlog v3.0, Expansão v4.0 e Atas das Cerimônias.
- **Objetivo:** Estabelecer os atributos de qualidade, desempenho, segurança e compatibilidade que orientarão as decisões de design arquitetural do DoseCerta.

## Contexto e Continuidade

A Sprint 3 amplia o backlog funcional v2.0, que incorporou as necessidades de Maria das Dores — lembretes, acesso simplificado e consulta rápida à receita — com requisitos de qualidade transversais. Mantém também os princípios éticos definidos na [Sprint 1](../sprint-1/README.md): privacidade, segurança, acessibilidade, uso de dados fictícios em testes e limites claros para o papel do aplicativo.

---

## 1. User Stories de Requisitos Não-Funcionais (RNF)

### US-RNF 01 · Desempenho — Tempo de resposta de telas
- **História:** Como usuária do DoseCerta, quero que as telas principais fiquem disponíveis em menos de 3 segundos, para consultar minhas doses e minha receita sem demora ou insegurança.
- **Critérios de aceitação:**
  - Medir o intervalo entre a solicitação de navegação e a tela estar pronta para interação, nas telas principais: início, próximas doses, histórico e receita ativa.
  - No perfil de dispositivo e rede de referência documentado pela equipe, o percentil 95 (p95) das medições deve ser inferior a 3 segundos.
  - Registrar dispositivo, condições de rede e resultados dos testes para que a medição seja repetível; não incluir dados pessoais ou de saúde nos logs de desempenho.
  - Se uma operação remota demorar, a interface deve indicar o estado de carregamento e permitir recuperação sem duplicar uma ação da usuária.

### US-RNF 02 · Segurança / LGPD — Criptografia de dados sensíveis
- **História:** Como usuária, quero que meus dados pessoais e de saúde sejam protegidos em trânsito e em repouso, para reduzir o risco de exposição ou acesso não autorizado.
- **Critérios de aceitação:**
  - Comunicações que transportem dados sensíveis devem usar TLS 1.3; conexões sem criptografia ou com versão inferior devem ser recusadas.
  - Dados sensíveis armazenados no servidor, em cópias de segurança e no armazenamento local devem ser protegidos com AES-256, com chaves geridas separadamente dos dados e fora do código-fonte.
  - Segredos, tokens e conteúdo de saúde não devem ser registrados em logs, mensagens de erro ou telemetria em texto aberto.
  - A solução deve aplicar minimização de dados e controles de acesso compatíveis com o propósito do produto; testes e demonstrações devem usar exclusivamente dados fictícios.
  - A revisão deste requisito não equivale, por si só, a uma certificação ou declaração de conformidade integral com a LGPD.

### US-RNF 03 · Compatibilidade — Responsividade mobile-first
- **História:** Como usuária que consulta o DoseCerta pelo celular, quero uma interface mobile-first que se adapte ao tamanho da tela, para concluir tarefas sem rolagem lateral ou perda de conteúdo.
- **Critérios de aceitação:**
  - Os fluxos de login, consulta de doses, confirmação de dose e visualização da receita devem funcionar em telas móveis estreitas e em telas maiores, com orientações e dimensões contempladas na matriz de dispositivos suportados.
  - O conteúdo deve se reorganizar sem sobreposição, corte de informações essenciais ou rolagem horizontal nas larguras suportadas.
  - Botões, textos e estados devem permanecer legíveis e utilizáveis por toque; mudanças de tamanho de tela não podem ocultar ações principais.
  - A equipe deve registrar os dispositivos, larguras de viewport e navegadores usados na validação de compatibilidade.

### US-RNF 04 · Acessibilidade / Usabilidade — WCAG 2.1, nível AA
- **História:** Como usuária, inclusive com baixa visão ou pouca familiaridade com tecnologia, quero ler e operar o DoseCerta com clareza, para usar suas funções com autonomia e segurança.
- **Critérios de aceitação:**
  - O contraste de texto normal deve atingir pelo menos 4,5:1; texto grande, pelo menos 3:1. Componentes visuais essenciais e indicadores de estado devem ter contraste suficiente, com meta mínima de 3:1 quando aplicável.
  - O texto deve poder ser ampliado até 200% sem perda de conteúdo ou funcionalidade; a interface não deve depender apenas de cor para comunicar estados.
  - Adotar 16 px como tamanho-base de texto do produto e validar escalabilidade e legibilidade em telas móveis. Esse tamanho-base é uma meta do produto, não um valor mínimo definido pela WCAG.
  - Fluxos principais devem ter rótulos compreensíveis, foco visível e ordem de navegação consistente, e ser verificados com recursos de acessibilidade disponíveis nas plataformas suportadas.

### US-RNF 05 · Confiabilidade — Sincronização offline e resiliência de dados
- **História:** Como usuária, quero registrar e consultar informações essenciais mesmo sem internet e sincronizá-las quando a conexão voltar, para não perder meu histórico de doses por uma falha de conectividade.
- **Critérios de aceitação:**
  - Registros permitidos durante a falta de conexão devem ser gravados localmente e continuar disponíveis após fechar e reabrir o aplicativo.
  - Ao recuperar a conexão, operações pendentes devem ser sincronizadas com tentativas seguras; reenvios não podem criar registros duplicados.
  - A interface deve distinguir dados sincronizados, pendentes e com conflito, sem apresentar como sincronizado algo ainda não confirmado pelo servidor.
  - Conflitos devem ser detectados e tratados sem sobrescrever silenciosamente registros; preservar o histórico local até a confirmação da sincronização.
  - A sincronização não pode alterar automaticamente prescrições, doses ou horários nem produzir recomendações clínicas.

---

## 2. Versionamento do Backlog do Produto (v2.0 → v3.0)

### Evolução
- **Backlog v2.0:** incorporou evidências da entrevista com Maria das Dores e as histórias funcionais US 21 (lembretes), US 22 (acesso simplificado) e US 23 (receita em destaque).
- **Backlog v3.0:** mantém as histórias funcionais e éticas existentes e acrescenta cinco RNFs verificáveis, que passam a orientar arquitetura, segurança, interface, persistência e testes.
- **Resultado da mudança:** os fluxos deixam de ser definidos apenas pelo que o sistema faz; passam também a ter metas explícitas de desempenho, proteção de dados, compatibilidade, acessibilidade e resiliência offline.

### Tabela de rastreabilidade: RNF → decisões futuras de design

| Requisito | Arquitetura | Criptografia | UI/UX | Persistência local |
|---|---|---|---|---|
| **RNF 01 · Desempenho** | Definir orçamento de latência, carregamento assíncrono e uso criterioso de cache. | Medir o custo da proteção de dados no desempenho, sem remover controles de segurança. | Apresentar carregamento e recuperação de forma clara, sem bloquear a navegação desnecessariamente. | Avaliar cache local de leitura para conteúdo necessário; proteger dados sensíveis armazenados. |
| **RNF 02 · Segurança / LGPD** | Definir limites de confiança, autorização e gestão de chaves desde o desenho. | TLS 1.3 em trânsito e AES-256 em repouso, incluindo cópias de segurança e dados locais. | Evitar exposição de informações sensíveis em notificações, logs e mensagens de erro. | Usar armazenamento local protegido; separar chaves dos dados e controlar o ciclo de vida dos registros. |
| **RNF 03 · Compatibilidade** | Escolher componentes responsivos e documentar a matriz de dispositivos e navegadores. | Manter as mesmas exigências de transporte seguro em todos os clientes suportados. | Definir layouts mobile-first, pontos de reorganização e controles operáveis por toque. | Prever migração de esquema e compatibilidade dos dados locais entre versões do aplicativo. |
| **RNF 04 · Acessibilidade / Usabilidade** | Preferir componentes reutilizáveis com estados e semântica acessíveis. | Garantir que autenticação e proteção não criem barreiras desnecessárias de acesso. | Aplicar contraste, ampliação de texto, foco visível, rótulos claros e estados não dependentes só de cor. | Se houver preferências de acessibilidade, persistir escolhas de texto e exibição sem guardar dados excessivos. |
| **RNF 05 · Confiabilidade offline** | Projetar fluxo offline-first, fila de sincronização, confirmação e tratamento explícito de conflitos. | Proteger dados e fila locais com AES-256; sincronizar usando TLS 1.3. | Exibir estados offline, pendentes e conflitos em linguagem clara e acessível. | Manter base local protegida, fila durável e registros até a confirmação; evitar duplicidade e sobrescrita silenciosa. |

---

## 3. Atas das Cerimônias

### Ata de Sprint Review (27/10)
- **Participantes:** Pedro Henrique Trajano da Silva, Jefferson Souza de Paulo, Kauã Carlos, Alex Ian.
- **Objetivo:** Revisar os cinco RNFs e verificar se os critérios propostos orientam as decisões futuras sem contrariar os princípios de privacidade, acessibilidade e limites médicos do DoseCerta.
- **Material revisado:** Histórias e critérios de aceitação de desempenho, segurança/LGPD, compatibilidade mobile-first, acessibilidade WCAG 2.1 AA e sincronização offline; tabela de rastreabilidade para o design do sistema.
- **Resultado:** RNFs consolidados como critérios de projeto para a próxima fase. A proteção de dados e a acessibilidade foram consideradas desde a especificação. Isso valida os requisitos documentados, não certifica a conformidade de uma implementação ainda não verificada.
- **Decisões e encaminhamentos:**
  - Manter minimização de dados, dados fictícios em testes e a restrição de não diagnosticar nem alterar prescrições automaticamente.
  - Definir dispositivos e condições de rede de referência antes de executar os testes de desempenho e compatibilidade.
  - Planejar avaliações de segurança e acessibilidade sobre os protótipos e a implementação da próxima fase.

### Ata de Sprint Retrospective (29/10)
- **O que funcionou bem:** A tradução das necessidades identificadas na entrevista em requisitos técnicos mensuráveis; a ligação entre histórias funcionais e atributos de qualidade; e a rastreabilidade dos RNFs às decisões de arquitetura e interface.
- **Pontos de melhoria:** Ainda é necessário definir o perfil de dispositivo e rede para benchmarks, a matriz de compatibilidade, a política de resolução de conflitos offline e o procedimento de validação de segurança e acessibilidade. Esses pontos não devem ser tratados como já testados ou aprovados.
- **Plano de ação para a próxima fase — Design do Sistema:**
  - Produzir diagrama de arquitetura e registrar decisões técnicas com justificativas.
  - Definir modelo de dados, armazenamento local protegido, gestão de chaves e fluxos de sincronização e conflito.
  - Especificar matriz de dispositivos, rede de referência e estratégia de medição para o requisito de desempenho.
  - Criar padrões de UI para contraste, tipografia, ampliação, foco e estados de sincronização.
  - Preparar testes de aceitação, segurança, acessibilidade e compatibilidade com dados fictícios.
  - Validar o plano e as decisões com a equipe antes de iniciar a implementação.

---

## 4. Expansão do Backlog v4.0 — UX, Empatia e Prevenção de Erros

Esta expansão acrescenta cinco histórias funcionais focadas na experiência de Dona Maria das Dores, mantendo as prioridades de acessibilidade, privacidade e prevenção de erros do DoseCerta. Os IDs UX 24–28 continuam a sequência após as histórias funcionais US 21–23.

### [US-UX 24] Modo Visual “Eu vs. O Outro”
- **História:** Como Dona Maria, que gere a sua medicação e a de outra pessoa, quero alternar entre os perfis “Eu” e “Cuido de”, para distinguir a quem pertence cada medicamento e prevenir trocas.
- **Critérios de aceitação:**
  - O seletor de perfil deve estar acessível no ecrã principal e permitir alternar com um toque; a lista deve refletir o perfil escolhido em até 1 segundo.
  - Cada medicamento, dose e lembrete deve identificar o perfil por texto e ícone, além de uma cor própria; a cor não pode ser o único indicador.
  - Ao criar ou editar um medicamento ou lembrete, o perfil de destino deve estar visível; o registo deve ficar associado exclusivamente ao perfil selecionado.
  - As notificações no ecrã bloqueado devem respeitar a configuração de privacidade e ocultar o nome do medicamento por predefinição.
- **Ganho direto em UX/prevenção de erros:** Reduz a carga mental e o risco de administrar ou registar uma dose no perfil errado.

### [US-UX 25] Ponte Analógica — Agenda semanal para imprimir
- **História:** Como Dona Maria, que gosta de manter as receitas à vista, quero exportar a agenda semanal de medicação em PDF, para a imprimir e consultar em casa sem depender do telemóvel.
- **Critérios de aceitação:**
  - A utilizadora deve selecionar um perfil e uma semana; o PDF deve conter apenas a agenda desse perfil e os sete dias selecionados.
  - A agenda deve apresentar medicamento, dose e horário de cada toma prevista, sem misturar informação entre perfis.
  - Antes de gerar o PDF, deve ser apresentada uma pré-visualização e um aviso de privacidade sobre a exposição de informação de saúde num local visível; a utilizadora pode cancelar.
  - O ficheiro deve caber numa página A4, sem texto cortado, com tamanho mínimo de 12 pt, e ser gerado no dispositivo sem envio automático para um serviço externo.
- **Ganho direto em UX/prevenção de erros:** Leva a rotina para o espaço físico familiar da utilizadora e facilita a consulta rápida da semana.

### [US-UX 26] Alerta de “Fundo de Caixa” — Stock de medicação
- **História:** Como Dona Maria, quero registar quantos comprimidos ainda tenho e receber um aviso antes de o stock acabar, para ter tempo de repor a medicação sem alterar a minha prescrição.
- **Critérios de aceitação:**
  - Para cada medicamento, a utilizadora pode registar ou corrigir manualmente a quantidade disponível e o limiar de alerta; o limiar predefinido é 3 dias, configurável entre 1 e 7 dias.
  - A estimativa de dias restantes deve usar a quantidade registada e o esquema atual da medicação; se faltarem dados, o sistema deve indicar que não consegue estimar, em vez de apresentar um valor inventado.
  - A quantidade só deve diminuir quando uma toma for confirmada como realizada; adiar ou receber um lembrete não deve alterar o stock.
  - Quando a estimativa atingir o limiar configurado, o sistema deve mostrar um alerta com a quantidade e os dias estimados restantes. O alerta não pode recomendar alterações de dose nem modificar a prescrição.
- **Ganho direto em UX/prevenção de erros:** Ajuda a antecipar a reposição e deixa claro quando a estimativa depende de informação introduzida pela utilizadora.

### [US-UX 27] Modo Consulta Médica
- **História:** Como Dona Maria, quero abrir um ecrã simples com o resumo da medicação durante a consulta, para mostrar a informação relevante ao médico sem receio de alterar algo por engano.
- **Critérios de aceitação:**
  - O modo deve poder ser aberto a partir do ecrã principal com um toque e identificar claramente o perfil apresentado.
  - O resumo deve mostrar os medicamentos ativos, doses, horários e registos recentes de toma; não deve apresentar diagnósticos nem recomendações clínicas.
  - O ecrã deve ser só de leitura, sem controlos de edição ou eliminação, e usar alto contraste e texto com tamanho mínimo de 18 px.
  - O modo deve terminar por ação explícita ou após 15 minutos sem interação, com aviso 1 minuto antes. Qualquer ajuste do brilho do dispositivo exige autorização e deve ser restaurado ao sair.
- **Ganho direto em UX/prevenção de erros:** Facilita a consulta presencial e reduz o risco de alterações acidentais enquanto a informação é apresentada.

### [US-UX 28] Celebração e Reforço Positivo
- **História:** Como Dona Maria, quero receber uma mensagem positiva quando concluir as tomas previstas para o dia, para reconhecer o meu esforço sem me sentir pressionada ou culpabilizada.
- **Critérios de aceitação:**
  - A celebração deve surgir uma vez por dia, até 5 segundos depois de todas as tomas previstas para esse dia estarem explicitamente marcadas como realizadas.
  - A mensagem deve ser breve e respeitosa, acompanhada por uma animação com duração máxima de 3 segundos e opção para dispensar.
  - Se houver alguma toma pendente, adiada ou não realizada, a celebração não deve ser apresentada; o sistema não deve usar linguagem de culpa nem penalizar a utilizadora.
  - A animação deve respeitar a preferência por movimento reduzido; a celebração não deve emitir som nem aparecer em notificações do ecrã bloqueado.
- **Ganho direto em UX/prevenção de erros:** Reconhece a conclusão da rotina sem expor informação de saúde nem tornar uma toma em falta numa experiência punitiva.
