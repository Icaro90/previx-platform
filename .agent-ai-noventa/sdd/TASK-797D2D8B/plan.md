# Plan

## Estado
Plano v1 para feature/dashboard-queries. Revisão de design registrada em TASK-797D2D8B.

## Estratégia
DT06 aprovado. Somente queries do painel. Restringir por empresa antes de COUNT e LIMIT, negar sem vínculo, preservar ADMIN. Evitar duplicar OS por join de itens e paginar IDs antes de hidratar itens. Preservar ordenação, prazos, limites e DTOs. Sem decisão humana ou pesquisa externa necessária.

O Builder trabalha em backend/src. O Fixer revisa o contrato e valida a entrega antes do PR para main.
