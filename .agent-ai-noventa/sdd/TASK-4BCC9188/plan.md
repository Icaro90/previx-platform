# Plan — Visão geral operacional

1. Atualizar a composição de `Dashboard.jsx` para priorizar rotina e atenção operacional sem mudar fontes ou contratos de dados.
2. Ajustar rótulos/duplicação entre métricas, alertas e listas, deixando explícitos os escopos.
3. Compactar o resumo de vencimentos por família e tornar a explicação completa acessível por disclosure nativo.
4. Ajustar CSS para a nova hierarquia, mantendo empilhamento móvel, foco visível, alvos de toque e leitura dos dados.
5. Executar build frontend e revisar diff; Fixer independente valida critérios e evidência.

## Riscos e mitigação

- **Perder contexto ao resumir listas:** manter link direto para a tela especializada e explicitar quando há itens adicionais.
- **Contagens duplicadas ou sem escopo:** rotular totais como OS abertas, OS no período e vencimentos de extintores; não somar famílias.
- **Conteúdo oculto em mobile:** manter resumo curto visível e detalhes em `<details>` nativo com estado anunciado pelo navegador.
- **Mudança visual não responsiva:** validar layout nos breakpoints existentes e executar build.

## Dependências

- Designer concluído, sem decisão humana.
- Builder T3.
- Fixer T4 após Builder.
