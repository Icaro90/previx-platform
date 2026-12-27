# Revisão do Designer — Backend resiliência e retry

**Execução:** `TASK-80DD22C8`  
**Decisão do checkpoint:** aprovado com ajuste de prioridade  
**Data:** 2026-12-27

## Resultado

A recomendação arquitetural está aprovada: não adicionar retry, circuit breaker ou bulkhead global sem uma integração remota concreta e evidência de falhas transitórias. A análise separa bem estado/idempotência de domínio da política de repetição nos adaptadores, e não presume que timeout significa ausência de efeito.

## Revisão das evidências

- O relatório comprova uma base Spring MVC/JPA sem cliente HTTP, SMTP ou Resilience4j declarado e não encontrou chamadas remotas no código inspecionado. Isso sustenta “nenhum alvo de retry observado no backend”, sem provar que o ambiente de produção não contém integrações externas fora deste repositório.
- A chave de replay do atendimento direto combina cliente, ator e `requestId`. A configuração transacional lê o replay após conflito de unicidade e rollback; isso dá suporte à recomendação de preservar idempotência nessa operação. Não generalizar o tratamento de conflito para outras falhas está correto.
- `@Version` e o mapeamento de conflito para HTTP 409 justificam rejeitar transições concorrentes obsoletas em vez de repetir automaticamente a mutação.
- Os locks de token e verificações de expiração/consumo justificam tratar consumo como operação stateful, sem retry cego.

## Ajuste solicitado ao Planner

Rebaixar **R1** de **P1** para **observação/P3** (ou registrar como contexto sem prioridade de risco). A ausência de integração no código é uma constatação, mas não representa uma falha operacional atual nem pede trabalho corretivo; o texto já recomenda não adicionar infraestrutura. Manter a decisão “não implementar retry global” no resumo e no plano como guardrail, sem classificar a ausência de retry como risco P1.

O restante do parecer pode permanecer sem alteração. A política futura é proporcional: timeout/deadline, predicados de falha transitória, limite de tentativas, backoff exponencial limitado com jitter, uma camada de retry, telemetria, e idempotência durável para writes. Os números ficam deliberadamente pendentes de SLO, distribuição de latência e dependência reais.

## Referências

As referências já listadas pelo Planner são pertinentes e suportam as recomendações: AWS Builders’ Library, https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/; Resilience4j Retry, https://resilience4j.readme.io/docs/retry. Esta revisão checou coerência com o código local; não foi necessária nova pesquisa externa.

## Validação

Revisão estática dos artefatos SDD e dos pontos de código citados (`DirectServiceApplicationService`, `DirectServiceConfiguration`, `DirectServiceJpaAdapter`, `ServiceOrderItemJpaEntity`, `ApiExceptionHandler` e `AccountAccessJpaAdapter`). Nenhum build ou teste foi executado.
