# Plan

## Estratégia
1. Reproduzir o defeito na tela de Ordens de serviço em larguras desktop, tablet (limiar de 820px) e celular (limiar de 480px), tanto com a lista de itens recolhida como expandida.
2. Usar dados com textos curtos e longos, várias linhas de serviço, observações e histórico operacional. Registrar a largura, o estado e o elemento que causa clipping, sobreposição, quebra de largura ou fragmentação.
3. Ajustar somente os estilos/componentes necessários em `frontend/src/themes/service-orders/`, preservando ações e acessibilidade. Confirmar que containers flex/grid ancestrais podem encolher e que rolagem horizontal, quando usada, permanece no contêiner nomeado.
4. Validar regressões em desktop/tablet/celular e conteúdo longo; conferir teclado/foco do contêiner e do disclosure. Fixer valida independentemente os critérios.
5. Se não houver reprodução local, bloquear a escolha visual e obter do usuário viewport/captura.

## Dependências Noventa
- T1 Planner: planejamento registrado; permaneceu em review enquanto o checkpoint original T2 não podia ser reivindicado.
- T2 Designer original: legado, não reivindicável porque dependia de T1.
- T4 Builder e T5 Fixer originais: superseded; criados antes da reabertura formal do checkpoint e não devem ser executados.
- T6 Designer: checkpoint vigente, concluído. O Designer aceitou os critérios para investigação por viewport e validação com itens longos/expandidos; implementação depende dele.
- T7 Builder: reproduzir e corrigir; depende de T6. Arquivos atribuídos: ServiceOrders.jsx e service-orders.css.
- T9 Fixer: revisar T7 independentemente; dependência T7.

## Risco
Uma solução que esconda colunas ou reduza informação pode mascarar o defeito e dificultar tarefas; qualquer mudança desse tipo precisa de decisão/justificativa de design antes da implementação.
