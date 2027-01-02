# Designer checkpoint — Visão geral operacional

**Status:** concluído, sem bloqueio ou decisão de produto.

## Parecer

- Manter Visão geral como uma página única; não criar abas.
- Hierarquia: cabeçalho → Rotina da operação → Pontos para acompanhar → resumo da carteira → atividade recente e atalhos.
- Manter “Ordens abertas” como total em aberto e chamar o recorte temporal de “OS agendadas no período”.
- Remover de Pontos para acompanhar a repetição de “extintores próximos”; manter o alerta de vencidos e o número de vencidos/próximos no resumo com escopo explícito.
- Resumir vencimentos por família e preservar acesso à carteira integral. Mostrar nota curta e deixar data, janela e detalhes de denominador em `<details>/<summary>` nativo.
- Preservar loading, erro e vazio; manter rotina em duas colunas no desktop e empilhada em mobile, sem truncar nomes/datas relevantes.
- Nenhuma alteração de API, regra de contagem ou tenant scope.

**Riscos aceitos:** resumo pode mostrar menos linhas, então os links para listas completas devem continuar claros; a contagem entre famílias não pode ser somada.

**Pesquisa externa:** não necessária para esta implementação; o parecer segue os padrões semânticos nativos e as recomendações de UX já registradas pelo Planner.

Resposta do Designer registrada no log Noventa em 2027-01-02 (mensagem `4f933d54-4716-46a1-ba27-1abb8d640d68`).
