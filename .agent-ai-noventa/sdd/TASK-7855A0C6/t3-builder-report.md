# Builder report — Rotina operacional

## Estado

Implementação entregue para revisão independente. A feature permanece pendente de conclusão até o Fixer validar os critérios.

## O que foi alterado

- Adicionada ao Dashboard uma rotina com períodos Hoje, Próximos 7 dias e Próximos 30 dias; as janelas são móveis e hoje fica separado.
- Ordens de serviço e registros de vencimento aparecem em listas distintas. A rotina não soma unidades diferentes nem duplica as tabelas completas das telas especializadas.
- Ordens reutilizam `/api/service-orders` e o helper de fila existente. Concluídas ficam fora dos períodos; sem agendamento permanece separado e não é rotulado como atraso. Após revisão, T7 passou a manter loading, erro e retry próprios para a fonte de OS, sem interpretar a lista inicial vazia do Workspace como consulta concluída.
- Vencimentos usam `/api/due-portfolio` existente com estado `DUE_SOON`; os cinco mais próximos aparecem, com link para a carteira completa. Sem data não é estimada.
- OS e vencimentos têm estados independentes de carregamento, falha/retry e lista vazia, além de layout responsivo. O retry de cada fonte reconsulta somente aquela fonte.

## Hipóteses/limites mantidos

- O escopo segue os registros que a API autenticada já disponibiliza; não foi criado filtro individual ou atribuição de técnico.
- Não foi criado endpoint, regra regulatória, prioridade, total cruzado entre famílias ou contagem total de vencimentos por período.
- A lista mostra no máximo cinco vencimentos carregados por recorte; a carteira existente segue sendo a fonte para consulta completa e filtros.

## Validação observada

- `npm run build` em `frontend/`: passou (Vite compilou 1627 módulos).
- `git diff --check`: passou; somente avisos de conversão LF/CRLF no Windows.
- Nenhum teste de UI manual foi executado.

## Correção T7 após revisão do Fixer

- A consulta de OS agora ocorre no painel e não depende do `orders: []` inicial do Workspace. A área de OS sem agendamento só aparece após uma consulta bem-sucedida.
- As consultas de OS e vencimentos são independentes: uma falha não esconde nem reconsulta a outra.
- Validação da correção: `npm run build` passou (Vite transformou 1627 módulos; exit code 0). `git diff --check` passou (exit code 0); Git mostrou apenas avisos de conversão LF/CRLF em arquivos modificados.
