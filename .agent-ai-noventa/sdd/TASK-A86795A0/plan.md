# Plan

## Estado
Plano v1 para feature/direct-service. Revisão de design registrada em TASK-A86795A0.

## Estratégia
Aprovado. POST aditivo restrito às três famílias. Autenticar e validar vínculo e equipamento antes de toda gravação ou repetição. Transação única inclui OS, resultado e chave persistente única por empresa e usuário autenticado. Mesmo conteúdo retorna OS original, mudança com mesma chave retorna 409. Tratar corrida com unicidade no banco e releitura após rollback. Manter chave estável por envio e formulário em falha, distinguir falha de recarga. Sem pesquisa externa ou decisão pendente.

O Builder trabalha em backend/src,frontend/src/app/App.jsx,frontend/src/themes/hydrants. O Fixer revisa o contrato e valida a entrega antes do PR para main.
