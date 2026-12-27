# Plan — Combinações válidas do workflow testdata

## Branch e base

Branch exclusiva `feature/testdata-stage-mode`, criada em `.worktrees/testdata-stage-mode` a partir de `origin/main` (`1bac050`, após o merge da seed). A `main` local no workspace raiz e o banco principal devem permanecer preservados.

## Escopo de implementação

1. Corrigir `TestDataSeedRunner.seedServiceOrderItem`: derivar modo canônico da etapa (`FIELD` para 3 stages de campo, `WORKSHOP` para os 5 restantes).
2. Adicionar reparo transacional na execução do perfil opt-in. Selecionar somente itens que pertencem a ordens DEMO marcadas com prefixo do fixture e equipamentos DEMO correspondentes. Atualizar somente `execution_mode` de itens com par inválido para o modo canônico da sua etapa; conservar etapa, histórico e demais campos. Linhas sem identificação DEMO inequívoca ficam inalteradas.
3. Testar todas as 16 combinações de enum, aceitando exatamente 8, e testar correção idempotente de dados DEMO persistidos e não alteração de linha não DEMO. Testes usam base H2 temporária isolada.
4. Validar a leitura/API após o reparo, sem usar nem modificar `backend/data/extintores` ou o arquivo de demonstração persistente do usuário.

## Sequência e revisão

- T1 Planner fecha requisitos e solicita revisão arquitetural obrigatória à Designer.
- T2 Designer avalia escopo de reparo, proteção das linhas não DEMO, teste contra H2 descartável e se a validação de API precisa autenticação e quais provas devem constar.
- Somente após T2 aprovada, liberar T3 Builder nos arquivos do runner e testes relacionados.
- T4 Fixer revisa implementação de forma independente; se falhar, T5 corrige e T6 revalida.

## Lifecycle Git

Após aprovação Fixer, criar commit Conventional Commit, push e PR com base em `main`, fazer merge e atualizar/reiniciar a aplicação conforme a autorização explícita original de atualizar `main` com a massa de dados e reiniciar o servidor. Esta correção é necessária para completar o mesmo resultado solicitado. Usar banco H2 persistente de demonstração em validação separada; preservar `backend/data/extintores` e a base de demonstração compartilhada do usuário durante testes. Documentar a branch, commit e PR no encerramento.
