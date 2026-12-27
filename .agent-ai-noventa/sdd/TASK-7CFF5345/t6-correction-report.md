# T6 — Correção do Builder

## Correção aplicada

- Chaves naturais DEMO são verificadas para unicidade; mais de uma linha para a mesma chave interrompe a transação.
- Cliente existente precisa manter o documento DEMO esperado (incluindo a forma já gerada pela primeira execução, sem alterar registros persistidos). Colisão de documento em outro cliente também interrompe a seed.
- Equipamento encontrado por `display_label` valida `customer_id` e `family`.
- Extintor encontrado por serial valida ID compartilhado com equipamento e `customer_id`.
- Ordem encontrada pela nota marcador valida `customer_id` e `type`.
- Grupo encontrado pelo nome marcador valida `customer_id`.
- Desvios geram `IllegalStateException` explícita, antes de criar vínculos seguintes. Toda a carga está na transação de `ApplicationRunner`, então a falha desfaz inserções parciais daquela execução.
- Testes focalizados pré-criam alteração/collision de cliente e chave de equipamento associada a outro cliente/família; ambos esperam falha fechada e verificam que ordens/equipamentos não são vinculados silenciosamente.

## Validação

- `backend\gradlew.bat test --tests '*TestDataSeedRunnerTest'` — passou, 4 testes focados.
- `backend\gradlew.bat bootRun --args="--spring.profiles.active=testdata"` — reinício contra o mesmo arquivo H2 dedicado, com os ownership checks ativados, iniciou com sucesso.
- H2 Shell após o reinício: 20 clientes, 120 equipamentos, 36 OS, 84 itens, 40 vendas, 20 grupos e 426 eventos; não houve crescimento nem perda em relação à execução anterior.
- `git diff --check` sem erros.
- Banco padrão `data/extintores` não foi aberto. O banco dedicado `backend/data/previx-testdata.mv.db` foi preservado.

## Próxima etapa

T6 está em review. Fixer deve revalidar independentemente e registrar o resultado em T7 antes do fechamento de T3.
