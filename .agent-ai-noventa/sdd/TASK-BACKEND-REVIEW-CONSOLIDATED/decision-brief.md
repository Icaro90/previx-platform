# Backend review — síntese para decisão

Data: 2026-12-27  
Base analisada: `main` em `de622de`  
Escopo: arquitetura, organização, resiliência/retry, segurança e desempenho. Revisões estáticas; sem mudanças no produto, builds, testes, benchmark ou verificação de ambiente de produção.

## Resumo executivo

O backend já tem controles importantes: domínio separado de Spring/JPA, JWT com duração padrão de 30 minutos, limitação local das rotas de autenticação, validação de DTOs, idempotência por `requestId` em atendimento direto e concorrência otimista no workflow. A análise não encontrou base para adicionar retry global nem para afirmar lentidão atual.

As decisões mais úteis agora são alinhar a documentação do TTL de JWT, planejar a migração incremental das transações da borda REST preservando atomicidade, e medir os caminhos de leitura antes de alterar paginação, consultas ou índices. Isolamento entre empresas e CORS/headers dependem do modelo de produto e da implantação; os relatórios os mantêm como condições a verificar, não como vulnerabilidades confirmadas.

## Recomendações por prioridade

### P1 — Gate de produto antes de suportar várias empresas

O modelo descrito atualmente é single-prestadora, portanto não foi confirmado um BOLA atual. Antes de habilitar múltiplas empresas, self-service de clientes ou escopos independentes, criar uma matriz de ownership por operação e testes adversariais entre duas contas para listas, leitura, edição, exclusão, grupos, ordens e vendas. Cada acesso deve verificar operação, objeto e tenant no backend. Referência: [OWASP API Security Top 10 2023](https://owasp.org/API-Security/editions/2023/en/).

### P2 — Preservar atomicidade ao reposicionar transações

Há `@Transactional` em controllers REST, incluindo fluxos de escrita em `EquipmentApiController` e `ExtinguisherApiController`. A recomendação é mover a fronteira transacional para o caso de uso, em mudanças pequenas. O POST de criação de cliente também coordena criação e provisionamento de acesso na transação atual; preservar essa atomicidade com orquestração de aplicação e teste de integração antes da migração. A inspeção não demonstrou falha de integridade atual.

### P2 — Medir antes de otimizar consultas e listas

Foram identificados endpoints de coleção sem paginação, consultas adicionais ao mapear ordens e o dashboard carregando todos os extintores antes de limitar a saída. São padrões que podem escalar mal, mas não há métricas, SLOs ou benchmark que comprovem lentidão. Primeiro instrumentar latência/volume, contar consultas, examinar planos com dados representativos e definir limites de página; só então priorizar mudanças de contrato, query ou índice. [Spring Boot/Micrometer](https://docs.spring.io/spring-boot/reference/actuator/metrics.html) oferece métricas e histogramas; [PostgreSQL EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html) permite avaliar planos e tempos reais.

### P2 — Conferir limites de request e respostas no ambiente real

Os DTOs já limitam vários campos/coleções e o upload de evidência possui limite por arquivo. Confirmar o limite total de requests multipart, limites efetivos no container/proxy e quais listas permanecem sem paginação. Testar a resposta de request grande (inclusive 413) no ambiente configurado. A cadeia Spring inspecionada não define explicitamente CORS/headers, mas a aplicação é same-origin e a borda de implantação pode fornecê-los. Verificar as respostas em runtime; manter CORS fechado até existir origem externa concreta. Para autorização, aplicar deny-by-default e validar permissão a cada request conforme [OWASP Authorization Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html).

### P2 — Sincronizar documentação do token

O padrão configurado é 1800 segundos (30 min), enquanto o README informa 3600 segundos. O histórico de produto já escolheu expiração de 30 minutos; se essa decisão continua vigente, corrigir a documentação para 1800 segundos. A divergência por si só não prova erro no runtime.

### P2/P3 — Desacoplar o serviço de aplicação mais amplo aos poucos

`MvpUseCases` e `MvpApplicationService` reúnem operações de várias áreas (serviço com 546 linhas). Considerar dividir por operações/domínios conforme os fluxos forem alterados, preservando adaptadores existentes. `DuePortfolioApplicationService` usa anotações Spring; decidir se a aplicação pode depender do container e aplicar o padrão consistentemente. Adotar primeiro uma verificação automatizada de arquitetura, como ArchUnit; avaliar Spring Modulith apenas se os limites de módulos forem explícitos. [Spring Modulith](https://docs.spring.io/spring-modulith/reference/verification.html) verifica ciclos e acesso a APIs de módulos.

### P3 — Manter retry específico, sem biblioteca global agora

Não foi localizada integração remota no backend Java/Gradle que forneça um alvo para retry. O fluxo de atendimento direto já usa `requestId` para replay idempotente; workflow usa `@Version` e rejeita estado obsoleto com 409; consumo de tokens usa locks. Manter o comportamento atual. Ao adicionar uma integração, definir timeout/deadline, repetir somente falhas transitórias numa única camada, usar backoff exponencial limitado com jitter e exigir idempotência durável para gravações. [AWS Builders’ Library](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/) documenta risco de retry storm e os padrões; [Resilience4j Retry](https://resilience4j.readme.io/docs/retry) descreve predicados e número de tentativas.

### P3 — Manutenibilidade e contrato HTTP

Nomes herdados do scaffold (`DemoTestApplication`, `demo-test`, `com.example.icaro`) podem ser reavaliados após confirmar o nome técnico e dependências. Respostas de erro têm formatos diferentes; definir e testar um contrato comum antes de centralizar handlers, mantendo diferenças necessárias por caso.

## Sequência proposta para decisão

1. Confirmar que o produto segue single-prestadora e que JWT de 30 minutos permanece a regra; alinhar o README.
2. Aprovar instrumentação e um baseline de uso representativo para os principais endpoints, antes de qualquer otimização.
3. Planejar uma fatia de refatoração transacional: um caso de uso por vez, começando por fluxo de escrita de risco conhecido e cobrindo criação/provisionamento de cliente.
4. Definir se os limites atuais de página/request são adequados para o volume esperado; confirmar multipart e headers/CORS na implantação.
5. Deixar isolamento multiempresa como requisito bloqueante antes de lançar esse modelo e retry como decisão por integração futura.

## Evidências e revisão

Relatórios detalhados e reviews independentes ficam nos SDDs:

- Arquitetura: `TASK-E4CC9C85/` (Designer aprovou com a ressalva de preservar atomicidade e teste de integração ao mover transações).
- Resiliência/retry: `TASK-80DD22C8/` (Designer rebaixou ausência de retry a observação P3; estado da CLI Noventa teve inconsistência ao atualizar tarefas).
- Segurança: `TASK-93EB10E9/` (Designer manteve BOLA e CORS/headers como condições dependentes de produto/runtime).
- Desempenho: `TASK-1327CA60/` (Designer reclassificou listas e consultas adicionais para P2 condicional até existir medição).
- Organização/manutenibilidade: `TASK-223A9451/` (Designer tratou TTL como divergência documental/configuração, e rebranding/centralização de erros como decisões condicionais).

Os reports apontam evidências de classes e arquivos. A revisão foi estática e não substitui testes de segurança, análise de dependências/CVEs, medição em produção ou teste de carga. Não foram executados builds nem testes.
