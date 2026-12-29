# T25 — Revalidação independente da correção T24

**Veredito: reprovado.** Noventa registrou `TASK-1C557D36/T25` como `fail` e abriu T26 (Builder correction) e T27 (Fixer revalidation).

## Correções de T24 verificadas

- `duplicateLines()` valida cada linha antes de formar a chave; testes novos cobrem quantidade vazia e preço inválido em prévia, confirmação e relatório CSV.
- CNPJs pontuados e sem pontuação são canonicalizados pelo método de domínio para detectar repetição no arquivo e contra registro persistido.
- As proteções anteriores continuam: `REQUIRES_NEW` por linha; teste de falha real de persistência mantendo linhas válidas antes/depois; retry sem duplicar; limites multipart 10 MB por arquivo/41 MB por requisição, com teste de CSV de 1,1 MB.
- Autorização ADMIN, escopo por provider/autor/expiração do lote e organização da tela de importação revisados.

## Achado que bloqueia aprovação

Os grupos dependentes ainda não aplicam a canonicalização no vínculo do cliente. `ImportBatchApplicationService.findCustomer()` compara `customerDocument` de entrada literalmente com `CustomerView.document()`, que é armazenado em formato canonicalizado por `CustomerContact.cnpj()`. Exemplo: o cliente existente com `document=04252011000110` não é localizado quando a linha de equipamento/OS/venda fornece `customerDocument=04.252.011/0001-10`; a linha falha como vínculo não encontrado. Canonicalizar os dois valores com `CustomerContact.cnpj()`, sem matching aproximado, e adicionar testes para valores pontuado e sem pontuação em grupos dependentes.

## Validações executadas

- `backend`: `./gradlew test --rerun-tasks` — `BUILD SUCCESSFUL` em 41 s; 8/8 tarefas executadas.
- `frontend`: `npm test` — 41 passaram, 0 falharam.
- `frontend`: `npm run build` — Vite concluído.
- `git diff --check` — passou; avisos somente de conversão LF/CRLF nos arquivos locais de estado do Noventa.

Nenhum código foi alterado pelo Fixer. A revisão não criou arquivos descartáveis.
