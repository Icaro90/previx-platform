# T26 — Canonicalização de cliente nas dependências

**Status: implementada; entregue para revisão independente T27.** Sem commit/push.

## Correção

- `findCustomer()` compara `customerDocument` de equipment, service-orders e sales usando `CustomerContact.cnpj()` em ambos os lados. O valor persistido já é canônico; o arquivo pode vir pontuado. A correspondência é exata após a normalização do domínio, sem fuzzy matching.
- Linhas desses três grupos validam o CNPJ via domínio antes de tentar resolver dependências; CNPJ inválido continua como erro da própria linha.
- A cadeia de importação e os limites anteriores foram preservados: equipamento pode ser vinculado pelo CNPJ formatado, OS usa esse equipamento e venda usa o mesmo cliente.

## Validação

- `backend`: `./gradlew test --tests com.previx.platform.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests` — passou.
- `backend`: `./gradlew test` — passou (`BUILD SUCCESSFUL`, 34 s; suíte completa e build frontend).
- Novo teste de integração: cria cliente com CNPJ canonicalizado e importa equipment, service-order e sale cujos arquivos trazem o CNPJ pontuado; os três resultados são `imported`.

T27 deve revisar o achado de T25 e executar a suíte completa.
