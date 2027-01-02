# Plan — Consistência de botões

## Estado

Planner e Designer concluídos; T3 está ready no Noventa. Nenhum componente ou estilo de produto foi editado. O Builder aguarda a conclusão das etapas de OS porque OrderModal.jsx e service-orders.css sobrepõem arquivos da padronização; não haverá escrita concorrente.

## Estratégia

1. **T2 Designer — concluída:** conferir mapa global, níveis de ação, uso de `Novo`/`Salvar`, laranja no logout, estados de foco/hover/disabled e exceções de ações destrutivas e de workflow. Sem pergunta de produto pendente.
2. **T3 Builder — queued:** implementar em uma única entrega global, primeiro base compartilhada e depois conferir todos os consumidores do mapa. Iniciar após terminar as tarefas de OS para evitar escrita concorrente em `OrderModal.jsx` e `service-orders.css`.
3. **T4 Fixer automático:** validar critérios, CSS em ordem final, labels e interações; se houver falha, usar correção e revalidação geradas pelo Noventa.
4. **T5 Fixer:** revisão independente final do branch completo, em todas as telas e viewports.

## Frentes e arquivos

- Tokens/variantes compartilhados: `frontend/src/shared/ui/Primitives.jsx`, `frontend/src/shared/ui/styles.css`.
- Logout e shell: `frontend/src/app/App.jsx`.
- CTAs, submits e exceções por tela: arquivos listados em “Mapa de telas/arquivos para auditoria” no `spec.md`.
- Builder deve procurar CSS local que sobrescreve `.button-primary`, `.button-secondary`, `.button-quiet`, `.logout-button` ou estilos diretos de `button`, resolver conflito sem mudar controle de filtros, row actions e links, e evitar duplicar regras compartilhadas no fim do arquivo.

## Riscos

- Um CTA presente em estado vazio ou fluxo modal pode passar despercebido; seguir o mapa e fazer busca global no JSX.
- CSS encadeado por tema pode reverter cor/tamanho após o shared stylesheet; inspecionar ordem de import e computed style no build visual.
- `Novo` genérico deve ficar semanticamente claro pelo título/contexto da tela e manter accessible name específico quando a UI exigir (`aria-label` pode completar sem poluir o texto visível).
- Não transformar botões neutros auxiliares em primários: Cancelar, pesquisa/filtros, row actions, histórico, paginação, fechar e ações de workflow devem conservar sua hierarquia.
- Ação de Sair é laranja por decisão do usuário, mas deve manter o contexto visual de conta e não alterar logout/session handling.

## Validação

- `npm run build`, `npm test` e `git diff --check`.
- Inspecionar em desktop e viewport estreita: login, shell/logout, dashboard, clientes, equipamentos/extintores/famílias, vencimentos, OS, vendas e importação; estados vazio, modal, hover, keyboard focus, disabled e loading.
- Conferir que submit de formulário diz `Salvar`/`Salvando…`, os CTAs primários de novo usam `+ Novo` e laranja, Sair é laranja e secundárias continuam neutras.
- Fixer confirma ausência de alterações nos handlers, rotas, roles, payloads e regras de negócio.
