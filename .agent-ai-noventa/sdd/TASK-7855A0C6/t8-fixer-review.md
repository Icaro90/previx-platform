# Fixer revalidation — Rotina operacional

## Resultado

**Pass — T7 corrigiu o bloqueio reportado em T4.** A rotina agora carrega OS com consulta própria a `/api/service-orders`; `RoutinePanel` mantém estados separados para OS e vencimentos. Durante carga mostra `Carregando`; após erro mostra mensagem e retry; só mostra a lista vazia e a faixa sem agendamento após resposta bem-sucedida. O retry de OS altera somente `orderRefresh`; o retry de vencimentos altera somente `refresh`.

## Revisão dos critérios

- A decisão confirmada está refletida no código: Hoje, próximos 7 dias e próximos 30 dias como janelas móveis.
- OS e vencimentos permanecem separados, com itens limitados a cinco e links às telas de origem.
- OS concluídas ficam fora das listas operacionais; OS sem data aparecem em seção de planejamento somente após a consulta ter sucesso.
- Vencimentos usam `/api/due-portfolio?status=DUE_SOON&page=0&size=100`. O backend verifica `TenantScopePort.currentScope()` antes de devolver registros; a tela mantém a carteira completa como destino para consulta.
- O CSS empilha listas e controles abaixo de 760px. A revisão de responsividade foi estática; não houve sessão visual manual em navegador.

## Validação independente

- `npm run build` em `frontend/`: **passou**, Vite compilou 1627 módulos.
- `node --test` em `frontend/`: **passou**, 41 testes.
- `git diff --check`: **passou**, apenas avisos de conversão LF/CRLF do Windows.

## Limitações e limpeza

- Não executei teste visual manual nem simulação de falha de rede em navegador. Os estados de erro/retry foram verificados por inspeção do fluxo implementado.
- Não criei arquivos temporários de validação. Os artefatos existentes do projeto/build foram mantidos.
