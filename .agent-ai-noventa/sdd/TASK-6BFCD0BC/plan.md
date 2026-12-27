# Plano — Progresso por item

## Estado
T1 completed e T2 ready. O Planner principal deverá lançar o Designer agora. Nenhum código/branch foi alterado; T3/Fixer continuam pending até checkpoint.

## Direção proposta
Resumo expansível por OS mantendo a tabela como camada externa. O detalhe mantém cartões/linhas por item e destaque de ação já habilitada. Não usar etapa como agrupamento principal; trilhas de campo/oficina são distintas.

## Ownership e arquivos propostos para T3
- `frontend/src/themes/service-orders/ServiceOrders.jsx`
- `frontend/src/themes/service-orders/service-orders.css`
- Somente apresentação. Reutilizar `nextWorkflowAction`, `workflowStageLabel`, `workflowModeLabel`, `isCompleted` e handlers existentes como fonte de verdade.
- Não editar modais, API, modelos ou dados; só ampliar ownership após revisão explícita do Designer.

## Dependências e fluxo
1. T1 (Planner) fecha SDD e mensagem persistida de checkpoint, permanecendo running até a conclusão direta.
2. T2 (Designer) revisa spec/plan/task breakdown e checkpoint anterior; confirma ou corrige desenho, critérios, acessibilidade e riscos. Builder fica bloqueado até T2 completed.
3. T3 (Builder) implementa protótipo somente depois da liberação e segue os critérios de aceitação.
4. T4 (Fixer automático da CLI) valida T3 independentemente; não marcar T3 completed sem review aprovada.

## Validação
Fixer cobre build/testes disponíveis e inspeção de estado/ação por item, desktop e viewport estreito. Teste orientado a tarefas com participantes só pode ser declarado caso seja de fato executado; de outro modo, registrar validação técnica e limitação.

## Fontes e limitações
O checkpoint anterior está em `.agent-ai-noventa/sdd/TASK-F0ED6784/designer-checkpoint.md`; não há pesquisa externa necessária para alteração exclusivamente visual. A análise anterior não executou inspeção visual em navegador. A decisão final de expandir automaticamente OS com trabalho pendente permanece fora do escopo.
