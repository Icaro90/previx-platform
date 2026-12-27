# Plano — Backend observability

## Estratégia

Implementar primeiro a coleta embutida do Micrometer fornecida por Spring Boot Actuator, sem assumir que existe Prometheus/OTLP disponível. Medir requests por route template, method e status para fornecer volume e tempos em diagnóstico autenticado. Colocar limite de cardinalidade e proteger os endpoints Actuator em `SecurityConfiguration`, cuja regra final atual libera qualquer rota fora de `/api/**`.

Para logs, inventariar eventos sem diagnóstico atual e fazer alterações pequenas nos pontos de entrada/uso de caso/handler. Separar eventos operacionais (`INFO`), condições recuperáveis ou negações relevantes (`WARN`), falhas não previstas (`ERROR` com exceção) e detalhe de fluxo seguro (`DEBUG`). Evitar logging de cada request e de dados de credenciais, tokens, payloads e PII.

## Pesquisa e arquitetura

- Adicionar `spring-boot-starter-actuator`, com versões geridas pelo plugin Spring Boot 4.2.1 já declarado em `backend/build.gradle`.
- Ativar apenas `health,metrics` se forem necessários os dois; regra explícita para `/actuator/metrics/**` exige ADMIN. Não expor `env`, `configprops`, `beans`, `heapdump`, `loggers`, `mappings`, `conditions` ou `shutdown`.
- Usar o timer automático `http.server.requests` para duração e contagem, com histograma configurado para apoiar distribuição; avaliar `SLO` apenas após definir metas.
- Não incluir registry externo ou tracing bridge, pois não foi observada infraestrutura de exportação nem chamadas remotas.
- Correlação: Designer decide se basta um request-id gerado internamente (MDC + `X-Request-Id`) ou se este escopo deve limitar-se a `traceId` existente; não há dependência Micrometer Tracing no build atual.

## Trabalho e dependências

1. Implementar dependência e propriedades Actuator/Micrometer com whitelist de exposição e regras ADMIN.
2. Implementar logs seletivos nos handlers/fluxos prioritários e convenção segura de níveis; alinhar response/log correlation após Designer.
3. Documentar endpoint, auth e procedimento de medição do baseline.
4. Fixer faz revisão de implementação, segurança das rotas, cardinalidade, logging de segredos e artefatos. Validação executada seguirá as orientações autorizadas na execução.

## Riscos

- Expor métrica pode revelar disponibilidade, rotas e volumes; endpoint deve exigir ADMIN e não ser ativado publicamente.
- Tags de URL devem ser route templates; IDs/query strings causariam cardinalidade alta e possível vazamento.
- Logs `WARN` em rate limit/falhas esperadas podem virar flood; limitar a erros/condições operacionais e não registrar login request por request.
- Sem registry externo, métricas do registry em memória reiniciam junto com a aplicação e não dão histórico. Não alegar monitoramento de produção persistente.
- Request ID do cliente não deve permitir CR/LF/log injection, ser usado como identidade ou ser exposto sem validação.

## Referências

- Spring Boot Metrics: https://docs.spring.io/spring-boot/reference/actuator/metrics.html
- Spring Boot Actuator endpoints/exposure/security: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html
- Spring Boot logging: https://docs.spring.io/spring-boot/reference/features/logging.html
- Spring Boot tracing: https://docs.spring.io/spring-boot/reference/actuator/tracing.html

Acesso às páginas oficiais em 2026-12-27. As referências apoiam métricas HTTP, exposição controlada de endpoints, convenções de log e correlação; não configuram um backend externo que o projeto não possui.
