# Plan — Resumo do dono

## Estado
Planejamento de produto concluído; implementação continua pendente.

## Recomendação inicial
Evoluir a seção de Dashboard existente com um resumo curto e orientado a exceções. Apresentar cada dado com definição explícita, período e link de ação para sua fonte. Não criar um indicador opaco nem uma contagem de “decisões do dono” até confirmar quais situações reais exigem essa decisão e qual dado as representa.

## Recorte candidato para a primeira entrega
- Exibir estado operacional em linguagem simples: resolvido no período, atraso que exige acompanhamento e situações explicitamente aguardando ação do responsável.
- Fazer cada item levar a uma lista de OS ou Vencimentos com o filtro correspondente.
- Reusar fontes existentes quando semanticamente adequadas; consultar os dados necessários antes de definir novas consultas ou agregar módulos.
- Incluir período explícito e estados de carregamento, erro, vazio e dado indisponível.
- Manter o resumo compatível com o layout móvel já suportado pelo Dashboard.

## Riscos e dependências
- O endpoint atual `/api/dashboard` não confirma os conceitos de serviço concluído em período e decisão do dono.
- O domínio tem `ADMIN` e `USER`, mas nenhum papel `OWNER`; conferir conta e escopo antes de restringir ou ampliar visibilidade.
- Não duplicar contagens que já existem no Dashboard/Vencimentos; não somar famílias com denominadores distintos sem uma regra apropriada.
- Para qualquer novo agregado, preservar o isolamento de dados do escopo autenticado no backend.
- Definições de prazo, período e status devem usar a data/situação atual do sistema e ser comunicadas ao usuário.

## Descoberta e validação recomendadas
1. Entrevistar donos sobre três perguntas que precisam responder semanalmente e quais ações exigem aprovação/decisão deles.
2. Desenhar um protótipo baseado no Dashboard atual e testar se donos encontram a próxima ação e entendem cada contagem sem explicação externa.
3. Confirmar semântica, origem e filtros dos indicadores no modelo e APIs antes de planejar contrato de implementação.
4. Estabelecer baseline de uso semanal, ações iniciadas/concluídas a partir do resumo e retenção 30/60/90 dias por coorte; confirmar se a telemetria necessária existe.

## Fora do escopo desta execução
Código, mudança de API ou persistência, novo papel de acesso, notificações, automação, definição de regras regulatórias e compromisso com impacto em retenção.

## Aprovação de UX/arquitetura
**Checkpoint concluído, sem bloqueio para encerrar o planejamento.** Evoluir o Dashboard existente, separar o resumo de exceções da rotina operacional #1 e evitar contagens opacas ou duplicadas. Todo indicador futuro precisa de nome, regra, período, fonte e destino de ação; falha/dado ausente não pode virar zero. Respeitar o escopo autenticado atual.

Antes de implementação, validar com donos o que significa “decisão do dono”, confirmar quem representa o dono (não assumir que todo ADMIN é dono), definir janela e fonte para “resolvido no período” e acordar a relação visual com #1. Sem essa descoberta, não incluir fila de decisões nem métrica de concluídos.
