# Specification — Resumo do dono

## Status da feature
**Pendente de implementação.** Esta execução cobre planejamento e revisão; não altera o produto.

## Solicitação
Planejar um resumo para ajudar o dono da prestadora a entender o que foi resolvido, o que está atrasado e quais pontos precisam da atenção ou decisão dele, com foco em valor recorrente e retenção.

## Requisitos confirmados
- Objetivo de negócio: aumentar assinantes, com retenção como resultado prioritário.
- Público-alvo: prestadoras pequenas e médias; é desejável atender empresas com baixa maturidade digital.
- Barreiras percebidas: preço, falta de tempo e dificuldade com tecnologia.
- A operação atual costuma misturar planilhas, papel e WhatsApp.
- Dono, administrativo e técnicos participam do uso. O dono costuma ter dúvidas.
- A primeira fonte de valor desejada para o conjunto do backlog é clareza das demandas de hoje, semana e mês.
- Para esta oportunidade, a intenção é sintetizar resolvido, atrasado e decisões/ações que precisem do dono, destacando exceções e próximos passos.

## Estado observado no repositório
- O Dashboard atual exibe clientes ativos, total de extintores, ordens abertas, vencidos/próximos, resumo de vencimentos por família, vencimentos próximos de extintores e ordens recentes.
- O endpoint `/api/dashboard` fornece contagens, itens de vencimento e ordens recentes. O resumo atual não traz um recorte explícito de concluídos em um período nem um conceito confirmado de “decisão do dono”.
- Existem telas separadas para Vencimentos e Ordens de serviço, cujas listas podem ser destinos para ações do resumo.
- Os papéis de usuário observados são `ADMIN` e `USER`. O escopo atual distingue administrador da prestadora e usuário vinculado a cliente; não há papel `OWNER` dedicado. Não assumir sem revisão que toda conta ADMIN representa o dono.

## Hipótese de produto
Se o dono conseguir responder rapidamente “o que está sob controle e o que precisa da minha atenção?” e abrir a lista de origem com uma ação clara, ele dependerá menos de controles paralelos e terá um motivo recorrente para consultar o Previx. Essa hipótese precisa de validação; o resumo sozinho não garante retenção.

## Critérios de aceite futuros (para implementação)
- Cada indicador informa período, origem e significado; contagens indisponíveis não aparecem como zero.
- Itens de atenção levam à lista de origem filtrada ou a uma ação válida.
- “Resolvido”, “atrasado” e “aguardando decisão do dono” só são exibidos quando suas regras e dados de origem estiverem definidos e verificáveis.
- Respeita o escopo de acesso existente e não revela dados de outros clientes/empresas.
- A apresentação funciona em tela estreita e tem estados de carregamento, erro e vazio compreensíveis.

## Hipóteses e perguntas para descoberta
- A visão deve aparecer no Dashboard atual ou em uma seção própria? Recomendação inicial: evoluir o Dashboard existente, evitando criar destino isolado.
- Qual período deve ser padrão para o resumo do dono? Pode alinhar com hoje/semana/mês do item #1, mas precisa validação.
- Quais decisões reais dependem do dono? O modelo atual não confirma esse conceito; entrevistar donos antes de contar ou rotular uma fila como “decisão”.
- A conta de dono é a conta ADMIN atual? Confirmar antes de definir visibilidade, sem criar novo papel durante implementação sem decisão explícita.
- Quais eventos permitem medir itens concluídos no período? Verificar timestamp e semântica no modelo antes de prometer esse indicador.
- Estabelecer baseline de uso e retenção por coorte; telemetria ainda não foi confirmada.
