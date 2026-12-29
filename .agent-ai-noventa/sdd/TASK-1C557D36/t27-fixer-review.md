# T27 — Revalidação independente da correção T26

**Veredito: aprovado.** Noventa registrou `TASK-1C557D36/T27` como `pass`.

## Critérios revisados

- `findCustomer()` canonicaliza `customerDocument` e o documento persistido via `CustomerContact.cnpj()` antes de comparar; não faz fuzzy matching.
- Teste end-to-end cria um cliente com CNPJ canônico e importa equipamento, ordem de serviço e venda usando a forma pontuada do mesmo CNPJ; as três linhas retornam `imported`.
- Linhas de venda com quantidade/preço inválidos permanecem erros por linha na prévia, confirmação e relatório CSV.
- Pré-validação bloqueia todos os membros de duplicatas de CNPJ no arquivo; documentos canonicalizados também são comparados com cadastros existentes.
- `REQUIRES_NEW` preserva linhas válidas antes/depois de uma falha de persistência e retry de lote concluído não duplica dados.
- Multipart configurado para 10 MB por arquivo e 41 MB por requisição; teste de CSV de 1,1 MB passa.
- ADMIN-only, escopo do lote por tenant/autor/expiração, seleção de grupos, mapeamento, modelos XLSX e relatório de erros revisados.

## Validações executadas

- `backend`: `./gradlew test --rerun-tasks` — `BUILD SUCCESSFUL` em 40 s, 8/8 tarefas executadas.
- `frontend`: `npm test` — 41 testes passaram, 0 falharam.
- `frontend`: `npm run build` — Vite concluído.
- `git diff --check` — passou; avisos apenas sobre LF/CRLF nos arquivos de estado do Noventa.

O Fixer não alterou código. Nenhum arquivo descartável foi criado.
