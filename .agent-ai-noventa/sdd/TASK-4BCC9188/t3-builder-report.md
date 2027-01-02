# T3 — Builder report

**Status:** implementação concluída, aguardando Fixer.

## Entregas

- Reordenado o dashboard para apresentar a Rotina da operação logo após o cabeçalho e os Pontos para acompanhar em seguida.
- Métrica “Ordens abertas” continua sendo o total atual e explicita “total aguardando atendimento”; a lista temporal conta “agendadas”.
- Removido o aviso separado de extintores próximos em Pontos para acompanhar; vencidos e OS abertas continuam como alertas acionáveis, e os próximos permanecem no resumo e na rotina.
- Resumo da carteira agora tem seção própria. Vencimentos por família mostra até três famílias priorizadas por vencidos + próximos e mantém o link para todas na carteira.
- Nota curta fica visível; data de referência, janela de 30 dias e denominador ficam em `<details>/<summary>` nativo.
- Tabelas de próximos vencimentos e ordens recentes foram reduzidas de oito/seis para cinco linhas. Links para as listas completas permanecem visíveis.
- Estados de erro, loading, vazio, refresh e navegação foram preservados. Não houve mudança de API.

## Validação e limitações

- `git diff --check`: passou. Git mostrou apenas avisos de conversão LF/CRLF nos arquivos Noventa que já aparecem alterados no worktree.
- `npm run build` em `frontend/`: passou com Vite 7.3.8; 1.631 módulos transformados e build concluído em 2,77 s.
- A tentativa inicial de `npm ci` para a CLI Noventa falhou com `ENOTFOUND registry.npmjs.org`; posteriormente a CLI ficou disponível, e a execução `TASK-4BCC9188` foi criada pelo Planner. T3 foi reivindicada na sessão `SESSION-T3-E6B6C3CC` e está em `review`.
- Nenhum teste automatizado foi adicionado ou executado.
