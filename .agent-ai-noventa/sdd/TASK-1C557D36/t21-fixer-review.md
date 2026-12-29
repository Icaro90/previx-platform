# T21 — Revisão independente da importação (T20)

**Veredito: reprovado.** A CLI do Noventa registrou `TASK-1C557D36/T21` como `fail`, abriu a correção Builder T22 e a revalidação Fixer T23.

## Evidências verificadas

- `backend`: `./gradlew test` — `BUILD SUCCESSFUL` (saída incluiu build Vite; Gradle indicou tarefas de teste `UP-TO-DATE`).
- `frontend`: `npm test` — 41 testes passaram, 0 falharam.
- `frontend`: `npm run build` — build Vite concluído.
- `git diff --check` — passou; Git emitiu somente avisos de conversão LF/CRLF nos arquivos de estado do Noventa.
- Autorização: `SecurityConfiguration` exige `ADMIN` para `/api/imports/**`, e `ImportBatchApplicationService.adminScope()` aplica a mesma barreira na aplicação.
- Escopo tenant: o lote é consultado por `id + providerId + createdBy + expiresAt`; as operações de negócio derivam `TenantScope` e usam casos de uso já escopados ao provider.
- O teste existente cobre USER 403, importação CSV simples por ADMIN, repetição sequencial de lote concluído sem duplicação e download de modelo XLSX.

## Achados que bloqueiam aprovação

1. `ImportBatchApplicationService.confirm()` envolve o processamento inteiro em uma única transação e captura exceções de persistência por linha. Adapters JPA participam da transação externa. Se uma falha de constraint marcar essa transação como rollback-only, a captura não garante que as linhas válidas e o resultado do lote sejam confirmados; o commit pode reverter o lote inteiro. O processamento precisa isolar cada linha de modo que uma falha não invalide as demais, mantendo uma gravação final do relatório e retries seguros.
2. `duplicate()` só compara cada linha com dados persistidos; não faz pré-validação determinística das chaves duplicadas dentro dos próprios arquivos/grupos. O lote precisa classificar esses conflitos na prévia, antes da confirmação, sem sobrescrever dados existentes.
3. O controller anuncia limite de 10 MB, mas não há configuração `spring.servlet.multipart.max-file-size` / `max-request-size` nos recursos. O limite multipart padrão do Spring pode rejeitar arquivos antes do controller; alinhar a configuração com o limite anunciado e cobrir o comportamento.

## Cobertura ainda necessária na correção

Os testes atuais não exercitam importação XLSX, rejeição de fórmula, MIME/limites, relatório de linhas com erro, conflito duplicado dentro do arquivo ou acesso a lote por outro tenant/usuário. T22 deve acrescentar regressões relevantes para os defeitos acima; T23 deve reexecutar as validações após a correção.

Nenhum código foi alterado pelo Fixer. A validação não criou arquivos descartáveis.
