# Tasks — Experiência de Ordens de Serviço

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | Planner | Especificar escopo, critérios, fases, riscos e validação | — | completed |
| T2 | Designer | Revisar hierarquia da lista, detalhe dedicado e wizard; registrar riscos | T1 | completed |
| T3 | Builder | Remover scroll horizontal dos filtros e conter a rolagem na tabela | T2 | completed |
| T4 | Fixer | Validar scroll, viewport, teclado e regressões de T3 | T3 | completed — pass |
| T5 | Fixer | Revalidar scroll/filtros após mudança da lista | T3 | completed — pass |
| T6 | Builder | Resumir lista e criar visão dedicada de detalhe da OS | T4, T2 | completed |
| T7 | Fixer | Validação automática da visão dedicada | T6 | completed — pass |
| T8 | Fixer | Revisão adicional da lista/detalhe | T5 | completed — pass |
| T9 | Builder | Criar OS em três etapas | T6, T2 | completed |
| T10 | Fixer | Validação automática do wizard | T9 | completed — pass |
| T11 | Fixer | Revisão adicional do wizard | T7 | completed — pass |
| T12 | Fixer | Revisão final integrada da branch | T8 | completed — pass; T3/T6/T9 e validações passaram antes do despacho |
| T13 | Fixer | Revisão independente de T3 | T2 | completed — pass |

## Decisão do Designer

Usar uma visão de detalhe dedicada dentro da tela de Ordens de Serviço, com ação de retorno que preserva busca, filtros, ordenação, página e posição da fila. Não usar drawer/modal: o `Modal` compartilhado não oferece focus trap/restauração de foco e há modais existentes de workflow/conclusão/evidência, o que criaria diálogos aninhados.

## T3 — Builder: scroll e filtros

- **Arquivos:** `frontend/src/themes/service-orders/service-orders.css`; `ServiceOrders.jsx` somente se necessário.
- **Aceite:** filtros/chips sem rolagem horizontal própria e com quebra em tela estreita; tabela com overflow interno nos dois eixos sem ampliar a página.
- **Verificação observada:** build passou; Fixer executou `npm run build`, `npm test` (41/41) e `git diff --check`; inspecionou teclado e layout responsivo.
- **Resultado:** T4 PASS e T13 PASS.

## T6 — Builder: lista e detalhe dedicado

- **Arquivos:** `frontend/src/themes/service-orders/ServiceOrders.jsx`, `service-orders.css` e componente local de detalhe se necessário.
- **Aceite:** linha compacta com identidade, agendamento/técnico, status e resumo do progresso; visão dedicada mostra itens/equipamentos, workflow, resultado, histórico e evidências sob demanda; preservar endpoints e ações atuais; retorno acessível preserva estado da fila em desktop e mobile.
- **Verificação:** build, testes pertinentes, diff-check; revisar abertura/retorno e as ações existentes com fixtures ou servidor disponível.
- **Nota de escopo:** “drawer” em títulos/descrições antigos de T6 foi substituído pela decisão de detalhe dedicado registrada acima.

## T9 — Builder: criação em três etapas

- **Arquivos:** `frontend/src/themes/service-orders/OrderModal.jsx`, `service-orders.css` e testes/helpers do tema se necessários.
- **Aceite:** cliente/equipamentos → serviços e caminho por item → agendamento/revisão; permitir defaults em lote e exceções por equipamento; voltar sem perder estado; preservar prefill, validação, payload/API e feedback de erro/sucesso.
- **Verificação:** build, testes pertinentes e diff-check; cobrir um item, vários homogêneos, exceções, prefill, retorno entre etapas e erro de API.

## Pendências de estado no Noventa

T8 e T11 foram revisões adicionais às validações automáticas T7 e T10 e ambas passaram. O metadata de dependências de T12 aponta somente para T8 porque o CLI não oferece operação suportada para editar dependências pendentes; o Planner manteve T12 sem despacho até T3/T4/T5, T6/T7/T8 e T9/T10/T11 estarem concluídas. Não editar JSONs de estado manualmente. Essa diferença de metadata foi comunicada ao Fixer da revisão final.
