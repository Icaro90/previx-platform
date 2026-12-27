# Plan — Massa de dados local para testes

## Escopo

Entregar seed local opt-in, persistente e idempotente em base H2 própria. Não tocar no banco padrão, não semear usuários/senhas e não fabricar arquivos de evidência órfãos. A branch de trabalho exclusiva é `feature/test-data-seed`, criada a partir da `origin/main` atual (`9793337`).

## Arquitetura proposta

1. Adicionar perfil explícito `testdata` com banco H2 file-based em diretório distinto de `data/extintores` e bootstrap controlado pelo próprio perfil. Desativar Flyway somente nesse banco isolado e deixar Hibernate criar/atualizar o schema local necessário, pois o banco padrão tem o conflito existente `token_hash`/`code_hash`.
2. Implementar semeadura determinística e transacional, atrás de propriedade/perfil explícito. Identificar cada registro por chave estável `DEMO-` e usar uma tabela de registro de seed ou chaves naturais para evitar duplicações. Nunca apagar ou substituir registros que não pertencem à seed.
3. Criar pelo menos 20 clientes, 100 equipamentos (todas as 8 famílias, estados `ACTIVE`, `IN_SERVICE`, `PENDING`, `RETIRED`), 30 ordens, 80 itens e 30 vendas. Distribuir tipos de serviço, estados, modos, etapas, resultados, grupos e datas conforme a spec. Desenhar relações para dados multi-item coerentes por cliente.
4. Deixar upload/listagem de evidências como validação manual se o armazenamento estiver indisponível. Não criar linhas em `service_order_item_evidence` sem o blob referenciado.
5. Documentar como ativar o perfil, como identificar as credenciais já configuradas para admin e onde ficam os arquivos locais. Não expor valores de segredo.

## Checkpoint de design (T2)

Designer aprovou o caminho sem ajustes de arquitetura adicionais, sob estes guardrails: URL do perfil deve permanecer no H2 `./data/previx-testdata` dedicado, com guarda para recusar override que aponte ao banco principal; somente `testdata` desabilita Flyway e usa `ddl-auto=update`; seed transacional/idempotente com chaves naturais e IDs gerados pelo banco, sem `MERGE` em IDs fixos; validar cliente igual entre OS/equipamento/itens; sem contas de tenant, senhas, blobs inventados ou evidências órfãs. O perfil não altera migrations nem `application.properties` padrão. Testes de isolamento autenticado e uploads permanecem manuais até haver contas e armazenamento configurados.

## Dependências e decisões

- Planner fecha os critérios; Designer revisa arquitetura, isolamento local, idempotência, consistência das relações e risco do schema antes de Builder.
- Builder implementa somente o perfil e a seed de demonstração, sem alterar o fluxo de migração de produção.
- Fixer independente valida build/testes, partida em banco dedicado novo, contagens/cobertura, segunda inicialização sem duplicação e preservação do banco existente.
- Caso `ddl-auto=update` ou a inicialização local isolada não consiga materializar o schema completo, Designer/Planner reavaliam um bootstrap de schema de teste; não se deve editar nem resetar `data/extintores` para contornar o erro.

## Fluxo Git e lançamento

Após revisão Fixer aprovada: commit Conventional Commit, push e PR para `main`. O pedido do usuário de atualizar `main` autoriza merge depois que o resultado estiver concreto, revisado e mergeável. Em seguida atualizar a `main` local e reiniciar backend/frontend usando o perfil local com banco persistente dedicado. Não remover branches sem pedido.

## Critério de conclusão

Os critérios da spec passam, o Fixer registra evidência, PR está mergeado conforme o pedido explícito e os servidores são reiniciados com a versão atual de `main`. Informar URLs, perfil utilizado, caminho relativo do banco de demonstração e eventual bloqueio de evidências.
