# T4 — Revisão independente (PASS)

## Comandos e evidências

- Após `npm ci` na worktree isolada, `backend\\gradlew.bat test --tests '*TestDataSeedRunnerTest'` — **BUILD SUCCESSFUL**. Reexecutei após a última ampliação dos testes.
- Cobertura verificada: os 16 pares etapa/modo (8 válidos e 8 inválidos), reparo seletivo de itens DEMO, preservação de itens não-DEMO, idempotência e proteção da URL do banco.
- Iniciei o backend com perfil `testdata` na worktree isolada. `GET /` sem autenticação respondeu 200 e `GET /api/customers` sem autenticação respondeu 401. Login admin via variáveis já configuradas no ambiente respondeu 200; em seguida `GET /api/service-orders` com bearer token respondeu 200 e retornou 36 OS. Não imprimi credenciais nem token.
- Encerrei o processo após as chamadas. Não acessei nem alterei o banco da cópia root/main; todo o trabalho foi no H2 dedicado da worktree.
- `npm ci` apenas instalou dependências locais em `frontend/node_modules`, necessárias ao build; não removi esse diretório.

## Resultado

**PASS — T3 aprovada.** As validações focadas e o endpoint autenticado confirmam as combinações, o reparo seletivo e a leitura das OS com a seed ativa.
