# Fluxo de execução com Codex

Este projeto usa o Codex como executor dos papéis Noventa. O Codex inicia seus subagents nativos; a CLI do Noventa registra estado e colaboração, mas não chama o Codex nem inicia sessões.

## Antes de executar

1. O Planner entende o pedido, define critérios de aceite e divide o trabalho em tarefas.
2. Para cada pedido que altere o repositório, crie uma branch exclusiva `feature/<assunto-curto>` a partir da `main` atualizada antes de editar. Isso também vale para correções, documentação e débito técnico. Não misture pedidos independentes na mesma branch.
3. Identifique dependências e arquivos que cada tarefa pode alterar.
4. Inicie em paralelo apenas tarefas independentes. Use arquivos sem sobreposição ou worktrees para escritores paralelos.
5. Sempre inicie o Designer após a análise/decomposição do Planner e antes de qualquer Builder. O Designer avalia questões de UX/fluxo, arquitetura, contrato/API, segurança, compatibilidade e riscos. Se não houver trabalho de design necessário, registra essa conclusão e sua justificativa. O Planner incorpora ou resolve achados e só então libera Builders.

## Gate obrigatório de revisão do Builder

Para cada tarefa de Builder, inclusive quando houver vários Builders em paralelo:

1. Quando o Builder terminar, mantenha a tarefa em `review` e inicie um subagent Fixer independente para aquela entrega.
2. O Fixer revisa o código, o contrato frontend/backend e roda comandos relevantes de build e teste.
3. Se houver finding, o Builder corrige e o Fixer revalida.
4. Só marque a tarefa Builder como `completed` após aprovação do Fixer. Não encerre a execução enquanto alguma entrega Builder não tiver essa aprovação.

A CLI Noventa registra esse fluxo, mas não inicia o Fixer automaticamente. O Codex deve iniciá-lo sempre que cada Builder concluir.

## Conclusão, resumo e PR

Depois que a implementação e as revisões obrigatórias forem aprovadas, o Planner coordena o commit e o push da branch e abre um PR sempre para `main`. Essa é a conclusão padrão para toda alteração de repositório; não peça confirmação novamente para abrir o PR. Se push ou criação do PR falhar, mantenha a execução bloqueada e informe o erro concreto.

Todo commit usa Conventional Commits 1.0.0: `<type>(<scope>): <description>`, com escopo opcional. Escolha um tipo preciso (`feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore` ou `style`), mantenha o commit focado e sinalize breaking changes com `!` no cabeçalho ou `BREAKING CHANGE: <descrição>` no rodapé. Referência: https://www.conventionalcommits.org/en/v1.0.0/.

O resumo final do Planner informa o que foi feito, os resultados de build/testes/revisões que foram realmente observados, a branch, o commit, o link do PR e riscos ou bloqueios restantes. Não faça merge sem pedido explícito do usuário.

## Dúvidas e discordâncias

Todo agent deve enviar dúvidas, ambiguidades, hipóteses contestadas ou discordâncias diretamente ao responsável pela tarefa ou artefato, com evidência e pergunta objetiva. Pause somente o trecho afetado até o responsável responder ou revisar o SDD. Registre pergunta, resposta e decisão no Noventa. Se não chegarem a um acordo, escale ao Planner; decisões de produto sem resposta clara devem ser confirmadas com o usuário. Não continue silenciosamente com suposições disputadas.

## Status para o usuário

Mostre e atualize um status por agent usado na execução. Use os estados Noventa: `pending`, `ready`, `running`, `blocked`, `review`, `completed` e `cancelled`. Só marque `running` depois de iniciar o subagent; resuma bloqueios e resultados com evidências observadas.

Exemplo:

| Agent | Status | Tarefa |
| --- | --- | --- |
| Planner | running | Decompor pedido e acompanhar dependências |
| Designer | pending | Fazer a checagem obrigatória; aprofundar design se necessário |
| Builder | pending | Implementar frentes independentes |
| Fixer | pending | Revisar/corrigir após a implementação |

## Registro no Noventa

Na raiz do workspace, use `node .agent-ai-noventa/cli/dist/cli/index.js`:

```powershell
node .agent-ai-noventa/cli/dist/cli/index.js run "Descrição da tarefa"
node .agent-ai-noventa/cli/dist/cli/index.js task add <EXECUTION-ID> builder "Título" "Descrição" --files=backend/src/arquivo.java
node .agent-ai-noventa/cli/dist/cli/index.js status
node .agent-ai-noventa/cli/dist/cli/index.js task claim <EXECUTION-ID> <TASK-ITEM-ID> <SESSION-ID>
node .agent-ai-noventa/cli/dist/cli/index.js task update <EXECUTION-ID> <TASK-ITEM-ID> running "Iniciado pelo subagent Codex"
node .agent-ai-noventa/cli/dist/cli/index.js task update <EXECUTION-ID> <TASK-ITEM-ID> review "Pronto para integração e revisão"
node .agent-ai-noventa/cli/dist/cli/index.js task review <EXECUTION-ID> <FIXER-TASK-ID> pass "Evidência observada de validação"
node .agent-ai-noventa/cli/dist/cli/index.js task decision <EXECUTION-ID> <DESIGNER-TASK-ID> "Decisão registrada pelo usuário"
node .agent-ai-noventa/cli/dist/cli/index.js task update <EXECUTION-ID> <TASK-ITEM-ID> completed "Resultado integrado e verificado"
```

Crie tarefas separadas para frentes em paralelo e registre suas dependências e arquivos. Atualize o status conforme os subagents realmente avançarem; não use o status da CLI para sugerir que ela própria iniciou um agent. Faça a integração e revisão antes de marcar a execução como concluída.
