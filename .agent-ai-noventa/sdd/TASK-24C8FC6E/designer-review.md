# Revisão do Designer — layout da tabela de ordens de serviço

## Resultado

**Sem ajuste de design necessário antes da reprodução.** A revisão do código não determina em que largura, estado ou conteúdo a quebra relatada acontece; escolher uma alteração visual agora seria especulativo.

## Evidências

- `ServiceOrders.jsx` mantém a tabela semântica com cinco colunas. A coluna de equipamentos/serviços usa `<details>` nativo e contém lista de itens, histórico, observações e ações.
- `service-orders.css` transforma linhas em grid de duas colunas até 820px e uma coluna até 480px. Também aplica `min-width: 0`, `overflow-wrap: anywhere`, rolagem no contêiner da tabela e foco visível no disclosure.
- A célula final recebe `width: 33%` em desktop; vale observar essa distribuição durante a reprodução, mas o CSS não prova que seja a causa.

## Orientação ao Builder

Reproduzir em larguras desktop, tablet e celular, com detalhes recolhidos e expandidos, textos curtos e longos e vários itens. Registrar viewport, conteúdo e elemento afetado. Preservar dados, ações e uso por teclado. Se não reproduzir, pedir ao usuário captura ou largura/dispositivo antes de escolher mudança visual.

## Estado e dependências

- Checkpoint vigente: T6, registrado sem dependências após a CLI impedir claim do T2 original (T2 depende de T1, que continua em `review`). Esta revisão não declara T2 concluído.
- A CLI ainda mantém T4 Builder e T5 Fixer dependentes do T2 original. Planner precisa adicionar o Builder substituto dependente de T6; o CLI gera o Fixer correspondente. Não iniciar T4/T5 por esse grafo obsoleto.
- `tasks.md` registra T4/T5 como identificadores de Builder/Fixer no plano atualizado. A dependência efetiva deve ser reconciliada via novo task Noventa antes de liberar implementação.

## Pesquisa e validação

Pesquisa externa não se aplica. Esta foi uma revisão estática; não houve reprodução visual nem execução de testes.
