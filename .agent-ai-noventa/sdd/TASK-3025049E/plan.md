# Plan

## Estado
Plano v1 para feature/session-tests. Revisão de design registrada em TASK-3025049E.

## Estratégia
Aprovado. Testar respostas e corpo atrasados via promessas controladas, garantir AbortError sem dados e sem encerrar B, token B na próxima chamada, 401 atual encerra e login não envia bearer. Restaurar fetch e sessão ao final de cada caso. Sem pesquisa externa ou decisão pendente.

O Builder trabalha em frontend/src/shared/api/client.test.js. O Fixer revisa o contrato e valida a entrega antes do PR para main.
