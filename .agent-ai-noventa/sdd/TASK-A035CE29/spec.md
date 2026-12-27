# Specification — Combinações válidas do workflow testdata

## Solicitação original

Corrigir massa testdata para que `workflow_stage` e `execution_mode` sejam compatíveis, reparar somente fixtures DEMO já persistidas no H2 de demonstração e impedir que `GET /api/service-orders` gere 500 após reiniciar o banco H2 persistente.

## Regras de domínio confirmadas

- `FIELD` combina somente com `SCHEDULED`, `IN_PROGRESS` e `FIELD_COMPLETED`.
- `WORKSHOP` combina somente com `AWAITING_COLLECTION`, `COLLECTED`, `IN_WORKSHOP`, `READY_FOR_DELIVERY` e `DELIVERED`.
- Essas são as regras já impostas por `ServiceOrderItem.validateStage`; a seed deve seguir a regra de domínio em vez de inventar caminhos.

## Requisitos

1. Novos itens DEMO devem receber `execution_mode` derivado de `workflow_stage` pela tabela acima. Não escolher `FIELD`/`WORKSHOP` aleatoriamente.
2. Na inicialização do perfil `testdata`, corrigir os pares incompatíveis somente nas linhas identificadas com segurança como itens da seed DEMO original (`service_orders.notes` e chaves do equipamento com prefixo do fixture). Atualizar somente o campo `execution_mode`, preservando IDs, cliente, equipamento, etapa, resultado e histórico.
3. Nunca atualizar linhas não DEMO, nem apontar testes/seed para o H2 principal `data/extintores`. Um H2 temporário separado é obrigatório para testes de migração/re-seed.
4. A correção deve ser idempotente: chamadas repetidas de seed/restart deixam os mesmos pares válidos e contagens/IDs não mudam.
5. Testes devem enumerar as 8 etapas × 2 modos: aceitar exatamente as oito combinações válidas e rejeitar as oito inválidas. Testar que todos os itens DEMO são reparados após simular pares incorretos, e que item não DEMO não é alterado.
6. Após boot/restart do perfil testdata com dados persistidos e reparados, a leitura de ordens deve desserializar os itens e a API autenticada `GET /api/service-orders` não deve retornar 500.
7. Preservar o resto da seed: volumes, dados e cobertura anteriores continuam estáveis; não alterar as migrações de produção nem o banco persistente de demonstração compartilhado durante os testes.

## Critérios de aceite

- Teste unitário/tabela prova as 16 combinações permitidas/rejeitadas contra o construtor/validação de domínio existente.
- Teste de seed prova todos os stages gerados têm o modo canônico, e reparar rows DEMO antigas converge para os modos corretos sem alterar estado não DEMO.
- Rodar a seed duas vezes conserva IDs e contagens.
- Verificação independente sobe uma cópia H2 descartável file-based com pares inválidos DEMO, inicia o perfil `testdata`, verifica o reparo e consulta `GET /api/service-orders` sem 500; dados não DEMO permanecem intactos.
- `git diff --check` passa e build/testes focais passam.

## Risco/bloqueio conhecido

A versão atual do runner dá `WORKSHOP` de forma alternada para `SCHEDULED`, `IN_PROGRESS` e `FIELD_COMPLETED`, criando linhas que falham em `ServiceOrderItem.validateStage` quando a lista de OS é carregada. O H2 de demonstração real já pode conter essas linhas; corrigir apenas a lógica de criação não basta sem reparo idempotente na inicialização.

## Limites

Não mudar o modelo de workflow, transições ou regra de domínio. Não corrigir dados do banco padrão/produção. Não sobrescrever história de workflow ou demais colunas do fixture.
