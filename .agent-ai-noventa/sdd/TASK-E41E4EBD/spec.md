# Specification

## Solicitação original
Aumentar maxParallelSessions do Agent AI Noventa de 4 para 10 em configuração e defaults

## Requisitos confirmados
Aguardando análise do Planner.

## Dúvidas e hipóteses
Registrar explicitamente; não inventar regras de negócio.
# Especificação — Paralelismo do Noventa

## Solicitação

Aumentar de quatro para dez o máximo de sessões de Planner/agentes em paralelo no Agent AI Noventa.

## Escopo

O limite é o parâmetro `maxParallelSessions` usado pelo dispatcher local para bloquear novas tarefas em execução dentro de uma execução Noventa. Atualizar o valor do projeto, o exemplo de configuração, os defaults de `noventa init` e os fallbacks de configuração, além do default direto do dispatcher e da documentação do CLI.

## Critérios de aceite

1. O `.agent-ai-noventa/config.json` existente e `cli/config/framework.example.json` definem `maxParallelSessions: 10`.
2. `noventa init`, ausência de configuração, JSON inválido e valor inválido usam dez como default de paralelismo.
3. Uma instância de `AgentDispatcher` sem argumento de limite também usa dez.
4. A documentação explica que o valor limita tarefas simultaneamente ativas por execução no dispatcher; ele não inicia sessões de agentes automaticamente.
5. A revisão deixa explícito que o executor nativo da sessão atual tem capacidade independente e permanece limitado a quatro slots nesta execução.

## Fora de escopo

- Aumentar a capacidade do runtime Codex ou qualquer limite externo ao Noventa.
- Alterar o comportamento de isolamento de arquivos de Builders paralelos.
- Criar ou iniciar sessões de IA automaticamente.
- Alterar limites de correção ou comunicação.
