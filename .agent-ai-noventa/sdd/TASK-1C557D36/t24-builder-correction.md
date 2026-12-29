# T24 — Correção da validação e canonicalização

**Status: implementada; entregue para revisão independente T25.** Sem commit/push.

## Correções

- `duplicateLines()` valida cada linha antes de construir sua chave. Campos inválidos de vendas, como quantidade vazia/não numérica ou preço inválido, permanecem erros por linha e não interrompem prévia, confirmação ou relatório.
- Para clientes, prévia valida o CNPJ pelo método de domínio `CustomerContact.cnpj()` e usa o valor canonicalizado como chave. Comparações contra registros persistidos também canonicalizam os dois valores. O comportamento só remove pontuação/espaço e converte letras para maiúsculas conforme o domínio; não usa matching aproximado.
- Preservadas as proteções de T22: aplicação por linha com `REQUIRES_NEW`, bloqueio de todos os membros de conjuntos duplicados intrarquivo e limite multipart de 10 MB por arquivo / 41 MB por requisição.

## Validação executada

- `backend`: `./gradlew test --tests com.previx.platform.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests` — passou.
- `backend`: `./gradlew test` — passou (`BUILD SUCCESSFUL`, 36 s; Gradle executou testes completos e build frontend).
- Novos testes de integração: quantity/preço inválidos aparecem na prévia, confirmação e CSV de erros sem abortar lote; CNPJ formatado e sem pontuação é duplicado tanto no arquivo quanto contra cadastro persistido.

## Revalidação

T25 deve revisar os dois achados de T23, confirmar que T22 continua coberto e executar a validação completa.
