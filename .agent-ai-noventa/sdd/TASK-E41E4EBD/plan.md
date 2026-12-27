# Plan

## Estado
Rascunho inicial. O Planner deve analisar a solicitação e completar este documento.

## Estratégia
A definir após análise do contexto e das dependências.
# Plano — Paralelismo do Noventa

## Abordagem

1. Atualizar os valores para dez nos arquivos de configuração existentes e de exemplo.
2. Alinhar os defaults da CLI para `noventa init`, leitura ausente/inválida e construção direta do dispatcher.
3. Documentar o escopo do limite e que o Noventa mantém estado/prepara handoffs, sem iniciar sessões de IA; separar o teto de config do runtime executor.
4. Revisar referências restantes ao antigo default quatro nos arquivos de configuração/CLI relevantes e registrar a evidência no relatório.

## Riscos

- Mudar apenas `config.json` deixaria novos projetos ou JSON inválido com o valor antigo; por isso todos os caminhos de default fazem parte da mesma entrega.
- Dez tarefas ativas podem aumentar uso de recursos e conflitos de escrita. O dispatcher continua exigindo dependências explícitas e lista de arquivos/workspaces isolados para Writers em paralelo.
- `maxParallelSessions` é um limite lógico configurável por execução, não capacidade garantida do ambiente que inicia agents. A sessão Codex atual só disponibiliza quatro slots nativos.

## Gate

O Builder só inicia após o Designer revisar critérios, alcance do limite e a afirmação de que o Noventa não controla os slots nativos do executor. Builder deve manter a compatibilidade da configuração e não ampliar o escopo para iniciar runtimes.
