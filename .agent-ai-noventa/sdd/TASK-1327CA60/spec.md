# Specification — Desempenho do backend

## Solicitação

Inspecionar o backend Previx para identificar oportunidades de desempenho e capacidade em consultas, paginação, acesso a dados, índices, payloads e observabilidade. Esta execução é uma revisão estática: não altera código, banco, configuração de runtime nem executa testes ou benchmarks.

## Critérios de análise

- Cada achado deve apontar evidência no repositório, impacto plausível, prioridade e confiança.
- Separar comportamento comprovado de risco dependente de volume, ambiente ou plano do banco.
- Não alegar que há lentidão em produção sem métricas. Onde faltarem dados, recomendar instrumentação e uma medição representativa.
- Preservar o domínio e os ports da arquitetura hexagonal; qualquer mudança futura deve começar no contrato de persistência e ser validada no banco de destino.

## Contexto e limites conhecidos

- Backend Java 21, Spring Boot 4.2.1, Spring Data JPA e Gradle.
- `application.properties` usa H2 em arquivo; não foi observado perfil de banco de produção.
- Há paginação em `/api/equipment/page`, com `size` limitado de 1 a 100. Algumas outras leituras retornam listas completas.
- Não há Actuator/Micrometer nem métrica de queries identificada na configuração inspecionada.

## Resultado esperado

Relatório com achados de capacidade ordenados, evidência e ações propostas, incluindo medições necessárias para decidir o que implementar.
