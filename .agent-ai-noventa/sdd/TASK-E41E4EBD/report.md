# Relatório do Planner — Paralelismo do Noventa

## Resultado da análise

O usuário confirmou que “sessões simultâneas” significa Planners/agentes trabalhando em paralelo. O parâmetro alvo existe e está atualmente em quatro nos seguintes pontos:

- `.agent-ai-noventa/config.json`: configuração ativa do repositório.
- `.agent-ai-noventa/cli/config/framework.example.json`: exemplo de configuração.
- `.agent-ai-noventa/cli/src/cli/index.ts`: fallback da configuração ausente/inválida e configuração gerada por `noventa init`.
- `.agent-ai-noventa/cli/src/orchestration/dispatcher.ts`: default direto do construtor é três, inconsistente com o CLI.

O dispatcher compara o número de tarefas com estado `running` ao limite configurado e lança erro quando o máximo é atingido. Regras de dependência e isolamento/não sobreposição para Writers continuam separadas desse contador.

## Recomendação

Alterar cada ponto acima para dez e documentar que o limite restringe tarefas ativas no dispatcher por execução. Não há necessidade de alterar o workflow de dependências nem o gate do Designer/Fixer. A configuração permite mais tarefas preparadas/ativas, mas a versão atual da CLI não inicia processos/modelos de IA.

## Limitação do executor

O runtime Codex desta sessão expõe quatro slots nativos de agents. Essa capacidade é externa ao repositório e não muda ao configurar o Noventa para dez. A alteração continua válida para execuções cujo executor ofereça mais slots; este limite técnico deve ser informado no resumo da tarefa.

## Revisão e validação

O Designer aprovou com ajustes: descreva o limite como tarefas `running` por execução, atualize configuração ativa, exemplo, fallbacks, `init` e default do dispatcher para dez, preserve valores positivos configurados e não trate os quatro slots nativos como parte do Noventa. A análise do upgrade mostrou que a config de pacote não é fonte atual para atualizar a configuração de projetos existentes.

O Builder implementou a atualização nos pontos aprovados e documentou a ressalva de `upgrade`. O Fixer revisou a entrega independentemente e registrou **PASS** em `fixer-review.md`. A execução está concluída. A validação ficou limitada à revisão documentada; nenhum teste foi executado nesta solicitação.
