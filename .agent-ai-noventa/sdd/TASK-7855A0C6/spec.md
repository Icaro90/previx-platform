# Specification — Rotina operacional

## Estado da feature
**Pendente de implementação.** Esta execução planeja a oportunidade #1 do backlog; não altera produto.

## Objetivo
Dar a donos, administrativo e técnicos de pequenas e médias prestadoras uma visão rápida das demandas que pedem ação hoje, nesta semana e neste mês, reduzindo a dependência de planilhas, papel e WhatsApp e criando um motivo útil para voltar ao Previx durante a rotina.

## Contexto confirmado pelo usuário
- Crescimento de assinantes, com retenção como resultado prioritário.
- Preferência por empresas pequenas/médias e, se possível, com pouca maturidade digital.
- Barreiras percebidas: preço, falta de tempo e dificuldade com tecnologia.
- Dono, administrativo e técnicos participariam do uso; o dono costuma ter dúvidas.
- O valor inicial desejado é entender com clareza as demandas do dia, da semana e do mês.

## Estado observado no repositório (origin/main)
- O Dashboard já apresenta métricas operacionais, uma tabela de próximos vencimentos de extintores, resumo de vencimentos multi-família e ordens recentes. O resumo por família discrimina vencidos, até 30 dias e depois de 30 dias e não oferece um total agregado entre famílias.
- A carteira de Vencimentos é uma consulta multi-família com filtros, paginação, resultados e ação para planejar OS para um registro selecionado.
- Ordens de serviço têm grupos de fila como Atrasadas, Hoje, Próximos 7 dias, Sem agendamento e Depois; a fila também conta Pendências abertas e Concluídas.
- A navegação já mostra contagem de ordens abertas e vencimentos atrasados.
- Há uma experiência responsiva de OS; esta oportunidade deve aproveitar as telas e dados existentes e confirmar lacunas antes de propor uma nova página.

## Hipótese de produto
Se a equipe vir suas próximas ações numa fila única, ordenada por período e ligada aos registros existentes, será mais provável que use o Previx semanalmente para coordenar trabalho. Isso pode contribuir para retenção, mas não prova causalidade nem garante retenção.

## Escopo futuro em consideração
- Visão consolidada de demandas de OS e vencimentos nos horizontes Hoje, Semana e Mês.
- Itens acionáveis com data, cliente/equipamento, tipo de demanda e estado; quando já houver informação de responsável, permitir localizar essa atribuição sem inventar técnico.
- Ações que levam ao registro de origem ou permitem iniciar o fluxo existente de planejamento de OS.
- Estados de carregamento, erro e vazio que orientem o próximo passo.
- Priorizar integração do Dashboard, fila de OS e carteira de Vencimentos; não duplicar o detalhamento especializado das telas atuais.

## Critérios de aceite para uma implementação futura
1. Uma pessoa consegue identificar o que requer atenção nos três horizontes sem consultar listas paralelas.
2. OS e vencimentos permanecem distinguíveis e cada item leva à fonte/ação correspondente.
3. Itens sem data/responsável não recebem valores inventados e a regra de inclusão fica clara.
4. As visões funcionam nos papéis e larguras de tela suportados, sem expor registros de outras empresas.
5. Falhas de dados parciais ou vazios são apresentadas com recuperação compreensível.

## Métricas
- Resultado: retenção por empresa em 30/60/90 dias, com baseline/coortes a definir.
- Sinais de uso: retorno semanal por empresa e por papel, visualizações da rotina, ações iniciadas/concluídas a partir dela, tempo para localizar a próxima demanda.
- Não confirmar a existência de telemetria: definir evento, consentimento e linha de base antes de medir.

## Hipóteses e decisões pendentes
- “Semana” pode aproveitar a janela atual de OS de 7 dias; “mês” pode usar os 30 dias do portfolio. São propostas para validação, não regras confirmadas.
- Definir se a fila é pessoal, por equipe ou ambos, e como aplicar permissões/atribuições. O usuário ainda não especificou perfis detalhados.
- Definir prioridade quando há datas iguais ou diferentes tipos de demanda; não inferir prioridade regulatória.
- Definir se demandas concluídas ficam fora da fila operacional ou se há recorte separado.
- Investigar se a API atual fornece os campos e volume necessários ou se uma consulta agregada é requerida.

## Fora do escopo nesta execução
Novas notificações, atribuição automática de técnico, previsão regulatória, mudanças de preço e promessa de resultado de retenção. A implementação de UI autorizada será limitada às fontes e contratos existentes, salvo um bloqueio reportado ao root.
