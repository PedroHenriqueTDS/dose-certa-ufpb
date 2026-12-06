# Bloco 5 — Acessibilidade, desempenho e evidências

## Ajustes implementados

- A navegação por teclado tem foco visível, link para pular a navegação lateral e foco transferido ao título da página após trocar de seção.
- O menu lateral informa seu estado expandido/recolhido com `aria-expanded` e aponta para o elemento controlado.
- Botões de navegação e ações principais têm alvos de toque de pelo menos 44 px; rótulos dos campos foram ampliados.
- O texto secundário em superfícies claras usa uma cor mais escura para melhorar o contraste. Estados pendentes e conflitos também têm rótulos textuais, sem depender só da cor.
- Formulários remotos informam `aria-busy` e desativam o botão enquanto aguardam a resposta, reduzindo envios repetidos.
- A folha de estilos deixou de buscar fontes em um domínio externo. A interface usa as fontes locais disponíveis no dispositivo e mantém o fallback do sistema.
- A preferência por movimento reduzido já é respeitada pelas animações e transições CSS.

## Evidências verificadas neste bloco

- `app.js` e `service-worker.js` passam pela verificação de sintaxe do Node.js.
- `manifest.webmanifest` é JSON válido e declara modo standalone.
- A rota local `/` responde HTTP 200; o manifesto e o service worker também são servidos localmente.
- O service worker mantém a API fora do cache.

## Validações ainda necessárias

- Não foi medida a meta de desempenho p95 inferior a 3 segundos. É necessário definir e registrar aparelho, navegador, rede e tempos repetidos das telas de início, doses, histórico e receita.
- Não houve validação manual com leitor de tela, zoom de 200%, teclado em todos os fluxos nem medição completa de contraste WCAG 2.1 AA.
- A matriz de dispositivos e larguras de viewport ainda precisa ser definida e executada em navegadores móveis e desktop.
- Este documento registra implementação e verificações locais; não representa certificação de acessibilidade, desempenho ou conformidade integral com a LGPD.

## Limite do armazenamento offline neste incremento

A fila local de confirmações de dose guarda somente identificador da dose, paciente, horário e estado, cifrados com AES-GCM usando uma chave não exportável armazenada em outro object store do IndexedDB. A chave e a fila continuam sob o mesmo perfil de navegador; gestão de chaves protegida por hardware e validação contra ameaças do dispositivo não foram avaliadas neste bloco.
