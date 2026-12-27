# Plan

## Estado
Plano v1 para feature/equipment-pages. Revisão de design registrada em TASK-70C4E942.

## Estratégia
DT05 aprovado. Consulta aditiva paginada só na tela Equipamentos. Manter endpoint completo e refreshAll para demais fluxos. Mesmo escopo autenticado e filtros em dados e total, restringir antes de paginar, ordenar com ID de desempate e limitar tamanho. Reiniciar página nos filtros, ignorar respostas obsoletas e recarregar após gravações. Sem decisão humana ou pesquisa externa necessária.

O Builder trabalha em backend/src,frontend/src/themes/equipment,frontend/src/shared/api. O Fixer revisa o contrato e valida a entrega antes do PR para main.
