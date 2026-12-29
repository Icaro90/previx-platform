# Fixer review — Rotina operacional

## Resultado

**Fail — correção necessária antes de aprovar T3.** A lista de OS trata `orders: []` como lista vazia tanto durante o carregamento inicial quanto após falha do endpoint. O Dashboard é montado imediatamente com `orders: []` em `Workspace`; quando `refreshAll` falha, a recuperação é apenas um Toast global. Nesse estado, `RoutinePanel` mostra “Nenhuma ordem agendada neste período” e omite a faixa de OS sem agendamento, embora os dados possam ainda estar carregando ou indisponíveis.

## Evidências verificadas

- A decisão confirmada está refletida no código: Hoje; próximos 7 dias e próximos 30 dias como janelas móveis. A rotina mantém ordens e vencimentos em listas distintas.
- O filtro de OS exclui concluídas e mantém sem agendamento numa seção própria; datas são classificadas pelos helpers de calendário local já usados na fila de OS.
- Os vencimentos são lidos por `/api/due-portfolio?status=DUE_SOON&page=0&size=100`. O backend valida paginação, calcula `DUE_SOON` até hoje + 30 dias e aplica `TenantScopePort.currentScope()` antes de responder. O painel mostra no máximo cinco registros e encaminha para a carteira completa; essa limitação está indicada na UI e no relatório do Builder.
- A fonte de vencimentos tem estados explícitos de loading/error/empty e ação de retry. O mesmo não acontece com a fonte de OS, gerando o bloqueio acima.
- CSS adiciona uma coluna por lista em telas maiores e empilha as listas/controles até 760px; não foi feita inspeção visual manual em navegador.

## Validação executada

- `npm run build` em `frontend/`: **passou**, Vite compilou 1627 módulos.
- `node --test src/themes/service-orders/serviceOrderQueue.test.js` em `frontend/`: **passou**, 3 testes.
- `git diff --check`: **passou**, com apenas avisos de conversão LF/CRLF no Windows.

## Correção solicitada

Adicionar estado explícito de carregamento, erro e retry para ordens de serviço na rotina, sem representar indisponibilidade como zero e sem impedir a visualização da outra fonte. Depois da correção, executar build e diff-check e solicitar revalidação independente.

## Limitação da revisão

Nenhuma alteração de aplicação foi feita pelo Fixer. Nenhum teste visual em navegador foi realizado.
