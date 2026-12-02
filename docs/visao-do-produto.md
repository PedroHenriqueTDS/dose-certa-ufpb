# Documento de Visão do Produto: DoseCerta

> Arquivo original anexado em [Documento_de_Visao_do_Produto.pdf](artefatos/Documento_de_Visao_do_Produto.pdf).

**Equipe:**
- Jefferson Souza de Paulo - jefferson.paulo@dcx.ufpb.br
- Alex Ian Da Silva - alex.silva@dcx.ufpb.br
- Kauã Carlos Adriano Felix da Silva - kaua.silva@dcx.ufpb.br
- Pedro Henrique Trajano da Silva - pedro.trajano@dcx.ufpb.br

**Links de referência:**
- Notion (Sprint 1): https://app.notion.com/p/Sprint-1-DoseCerta-3bf3e3d068708025810ec3d8d0c4993e
- GitHub: https://github.com/PedroHenriqueTDS/dose-certa-ufpb

---

## 1. Introdução

### 1.1 Propósito
Este documento apresenta a visão do DoseCerta, seus usuários, necessidades, funcionalidades prioritárias, restrições e critérios de sucesso. Servirá para alinhar a equipe de desenvolvimento, o professor e os possíveis usuários sobre o que será construído no projeto acadêmico e quais resultados se pretende avaliar.

### 1.2 Escopo
O DoseCerta será uma plataforma web responsiva conforme a decisão técnica da equipe, voltado à organização da rotina de medicamentos. O usuário poderá cadastrar medicamentos e horários conforme a orientação recebida de um profissional de saúde, receber lembretes, registrar doses tomadas ou não tomadas e guardar/consultar fotos ou arquivos de receitas. O escopo inicial é um protótipo/MVP acadêmico; não inclui diagnóstico, prescrição, recomendação de dose, compra de medicamentos nem integração com prontuários ou sistemas de clínicas.

### 1.3 Contexto
Pessoas que utilizam medicamentos de forma contínua ou em horários específicos podem esquecer doses, ter dificuldade para acompanhar diferentes horários ou perder o acesso rápido às informações da receita. O projeto se relaciona à ODS 3 (Saúde e Bem-Estar), ao apoiar a organização do autocuidado. O website será desenvolvido como projeto de Engenharia de Software e sua efetividade deverá ser avaliada por meio de testes com usuários e dados fictícios, sem substituir acompanhamento médico ou farmacêutico.

---

## 2. Visão Geral do Produto

### 2.1 Visão (Vision)
Ajudar pessoas a cuidar melhor da própria rotina de saúde, tornando mais simples lembrar os horários dos medicamentos e manter as receitas organizadas, com uma experiência acessível, segura e fácil de usar.

### 2.2 Público-Alvo (Target Group)
- **Usuários primários:** pessoas adultas que usam um ou mais medicamentos e desejam organizar horários e registros de uso.
- **Usuários que podem se beneficiar:** pessoas idosas, pessoas com rotinas complexas ou dificuldades de memória, sempre respeitando sua autonomia e acessibilidade.
- **Usuários secundários:** familiares ou cuidadores autorizados pelo usuário, caso a funcionalidade de compartilhamento seja implementada.
- **Possíveis interessados:** profissionais e serviços de saúde que possam avaliar o protótipo; não são usuários operacionais ou compradores definidos para o MVP acadêmico.

### 2.3 Necessidades (Needs)
- Lembrar de tomar medicamentos nos horários definidos pelo próprio usuário com base na receita ou orientação profissional.
- Visualizar em um só lugar os medicamentos cadastrados, seus horários e o histórico simples de doses registradas.
- Guardar e consultar facilmente fotos ou arquivos de receitas, evitando depender de papéis soltos ou da memória.
- Reduzir confusão entre doses já tomadas e doses ainda pendentes, sem que o website decida ou altere o tratamento.
- Usar uma interface clara, acessível e adequada a diferentes níveis de familiaridade com tecnologia.

### 2.4 Produto (Product)
- Cadastro de medicamentos e horários, com campos simples para nome, instruções pessoais e agenda definida pelo usuário a partir da orientação profissional.
- Lembretes configuráveis e registro de dose como tomada, adiada ou não tomada; a entrega de notificações dependerá das permissões e configurações do dispositivo.
- Histórico/calendário de registros para o usuário acompanhar a rotina.
- Área para armazenar e consultar imagem ou arquivo de receita; o website não autentica documentos nem interpreta a prescrição.
- Interface responsiva e acessível, com linguagem simples, priorizando privacidade e controle do usuário sobre seus dados.

### 2.5 Objetivos de Negócio (Business Goals)
- Entregar um MVP funcional que permita cadastrar medicamentos, configurar lembretes, registrar doses e consultar receitas armazenadas.
- Em um teste piloto acadêmico, pelo menos 80% dos participantes devem concluir sem ajuda as tarefas principais: cadastrar um medicamento, localizar uma receita e registrar uma dose.
- Alcançar avaliação média de usabilidade igual ou superior a 4 em 5 entre os participantes do teste piloto.
- Verificar, nos testes controlados, que os lembretes configurados aparecem no horário esperado quando as permissões do dispositivo estão ativas; documentar claramente limitações do sistema operacional.

---

## 3. Principais Funcionalidades (MoSCoW)

- **Must:** Cadastro e edição de medicamentos e horários, com validação dos campos essenciais.
- **Must:** Lembretes para os horários cadastrados e opção de marcar dose como tomada, adiada ou não tomada.
- **Must:** Histórico simples das doses registradas e visualização da agenda diária.
- **Must:** Armazenamento e consulta de fotos/arquivos de receitas, com acesso protegido.
- **Must:** Acesso básico ao perfil e possibilidade de editar ou excluir dados cadastrados pelo usuário.
- **Should:** Compartilhamento de lembretes ou acompanhamento por familiar/cuidador, mediante autorização explícita do usuário.
- **Could:** Lembrete para revisar ou renovar a receita, configurado pelo usuário.
- **Won't (fora do escopo do MVP):** Diagnóstico, prescrição, sugestão automática de dosagem, compra de medicamentos e integração com prontuário eletrônico.

---

## 4. Requisitos Não Funcionais

- **Segurança e privacidade:** limitar o acesso aos dados ao usuário autorizado, proteger credenciais e arquivos e coletar apenas os dados necessários. O tratamento de dados deverá considerar a LGPD e ser revisto pela equipe antes de qualquer uso real.
- **Desempenho:** abrir as telas principais em até 3 segundos em condições usuais de rede/dispositivo, como meta inicial a verificar em testes.
- **Confiabilidade:** tratar falhas de rede e indisponibilidade de notificações sem perder registros salvos; informar que o funcionamento de alertas pode depender de permissões, bateria e configurações do aparelho.
- **Usabilidade e acessibilidade:** linguagem simples, textos legíveis, contraste adequado, navegação consistente e compatibilidade planejada com leitores de tela.
- **Compatibilidade:** projetar a solução para uso em smartphones; definir versões e navegadores suportados após escolher a tecnologia do MVP.
- **Manutenibilidade:** organizar o código e documentar instalação, configuração e testes para que a equipe consiga manter e apresentar o protótipo.

---

## 5. Restrições e Premissas

### 5.1 Restrições
- O desenvolvimento é limitado ao prazo, tamanho da equipe e recursos disponíveis na disciplina.
- O MVP não contará, inicialmente, com validação clínica, integração com farmácias, prontuários ou serviços externos de saúde.
- A geração de notificações poderá ser afetada pelas permissões concedidas e pelas configurações do celular e do sistema operacional.
- Para demonstrações e testes acadêmicos, serão usados dados fictícios ou anonimizados; não se deve inserir informação médica real sem autorização e proteção apropriadas.
- O nome DoseCerta e a tecnologia de implementação são provisórios e poderão ser definidos/alterados pela equipe.

### 5.2 Premissas
- O usuário cadastra as informações de medicamentos e horários seguindo a receita ou as orientações dadas por profissional de saúde; o app não confirma se estão corretas.
- O usuário dispõe de um celular compatível e autoriza notificações para receber lembretes.
- O usuário compreende que um lembrete não garante a ingestão do medicamento e que o website não substitui orientação médica ou farmacêutica.
- A equipe terá acesso às ferramentas de desenvolvimento necessárias e poderá testar o protótipo com voluntários, sem coletar dados clínicos identificáveis.

---

## 6. Medição de Sucesso

- **Conclusão de tarefas:** pelo menos 80% dos participantes concluem as tarefas principais sem ajuda.
- **Usabilidade percebida:** média igual ou superior a 4/5 em questionário simples após o uso.
- **Funcionalidade:** todos os casos de teste definidos para cadastro, edição, consulta de receita e registro de dose passam antes da apresentação final.
- **Notificações:** taxa de execução de 100% nos testes controlados em dispositivos de teste com permissões ativas; problemas e limitações dos dispositivos serão registrados.
- **Privacidade:** nenhuma falha crítica de acesso ou exposição de dados identificada nos testes do MVP; uso de dados fictícios na demonstração.

---

## 7. Anexos Planejados

- Protótipo das telas de cadastro, agenda, histórico e consulta de receitas.
- Diagrama de casos de uso ou fluxo principal do usuário.
- Plano e resultados dos testes de usabilidade e dos casos de teste funcionais.
