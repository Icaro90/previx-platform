# Designer review — Resumo do dono

## Resultado do checkpoint

**Não há bloqueio de design para concluir o planejamento.** Antes de implementar a feature, são necessárias validações com donos e decisões explícitas sobre a identidade do “dono” e sobre quais situações realmente aguardam decisão. Este checkpoint não autoriza implementação.

## Recomendação de fluxo e UX

- Evoluir o Dashboard existente; não abrir uma tela isolada só para o resumo.
- Separar duas necessidades relacionadas: a #1 organiza trabalho acionável por hoje/semana/mês; a #4 resume exceções, resultado operacional e pontos que exigem acompanhamento. Evitar que ambas exibam os mesmos contadores sem uma função clara.
- Usar linguagem direta, poucos indicadores e uma ação/link para a lista de origem em cada item. Mostrar período e definição junto ao indicador.
- Priorizar exceções verificáveis. Não criar nota de saúde, risco agregado ou fila chamada “decisão do dono” sem regra e fonte de dados conhecidas.
- Em carregamento, falha ou dado incompleto, distinguir “indisponível” de zero. Manter os estados de vazio e erro claros e o resumo utilizável em tela estreita.

## Evidências e limites dos dados

- O Dashboard existente já mostra clientes ativos, extintores, ordens abertas, vencidos/próximos, vencimentos por família, vencimentos próximos de extintores e ordens recentes.
- O endpoint `/api/dashboard` não fornece hoje uma noção confirmada de “resolvido no período” nem uma entidade/estado que signifique “decisão aguardando dono”. Não apresentar essas contagens até verificar timestamps e semântica de domínio.
- A fila de OS e Vencimentos pode servir de destino para itens que já possuem filtro/fonte confiável. Não duplicar lógica em uma nova lista; acordar fonte de verdade com a oportunidade #1.
- Os papéis encontrados são `ADMIN` e `USER`; não há `OWNER` dedicado. Não tratar automaticamente todo ADMIN como dono nem abrir novos dados para USER. Respeitar o escopo atual autenticado e validar com o usuário quem deve ver o resumo.

## Decisões e validações antes de implementação

1. **Identidade/visibilidade:** confirmar se “dono” é sempre o usuário ADMIN ou se o resumo será visível a todos os usuários autorizados. Não precisa criar papel OWNER sem requisito confirmado.
2. **Ação que depende do dono:** entrevistar donos e listar exemplos reais; confirmar o objeto/status que representa cada situação. Se nada no modelo atual representar essa espera, deixar fora do primeiro recorte.
3. **Período e conclusão:** escolher janela padrão e validar se o domínio registra data de conclusão adequada. Não contar ordens concluídas por `createdAt`.
4. **Sobreposição com #1:** definir como o resumo aponta para a rotina sem repetir cartões/listas.

## Critérios para o futuro Builder

- Todo indicador aprovado tem nome, regra de contagem, janela temporal, fonte e filtro/ação de destino documentados.
- Nenhuma falha de consulta ou ausência de dado é apresentada como zero ou “tudo resolvido”.
- Usuários veem somente informações dentro do escopo autorizado já existente.
- Estados de carregamento, erro e vazio têm texto compreensível; layout funciona em tela estreita.
- Métricas propostas são validadas com donos; retenção é acompanhada como resultado com baseline, sem alegação causal automática.

## Risco residual

Sem entrevistas e sem novos dados de domínio, não é possível definir com segurança “decisões do dono” nem um resumo de resolvidos por período. Manter esses pontos como discovery/pendências; não bloquear o registro conceitual nem inventar indicadores.
