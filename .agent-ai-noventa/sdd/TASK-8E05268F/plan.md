# Plan

## Estado
Plano v1 para feature/equipment-requests. Revisão de design registrada em TASK-8E05268F.

## Estratégia
DT04 aprovado. Limitar App.jsx a refreshAll, usar details da listagem completa com objeto vazio se ausente. Preservar proteção por sessão, atualização pós-gravação e consumidores das famílias. Sem GET individual na recarga. Sem decisão humana ou pesquisa externa necessária.

O Builder trabalha em frontend/src/app/App.jsx. O Fixer revisa o contrato e valida a entrega antes do PR para main.
