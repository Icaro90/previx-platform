# Plan — Backend resiliência e retry

## Estado
Análise documental concluída; requer revisão do Designer e consolidação com as demais frentes antes de decidir implementação.

## Estratégia
1. Verificar integrações e dependências remotas que justificariam retries.
2. Inspecionar como o backend trata repetição de comandos, concorrência, conflitos e operações de credenciais.
3. Confrontar recomendações com AWS Builders’ Library e documentação do Resilience4j.
4. Recomendar gates de adoção e métricas/testes necessários; não introduzir biblioteca ou alterar código nesta revisão.

## Priorização
1. P0 — Não adicionar retries genéricos a comandos de gravação. O backend atual não evidencia chamadas remotas; repetição de writes sem idempotência pode duplicar ordens, evidências ou credenciais.
2. P1 — Preservar e ampliar, com testes, idempotência de endpoints de comando onde clientes podem repetir após timeout. O atendimento direto já implementa request ID e replay.
3. P1 — Definir política de timeout e erro transitório por integração no momento em que uma dependência remota for introduzida; limitar retries a uma camada e ao deadline total.
4. P2 — Medir falhas transitórias, latência e tentativas antes de escolher biblioteca/parâmetros. Avaliar retry/circuit breaker/bulkhead em conjunto com SLOs e carga reais.

## Revisão de arquitetura
Solicitar Designer para revisar as recomendações, especialmente o limite entre idempotência de domínio e política de retry de adaptadores, e registrar se não há ajuste arquitetural necessário.
