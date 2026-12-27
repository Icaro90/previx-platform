# Plano — Vencimentos e navegação acionáveis

## Prioridade e decisão

Prioridade P1: aproximar prazos registrados da ação seguinte sem misturar vencimento, agendamento e resultado técnico. Decisão superveniente 1B+2B: dashboard multi-família com contagens por família e denominadores/período claros, e seção visual “Carteira” agrupando Extintores e Equipamentos, mas com páginas/rotas/históricos separados. Não fundir dados/domínio/históricos.

## Sequência

1. T1 Planner concluído. A decisão T1 `dd47c6ef` (1A+2A) foi substituída por `33939f24-26a2-4e3e-b4db-da4802375209` (1B+2B).
2. T9 Designer deve reconfirmar os artefatos atuais, os IDs e contratos do backend/API. T9 segue pending; builders bloqueados até ele concluir.
3. Depois de T9, T10 (fluxo vencimento→histórico→OS) e T14 (agregação backend por família) executam em paralelo, sem arquivos compartilhados.
4. T11 revisa T10. T15 revisa T14. T16 dashboard+navegação depende de T9 e T15 e só então consome contrato backend validado. T17 revisa T16.
5. T12 dashboard antigo está substituído por T16 e não pode ser iniciado. Cancelamento Noventa ainda pendente por dependência T9; esta nota é a orientação operacional.
6. Contrato Dashboard↔OrderModal: T10 não edita `Dashboard.jsx`/`App.jsx`; documenta contexto/prop necessário. T16 é dono exclusivo desses dois arquivos e aplica a passagem depois de T15. T16 não edita `OrderModal.jsx` nem arquivos de carteira. Zero edição concorrente.

## Ownership proposto

- T10: `DuePortfolio.jsx`, `duePortfolioModel.js`, `OrderModal.jsx`.
- T14: backend application/ports, REST adapter, persistence/repository e testes (arquivos exatos após inspeção e checkpoint).
- T16: `Dashboard.jsx`, `App.jsx`; depends on T9+T15.
- T11: review independente de T10; T15: review independente de T14; T17: review independente de T16.
- Fixers não alteram arquivos de produto; entregam evidência em relatórios próprios.

## Contrato/guardrails

- Transportar IDs/contexto e validar equipamento, cliente e família. URLs/state não autorizam escrita; backend continua fonte de autorização.
- `equipmentId` é identidade, não `displayLabel`.
- Pré-selecionar cliente/equipamento/atividade só quando inequívocos e compatíveis com opções reais de OS. Se a atividade não estiver entre INSPECTION/MAINTENANCE/RECHARGE, não mapear silenciosamente; pedir escolha explícita.
- `executionMode`, `scheduledDate` e outcome permanecem vazios. Não converter dueDate em scheduledDate. Nenhuma data existente é mutada.
- Permitir revisar/remover prefill e adicionar outros itens à OS; manter modos diferentes por item.
- Preservar filtros/página e retorno da carteira; limpar contexto ao cancelar ou iniciar outro ativo.
- Preservar históricos especializados. Não fundir APIs/modelos/tabelas nem inferir resultado/conformidade.
- Dashboard mostra contagens e denominadores discriminados por família/período; qualquer total geral precisa declarar exatamente o que conta e não pode misturar famílias sem sentido comum.
- Navegação agrupa visualmente as entradas sob “Carteira”, conservando páginas, rotas, rótulos acessíveis e históricos especializados.

## Aceite e validação futura

- Operador abre da linha um detalhe/histórico relacionado ao mesmo equipamento e cliente validados.
- “Planejar OS” apresenta somente prefill compatível e revisável antes do POST.
- Fluxo não grava automaticamente resultado, caminho operacional, data de serviço nem vencimento.
- Seleção multi-item continua funcionando.
- Dashboard apresenta métricas multi-família discriminadas por família, com denominador e período explícitos; qualquer indicador específico de extintores permanece separado. Não agregar famílias em um total ambíguo.
- Links contextuais não removem as entradas separadas nem quebram retorno de navegação.
- Fixers executam testes direcionados e build conforme projeto e registram comandos/resultados; testar desktop/mobile e teclado nos links/fluxo.

## Riscos/dependências

- Dashboard atualmente passa `extinguishers` a um modal que espera `equipment`; T10 especifica contexto de OS e T16, como dono exclusivo de Dashboard/App, resolve a passagem depois de T15, sem sobreposição.
- Não se sabe ainda se o backend expõe dados/contagens de todas as famílias. T14 deve inspecionar e evidenciar endpoints/DTOs/serviços e entregar agregado completo validado por T15 antes de T16; sem inventar, buscar totals da página atual ou mostrar zero como ausência de registros.
- Famílias e atividades da carteira são mais amplas que as opções do OrderModal.
- Histórico especializado de Extinguishers e histórico geral de Equipment não são comprovadamente equivalentes.
- Preenchimento de dados client-side não substitui autorização/validação por API.
- Benchmarks de TASK-B80BEC39 não substituem teste com usuários; nenhuma pesquisa adicional é necessária para escopo aprovado.

## Status

Designer T9 deve reconfirmar decisão superveniente 1B+2B, contrato backend T14, sequência T9→T10/T14; T10→T11; T14→T15; T16 depende de T9+T15; T16→T17, e ownership T10/T14/T16. Nenhum Builder liberado, branch criada ou código alterado.
