# Relatório — Backend observability

## Resultado da análise do Planner

**Status:** Designer aprovou com ajustes, Builder implementou e Fixer registrou PASS em revisão estática. Nenhum build ou teste foi executado; a validação de compilação e runtime segue pendente.

O backend não possuía métricas HTTP nem logs de aplicação suficientes para medir os endpoints apontados pela revisão de desempenho. Foi implementado Actuator/Micrometer com endpoint de métricas protegido, instrumentação HTTP automática e logs seletivos nos fluxos de erro/negócio. Não foi encontrada infraestrutura de exportação persistente ou destino de métricas; o baseline atual fica em memória e não constitui monitoramento durável de produção. A revisão independente do Fixer aprovou estaticamente a autorização, cardinalidade, níveis de log e proteção de dados; Java/Spring API e runtime ainda não foram executados.

## Evidências

1. `backend/build.gradle:22-28`: starters de Web MVC, JPA, Flyway, Validation e Security, sem `spring-boot-starter-actuator`, registry Micrometer ou bridge de tracing. A versão Spring Boot 4.2.1 é gerida pelo plugin no build; Actuator starter deve usar a mesma linha de BOM.
2. `backend/src/main/resources/application.properties`: nenhum `management.*` ou `logging.*` configurado.
3. Busca estática em `backend/src/main`: único uso encontrado de logger é `System.getLogger(...).log(INFO, ...)` em `SafeFlywayMigrationStrategy.java:77`; não há `WARN`, `ERROR` ou `DEBUG` de aplicação.
4. `SecurityConfiguration.java:56-75`: a aplicação define cadeia própria e `.anyRequest().permitAll()`. Um endpoint `/actuator/metrics` incluído na exposição web seria anônimo se não receber matchers explícitos de autorização.
5. `ApiExceptionHandler.java:17-57` mapeia validação, not found, conflito, integridade e concorrência a respostas REST sem logging. Falhas esperadas incluem respostas 400/404/409 e não devem ser classificadas automaticamente como erro `ERROR`.
6. `AuthenticationRateLimitFilter.java` retorna 429 sem log. Um WARN por requisição limitada pode sofrer amplificação; qualquer logging aqui precisa evitar IP, credencial e payload e considerar sampling/rate control.

## Recomendação do Designer solicitada

O checkpoint canônico registrado é T2; T7 Builder depende de T2 e T8 Fixer depende de T7. Questões técnicas submetidas:

- É aceitável usar `GET /actuator/metrics/http.server.requests` protegido por `ADMIN` e expor somente `health,metrics`? A regra geral atual libera qualquer rota fora de `/api/**`.
- O baseline deve ativar histogramas de `http.server.requests` sem configurar valores SLO ainda? Tags devem ficar restritas a route template, método, status e outcome, sem IDs/query strings.
- Correlação deve ficar fora do primeiro corte (não há Micrometer Tracing/bridge no build) ou usar request ID interno em MDC/response header? Quais garantias de sanitização e compatibilidade são necessárias?
- Quais eventos de log devem ser adicionados inicialmente e em quais níveis, preservando ausência de logs request-by-request e de conteúdo sensível?

Nenhuma decisão humana é necessária na proposta atual: o endpoint poderá ser protegido por ADMIN e sem exportador externo. Se o Designer entender que acesso de produção exige bind de rede/management port ou destino externo, documentar como bloqueio/etapa de infraestrutura, sem presumir disponibilidade.

## Resultado do checkpoint e implementação

O Designer aprovou com ajustes: expor apenas `health,metrics`; exigir ADMIN em `/actuator/metrics` e subrotas antes do catch-all liberado; ativar o histograma HTTP sem inventar SLO; omitir dados sensíveis e não adicionar tracing distribuído. Para correlação, aprovou UUID gerado pelo servidor em MDC, removido em `finally` e retornado em `X-Request-Id`; IDs recebidos do cliente não são confiáveis.

O Builder implementou o desenho em `builder-report.md`. O Fixer fez revisão independente estática e registrou **PASS** em `fixer-review.md`: métricas usam route template/método/status/outcome; métricas exigem ADMIN; 4xx esperados ficam em DEBUG; 500 inesperado fica em ERROR com stack trace e resposta genérica; WARN de rate limiting é amostrado por endpoint por minuto e não contém IP/payload; não foi adicionado INFO por request.

## Validação e pendência

- `git diff --check` passou, conforme Builder e Fixer.
- Não foram executados build, testes ou runtime. A compatibilidade de compilação com Spring Boot 4.2.1 e a autorização efetiva em runtime ainda precisam ser verificadas antes de considerar o baseline validado operacionalmente.
- A CLI Noventa manteve estado inconsistente (T1 em `review`, tasks duplicadas T3–T6, T7/T8 não refletidas como concluídas). O Fixer evitou registrar um veredito CLI falso; a divergência está detalhada em `tasks.md`/`fixer-review.md`. O SDD, e não o JSON de estado, registra o resultado observado.

T3, T4, T5 e T6 foram registrados por engano como tarefas duplicadas durante o planejamento e marcados como superseded; nenhum Builder nem Fixer iniciou implementação/validação por esses registros. O Builder ativo é T7.

## Taxonomia de log proposta para review

- `INFO`: eventos operacionais não secretos e de baixa frequência (por exemplo, serviço de backup/migração já existente). Evitar logar cada request ou dado de cliente.
- `WARN`: condição que merece atenção operacional mas tem resposta controlada, com cuidado especial para não transformar 401/400/409 rotineiros ou rate limit em flood de log.
- `ERROR`: falha inesperada/5xx, com exceção e contexto técnico necessário; resposta HTTP continua genérica e sem detalhes internos.
- `DEBUG`: diagnóstico temporário de fluxo sem segredo, token, payload, PII ou dados livres. Desabilitado por padrão.

Usar a facade de logging que já vem no ecossistema Spring Boot, sem adicionar framework à toa. Correlation ID ainda aguarda Designer porque a implementação não contém tracing bridge nem contrato de `X-Request-Id` verificado.

## Pesquisa consultada

- Spring Boot Metrics: https://docs.spring.io/spring-boot/reference/actuator/metrics.html — Actuator configura Micrometer e métricas HTTP; consulta em 2026-12-27.
- Spring Boot endpoint exposure/security: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html — endpoints HTTP são exposição controlada e somente health é exposto por padrão; com `SecurityFilterChain` próprio, as regras da aplicação devem cobrir Actuator; consulta em 2026-12-27.
- Spring Boot Logging: https://docs.spring.io/spring-boot/reference/features/logging.html — níveis e configuração; consulta em 2026-12-27.
- Spring Boot Tracing: https://docs.spring.io/spring-boot/reference/actuator/tracing.html — correlação depende da configuração de tracing; consulta em 2026-12-27.

## Limites

Inspeção estática apenas. Não há métricas ou dados de uso para definir histogramas de SLO, baseline numérico, alertas ou retenção. Não foi confirmado um stack externo (Prometheus, OTLP ou APM); nenhum exporter deve ser incluído sem infraestrutura correspondente. Designer e depois Fixer devem verificar se a solução selecionada autentica endpoint de métricas e se os exemplos/logs não registram segredos.
