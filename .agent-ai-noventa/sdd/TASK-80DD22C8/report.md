# Relatório — Backend resiliência e retry

## Revisão do Designer`r`nAprovado com ajuste de prioridade; ver `designer-review.md`. R1 está classificado como observação/P3.`r`n`r`n## Resumo
A análise não encontrou chamadas remotas no backend Java nem dependência de cliente HTTP, e-mail ou framework de retry. Portanto, não há hoje uma falha de retry configurável para corrigir. Recomendação principal: não adicionar retry/circuit breaker/bulkhead global agora. Ao introduzir uma integração, definir timeout, erros transitórios, deadline, idempotência, limites e telemetria para aquela porta/adaptador, então decidir a biblioteca.

## Achados verificados

### R1 — Sem integração remota observada; retry genérico não tem alvo (observação/P3, confiança alta)
- Evidência: `backend/build.gradle` lista Spring MVC, JPA, Flyway, validação, segurança e H2; não inclui cliente HTTP nem Resilience4j. A busca no `backend/src/main/java` por `RestClient`, `WebClient`, `RestTemplate`, Feign, Java `HttpClient`, SMTP e tarefas agendadas não encontrou usos.
- Efeito: introduzir infraestrutura de retry hoje adicionaria configuração e superfície operacional sem uma dependência transitória observada.
- Recomendação: não adicionar biblioteca/política global com base apenas em expectativa. Refazer esta decisão quando integrações externas ou métricas de falha demonstrarem necessidade.
- Limite: busca em fonte não prova ausência de integrações fora do repositório nem de chamadas escondidas por outras abstrações; não há inventário de ambiente de produção.

### R2 — Atendimento direto já tem repetição idempotente por request ID (observação/P3, confiança alta)
- Evidência: `DirectServiceUseCase.Command` contém `UUID requestId`; `DirectServiceApplicationService.register()` procura replay antes de abrir nova ordem (`application/DirectServiceApplicationService.java`); `DirectServiceConfiguration` executa gravação transacional e, em conflito de unicidade, lê replay após rollback (`adapter/config/DirectServiceConfiguration.java`, linhas 17–27); `DirectServiceJpaAdapter` persiste chave por cliente/ator/request ID.
- Efeito: clientes podem recuperar o mesmo recibo quando repetem este comando com os mesmos dados; uma reutilização com conteúdo diferente vira conflito de negócio.
- Recomendação: manter esse padrão explícito para comandos que precisam tolerar retransmissão; validar persistência da chave e do resultado na mesma transação. Não generalizar o catch de conflito como retry de falha transitória.

### R3 — Concorrência de workflow usa controle otimista e resposta de conflito (prioridade P2, confiança alta)
- Evidência: `ServiceOrderItemJpaEntity` declara `@Version` na linha 50. `ApiExceptionHandler` mapeia conflito otimista para HTTP 409 (linhas 52–55). `ServiceOrderWorkflowApiTest.concurrentTransitionsOnSameItemAllowOneAndRejectStaleCompetitor` força corrida e verifica uma transição aceita e uma recusada (linha 119 em diante).
- Efeito: backend rejeita estado obsoleto em vez de repetir automaticamente uma transição com estado potencialmente alterado.
- Recomendação: manter fail-fast com 409 e orientar cliente a recarregar o estado antes de nova ação. Retry automático de transição não é seguro sem nova leitura e revalidação das regras de domínio.

### R4 — Operações de token usam locks e consumo único (prioridade P2, confiança alta)
- Evidência: `AccountAccessJpaAdapter` usa buscas `ForUpdate` para token, usuário e pedido de reset (`issuePasswordReset`, `issueFirstAccess`, `consumeToken`) e valida expiração/consumo antes de modificar estado.
- Recomendação: não repetir consumo de token cegamente; após conflito, retornar resultado sem sucesso ou reler o estado por fluxo explícito. Não mascarar falhas de banco como sucesso idempotente.

## Política recomendada se surgir integração remota
1. Cada chamada interprocessos deve ter timeout explícito, alinhado ao orçamento/deadline da requisição e à latência observada do downstream.
2. Retry somente para classes transitórias explícitas; não repetir validação, autorização ou erros permanentes. Definir máximo de tentativas incluindo chamada inicial.
3. Aplicar capped exponential backoff com jitter e orçamento de tentativas; retry em uma única camada para evitar amplificação. Registrar tentativas e resultados.
4. Writes precisam de idempotency key durável ou operação naturalmente idempotente antes de retry; timeout não prova que o servidor remoto não aplicou o efeito.
5. Só incluir circuit breaker/bulkhead/rate limit se o padrão de chamadas e dados de saturação/SLO justificarem; estes recursos não substituem timeout ou idempotência.
6. Definir teste de integração/contrato que injete timeout e erro transitório, valide limite e deadline, e demonstre ausência de duplicação. Isso é critério para uma implementação futura; não foi executado nesta tarefa.

## Referências consultadas
- AWS Builders’ Library, “Timeouts, retries, and backoff with jitter”: https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/ — orienta timeouts explícitos, retries transitórios, backoff/jitter, risco de retry storm e idempotência. Consulta informada pela Planner em 2026-12-27.
- Resilience4j Retry docs: https://resilience4j.readme.io/docs/retry — documentação de limites de tentativa e predicados configuráveis. Consulta informada pela Planner em 2026-12-27.

## Validação e limites
- Revisão estática por busca/leitura; nenhum teste ou build foi executado, pois esta entrega é análise documental.
- Recomendações não definem números de timeout/backoff: faltam SLOs, percentis de latência, volume e dependências do ambiente alvo.
- A decisão final deve ser consolidada com as frentes de arquitetura, segurança, desempenho e observabilidade; Designers ainda precisam revisar este parecer.

