# T23 — Revalidação independente da correção T22

**Veredito: reprovado.** Noventa registrou `TASK-1C557D36/T23` como `fail` e abriu T24 (Builder correction) e T25 (Fixer revalidation).

## Correções de T22 verificadas

- Linhas de importação são executadas por bean separado `ImportRowTransaction.run()` com `REQUIRES_NEW`. O teste `importRejectsEveryExactDuplicateAndKeepsValidRowsWhenOtherRowsFail` provoca falha real de persistência por nome acima do limite de coluna e confirma linhas válidas antes e depois.
- O mesmo teste comprova que as duas linhas de um grupo com chave repetida aparecem como duplicadas na prévia, não são persistidas, e retry do lote concluído não duplica a linha válida.
- `application.properties` define `spring.servlet.multipart.max-file-size=10MB` e `spring.servlet.multipart.max-request-size=41MB`. O teste de integração aceita CSV de 1,1 MB.
- Segurança/autorização revisadas: rota ADMIN-only; lote consultado por identificador, provider, autor e validade; casos de uso consultam dados no escopo do provider. Interface revistada para seleção por grupo, mapeamento, modelo XLSX, prévia e relatório de erros.

## Achados que bloqueiam aprovação

1. `ImportBatchApplicationService.duplicateLines()` constrói a chave do grupo `sales` com `Integer.parseInt(quantity)` e `new BigDecimal(unitPrice)` antes de validar a linha. Exemplo mínimo: uma linha de venda com quantidade vazia ou preço `abc` lança exceção ao gerar duplicatas, abortando `preview`, `confirm` e `errorReport` em vez de retornar erro por linha. Validar primeiro e gerar a chave apenas para linhas válidas; adicionar teste cobrindo os três caminhos.
2. O domínio `CustomerContact.cnpj()` canonicaliza CNPJ removendo `./-` e espaços e elevando letras para maiúsculas. O preflight do importador usa o documento original em minúsculas; portanto, a mesma chave em representações distintas não é classificada como duplicata na prévia. A busca por duplicata persistida também compara o texto não canonicalizado, podendo deixar passar cadastro equivalente com pontuação diferente. Usar a canonicalização do domínio, sem fuzzy matching, e cobrir duplicatas existentes e repetidas no arquivo.

## Validações executadas

- Git Bash em `backend`: `./gradlew test` — `BUILD SUCCESSFUL` (35 s; 2 tarefas executadas, 6 up-to-date), incluindo os novos testes de isolamento e upload acima de 1 MB.
- Git Bash em `frontend`: `npm test` — 41 testes passaram, 0 falharam.
- Git Bash em `frontend`: `npm run build` — build Vite concluído.
- `git diff --check` — passou; avisos apenas sobre conversão LF/CRLF nos arquivos de estado do Noventa.

Nenhum código foi alterado pelo Fixer. A revisão não criou arquivos descartáveis.
