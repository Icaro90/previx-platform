# Plan

## Estado
Plano v1 para feature/noventa-ci. Revisão de design registrada em TASK-A23854D7.

## Estratégia
Aprovado. Workflow dedicado a pull_request para main com paths da CLI e próprio workflow e workflow_dispatch, contents read, sem segredos, runner Node compatível, npm ci e npm test no diretório da CLI usando lockfile local. Sem pesquisa externa ou decisão pendente.

O Builder trabalha em .github/workflows/noventa-validation.yml. O Fixer revisa o contrato e valida a entrega antes do PR para main.
