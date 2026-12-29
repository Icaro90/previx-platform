# T22 — Correção da importação

**Status: implementada; entregue para revisão independente T23.** Sem commit/push.

## Correções

1. Cada linha aceita é executada por `ImportRowTransaction.run()` em uma transação `REQUIRES_NEW`. Uma falha captura e reverte apenas a transação daquela linha; o processamento segue e a transação do lote pode persistir o relatório final e o resultado concluído para retries.
2. A prévia calcula chaves determinísticas por grupo e classifica todas as linhas válidas que compartilham uma chave como duplicadas. Nenhuma linha desse conjunto é aplicada. A confirmação repete a validação do arquivo e mantém a verificação contra registros já persistidos.
3. `application.properties` define `spring.servlet.multipart.max-file-size=10MB` e `spring.servlet.multipart.max-request-size=41MB`, permitindo até quatro grupos de 10 MB com o envelope multipart.

## Validação executada

- `backend`: `./gradlew test --tests com.previx.platform.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests` — passou.
- `backend`: `./gradlew test` — passou.
- `frontend`: `npm test` — 41 testes passaram.
- `frontend`: `npm run build` — passou.
- `git diff --check` — passou; apenas avisos LF/CRLF dos arquivos locais do estado Noventa.
- Novos testes de integração: cada membro de um conjunto duplicado aparece como bloqueado na prévia e nenhum é aplicado; uma linha cujo nome excede a coluna do banco provoca falha de persistência, mas as linhas válidas antes/depois são confirmadas; retry mantém resultado idempotente; CSV acima de 1 MB (1,1 MB) é aceito dentro do limite configurado.

## Limites conhecidos para T23

- T23 deve revisar a canonicalização das chaves duplicadas e reexecutar validações conforme os critérios de T21, incluindo a falha real de persistência coberta pelo teste.
