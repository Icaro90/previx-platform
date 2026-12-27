# Plan — Desempenho do backend

## Abordagem

1. Inspecionar controllers, ports, serviços de aplicação, adaptadores JPA, repositories e migrações.
2. Mapear consultas ilimitadas, paginação, consultas adicionais por item e filtros de busca.
3. Verificar configuração de observabilidade e banco. Distinguir índices explícitos de índices criados por constraints.
4. Classificar achados por prioridade e confiança. Não recomendar índices específicos sem `EXPLAIN`/`ANALYZE` de carga representativa.
5. Registrar recomendações que possam ser validadas depois: contagem de queries, latência p50/p95/p99, linhas lidas/devolvidas, memória e payloads.
6. Solicitar checkpoint de Designer para revisar prioridades, riscos de contrato e recomendações de medição.

## Fora do escopo

- Implementar otimizações, alterar APIs ou esquema, escolher banco de produção, configurar métricas no ambiente, executar testes, benchmark ou migrações.

## Fontes consultadas

- PostgreSQL, `Using EXPLAIN`: https://www.postgresql.org/docs/current/using-explain.html (acesso em 2026-12-27). Base para validar planos e cardinalidade antes de propor índices.
- Spring Boot, `Metrics`: https://docs.spring.io/spring-boot/reference/actuator/metrics.html (acesso em 2026-12-27). Referência para instrumentação via Micrometer, métricas de runtime e distribuições.
- Spring Boot, `Observability`: https://docs.spring.io/spring-boot/reference/actuator/observability.html (acesso em 2026-12-27). Referência para correlação de métricas e tracing.

## Validação

Revisão estática de código/configuração e conferência de caminhos/linhas. Nenhum teste ou benchmark foi executado.
