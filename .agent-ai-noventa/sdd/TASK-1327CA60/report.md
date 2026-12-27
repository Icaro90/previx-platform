# Report — Desempenho do backend

## Escopo e evidência

Revisão estática do código na branch `feature/backend-architecture-review`, derivada da `main` disponível no início da execução. Nenhum teste, benchmark ou consulta de banco foi executado. Portanto, os achados indicam risco de escalabilidade e oportunidades de medição, não lentidão observada.

## Achados

### P2 — Leituras de carteira e ordens podem materializar coleções inteiras

- **Evidência:** `backend/src/main/java/com/example/icaro/demo/test/extinguisher/adapter/in/rest/EquipmentApiController.java:33-47` expõe `/api/equipment` que retorna `List` e `/api/equipment/page` separado. `MvpApplicationService.java:253` usa `findAll(...)` para a rota sem página; `EquipmentJpaAdapter.java:29-31` busca a lista toda. O mesmo padrão aparece em `/api/service-orders` (`ExtinguisherApiController.java:91-92`; `ServiceOrderJpaAdapter.java:41-43`), `/api/extinguishers` (`ExtinguisherApiController.java:69-71`; `ExtinguisherJpaAdapter.java:29-30`) e `/api/sales` (`ExtinguisherApiController.java:132-133`; `SaleJpaAdapter.java:22-23`).
- **Impacto:** resposta, entidades e mapeamentos crescem com o conjunto completo do tenant ou do administrador. Pode aumentar latência, memória e tráfego à medida que carteira/histórico crescem.
- **Prioridade/confiança:** P2 condicional a crescimento; confiança alta sobre materialização sem limite, baixa sobre impacto atual (sem volume, SLO ou métricas).
- **Recomendação:** medir cardinalidade e tamanhos de resposta; migrar leituras de listas para paginação/limites graduais, mantendo contratos consumidores compatíveis. Definir paginação também no port de aplicação para que não se limite apenas o controller.

### P2 — Listagem de ordens faz consultas adicionais por ordem

- **Evidência:** `ServiceOrderJpaAdapter.java:41-43` carrega todas as ordens antes de mapear. `mapOrder(entity)` em `:82-83` consulta itens para cada ordem; `mapOrder(..., itemEntities)` em `:87-90` busca eventos de workflow daquele conjunto. O caminho da lista completa, portanto, faz uma leitura inicial mais consultas em série por ordem, mesmo quando não há eventos.
- **Impacto:** custo de ida ao banco cresce aproximadamente com o número de ordens, mais o volume de itens/eventos. É um padrão N+1 por ordem demonstrável no fluxo; não é prova de latência atual.
- **Prioridade/confiança:** P2 condicional a histórico crescente; confiança alta no número de chamadas adicionais do caminho, sem impacto medido.
- **Recomendação:** medir consultas por request e latência nessa rota. Para listagem, avaliar projeção resumida/paginada que evite hidratar itens e histórico; para detalhe, buscar itens/eventos em lote por IDs, mantendo a semântica do agregado.

### P2 — Dashboard carrega extintores e agrega vencimentos na aplicação

- **Evidência:** `MvpApplicationService.java:367-384` carrega todos os extintores visíveis, filtra aposentados, calcula contagens e monta/sort os vencimentos em memória; somente depois limita a lista exibida a 12 (`:391`).
- **Impacto:** o tamanho da resposta é limitado, mas o trabalho e objetos carregados não; custo linear no total de extintores visíveis.
- **Prioridade/confiança:** P2 condicional a volume; confiança alta sobre processamento integral.
- **Recomendação:** observar latência e heap do dashboard por cardinalidade. Se relevante, mover filtros/contagens e seleção dos próximos itens para consultas agregadas/projeções limitadas. Não duplicar nem alterar regra de vencimento sem teste de equivalência.

### P2 — Busca textual paginada usa `locate(lower(...))` em campos múltiplos

- **Evidência:** `EquipmentJpaRepository.java:16-27` aplica `locate(lower(:search), lower(coalesce(...)))` em identificador/label, localização, nome do cliente e família, com filtros opcionais e ordenação por ID.
- **Impacto:** uma busca por substring em várias colunas pode exigir varredura de muitos registros; índices B-tree comuns podem não servir para essa forma de busca. O resultado real depende do banco e da distribuição.
- **Prioridade/confiança:** P2 condicional; confiança alta sobre expressão da consulta, baixa sobre custo sem plano.
- **Recomendação:** coletar planos e tempos por busca vazia/termo curto/termo seletivo no banco de destino. Só então decidir entre pesquisa prefixada, índice adequado ao banco ou uma projeção de busca.

### P2 — Cobertura de métricas de aplicação/banco não foi observada

- **Evidência:** `backend/build.gradle` não declara Actuator/Micrometer. `backend/src/main/resources/application.properties` não configura exportação/observabilidade; o repositório pesquisado não contém `MeterRegistry`, `ObservationRegistry` ou instrumentação `@Timed`/`@Observed`.
- **Impacto:** falta evidência operacional para priorizar otimizações e detectar regressões de latência, contagem de queries, pool/recursos e erros. Não se conclui que logs/monitoramento externos não existam.
- **Prioridade/confiança:** P2; confiança alta apenas quanto a ausência de instrumentação encontrada no código/configuração revisados.
- **Recomendação:** antes de alterar hot paths, selecionar SLI de requests e consultas com métricas Micrometer/Actuator ou solução equivalente, incluindo distribuição p95/p99, volume, erros e correlação por rota. Proteger endpoints operacionais e evitar tags de alta cardinalidade.

### P3 — Migrações incluem poucos índices explícitos; adequação dos demais depende do banco e das consultas

- **Evidência:** busca nas migrações `V1`–`V9` encontrou índices explícitos em `V8__service_order_item_workflow.sql:18-19` e `V9__service_order_item_evidence.sql:15-16`. O esquema tem buscas recorrentes por colunas de FK, filtros e ordenação nos repositories citados acima.
- **Impacto:** sem índices adequados, consultas de carteira/histórico podem escanear mais linhas; não é possível afirmar que faltam índices efetivos sem inspecionar constraints/schema no banco destino e `EXPLAIN ANALYZE`.
- **Prioridade/confiança:** P3 como trabalho de medição; confiança alta na enumeração de índices explícitos nas migrações lidas, baixa sobre benefício de índices candidatos.
- **Recomendação:** documentar o banco alvo, capturar schema real e planos com dados representativos. Criar índices só quando o plano, seletividade e workload mostrarem benefício; incluir custo de escrita e manutenção na avaliação.

## O que já está bem encaminhado

- `/api/equipment/page` possui limite de 100 e validação explícita de página/tamanho em `MvpApplicationService.java:258-269`.
- A listagem paginada usa `PageRequest` e projeção de busca configurada no repositório.
- A configuração define `spring.jpa.open-in-view=false` e `ddl-auto=validate`, o que reduz consulta tardia após a camada de persistência e evita alteração implícita do schema no perfil padrão (`application.properties:5-6`).
- Consultas de ordens recentes do dashboard já aplicam limite via `PageRequest.of(0, limit)` em `ServiceOrderJpaAdapter.java:104-107`.

## Sequência recomendada para decisão

1. Registrar ambiente e banco alvo (H2 local versus destino de produção), volumes esperados e endpoints mais usados.
2. Medir latência/payload/consultas por rota; capturar baseline de dashboard, equipamento, ordem e vendas.
3. Corrigir primeiro paginação de leituras completas e consultas por ordem, com compatibilidade de contrato.
4. Comparar planos antes/depois em banco e dados representativos; só então adicionar índices ou alterar busca.
5. Definir metas de latência e alertas a partir do baseline, não de números presumidos.

## Fontes

- PostgreSQL `Using EXPLAIN`: https://www.postgresql.org/docs/current/using-explain.html — usar plano e linhas reais para validar consultas/índices. A documentação é aplicável diretamente apenas se PostgreSQL for o banco de destino.
- Spring Boot `Metrics`: https://docs.spring.io/spring-boot/reference/actuator/metrics.html — Micrometer e métricas de aplicação.
- Spring Boot `Observability`: https://docs.spring.io/spring-boot/reference/actuator/observability.html — métricas/traces e integração de observabilidade.

## Estado

Revisão independente do Designer concluída: manter as consultas adicionais por ordem e as leituras sem limite em P2 condicional até haver volume, SLO e impacto medido; manter o padrão atual do dashboard e instrumentar/usar EXPLAIN antes de indexar ou mudar contratos. Nenhum código foi alterado e nenhum teste/benchmark foi executado.
