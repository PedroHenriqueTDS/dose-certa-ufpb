# Arquitetura do Sistema — DoseCerta

![Diagrama de Arquitetura do Sistema DoseCerta](diagrama-arquitetura.png)

## Componentes Representados no Diagrama

### 1. DoseCerta PWA (Frontend Mobile-First)
- **Interface UI (Acessível):** Camada visual responsiva que realiza acesso direto à API quando online e tem chamadas interceptadas pelo Service Worker para suporte offline.
- **Service Worker (Offline Manager):** Intercepta chamadas da interface, lê/grava dados localmente no modo offline e se comunica com a `REST API`.
- **Armazenamento Local (IndexedDB):** Persistência local no dispositivo para operação offline.

### 2. DoseCerta API (Backend Java)
Exposta via **REST API**, contemplando os serviços principais:
- **Prescription Service:** Responsável pelo registro de doses, agendamento de horários e persistência de dados no banco central.
- **Auth Manager:** Responsável pelas rotas de login/tokens e validação de utilizador junto ao banco de dados.
- **Notification Engine:** Responsável pelo disparo de notificações push para a Interface UI.

### 3. Banco de Dados Central
- **PostgreSQL (Dados Encriptados AES-256):** Persistência centralizada dos dados de usuários, receitas, notificações e histórico de doses.
