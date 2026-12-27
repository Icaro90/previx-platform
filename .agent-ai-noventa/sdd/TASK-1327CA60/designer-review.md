# Designer Review — TASK-1327CA60

## Parecer

**Aprovado com ajuste de prioridade e sequência.** A análise está bem delimitada como revisão estática: identifica padrões concretos no código, mas não afirma latência, saturação ou custo de banco sem métricas. Não há decisão de arquitetura ou produto necessária para esta etapa.

## Revisão dos achados

1. **Rotas de lista sem limite:** a evidência de materialização integral está clara. Como não há cardinalidade, contrato de consumo nem SLO de produção, recomendo rebaixar o P1 para **P2 condicional à escala** até haver volume ou meta que justifique urgência. A recomendação de paginação deve inventariar consumidores, definir compatibilidade e preservar filtros/ordenação antes da mudança.
2. **Consultas adicionais por ordem:** o mapeamento de cada ordem busca itens e, quando há itens, eventos em lote por ordem. Isso comprova crescimento aproximado de consultas por ordem na lista completa, sem comprovar impacto atual. Tratar junto da paginação/projeção resumida como **P2 condicional**, medindo número de statements por request e custo em dados representativos.
3. **Dashboard:** o código carrega todos os extintores visíveis e percorre-os para contagens e vencimentos; o limite de 12 é aplicado apenas à lista final. A descrição é precisa. Manter a recomendação de medir por cardinalidade e, se necessário, usar consultas agregadas/projeções com teste de equivalência das regras.
4. **Busca textual:** a consulta usa `locate(lower(...))` em vários campos. O risco sobre uso de índice está corretamente qualificado; não escolher índice nem trocar semântica de busca antes de confirmar banco alvo, plano e distribuição.
5. **Instrumentação:** a ausência encontrada é limitada ao build/configuração/fontes consultadas, não prova ausência de observabilidade externa. A sequência proposta — definir sinais e baseline antes de otimizar — é adequada. Proteção de endpoints e cardinalidade de tags devem fazer parte da decisão operacional.
6. **Índices:** manter como P3/medição. A lista de índices explícitos em migrations não prova falta de índices efetivos porque constraints e schema implantado podem adicionar outros.

## Ajustes solicitados ao Planner

- Registrar os dois P1 como P2 condicionais enquanto não houver dados de volume, SLO ou evidência de impacto no ambiente real; preservar a constatação técnica de consultas e coleções sem limite.
- Apresentar primeiro a coleta de baseline e inventário de contratos; depois priorizar paginação e projeção de ordens com compatibilidade. Índices e mecanismo de busca ficam dependentes de plano real.
- Registrar que banco destino, volumes esperados, consumidores das rotas e observabilidade de produção permanecem desconhecidos.

## Evidência desta revisão

Revisei `report.md`, `plan.md`, `tasks.md`, `ServiceOrderJpaAdapter`, `MvpApplicationService`, `EquipmentJpaRepository`, `application.properties` e `build.gradle` da branch de revisão. A implementação evidencia os padrões descritos. Não executei build, testes, benchmark, queries ou acesso a ambiente de produção.

## Referências

- PostgreSQL `EXPLAIN`: https://www.postgresql.org/docs/current/using-explain.html — aplicável se PostgreSQL for confirmado como banco destino.
- Spring Boot Metrics: https://docs.spring.io/spring-boot/reference/actuator/metrics.html — referência de instrumentação Micrometer.
- Spring Boot Observability: https://docs.spring.io/spring-boot/reference/actuator/observability.html — referência para métricas e tracing.

## Estado

Checkpoint Designer concluído. O Planner pode atualizar prioridades e fechar os artefatos de análise. Nenhuma implementação foi autorizada ou realizada nesta frente.
