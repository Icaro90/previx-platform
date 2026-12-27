# Carteira de vencimentos multi-família

## Objetivo
Dar à prestadora uma fila única de ativos com vencimento explícito para priorizar atendimento e consultar o contexto do cliente. O primeiro corte usa somente datas que já estão persistidas e não calcula prazos regulatórios.

## Evidência atual no repositório (main `c292f7d`)
- `Extinguisher` mantém `nextInspectionDate` e `nextRechargeDate`. O dashboard atual consome essas duas datas.
- `Equipment` não mantém data de vencimento.
- `ServiceOrderItem` mantém `nextDate`, atividade, status, resultado e conclusão. O valor é histórico por item de OS; não existe uma projeção de vencimento atual para `Equipment`.
- `recordService` preserva as datas atuais de extintor quando o resultado não é `APPROVED`, ou quando uma data nova não é informada. A conclusão de item de outras famílias pode guardar `nextDate` mesmo com resultado não aprovado. Essa diferença precisa ser considerada no contrato.
- O endpoint existente de equipamento e os ports de tenant scope devem ser reutilizados/estendidos sem perder isolamento por cliente.

## Escopo proposto — primeiro corte
- Uma carteira somente de leitura que reúna datas explícitas: inspeção/recarga do extintor e `nextDate` de serviços concluídos de outras famílias.
- Cada linha identifica cliente, equipamento/local, família, atividade, data, estado calculado (atrasado, vence em até 30 dias ou posterior) e origem do registro. Os filtros cobrem família, cliente e estado; o padrão lista atrasados e próximos 30 dias, preservando um modo de consultar datas futuras.
- O primeiro corte reutiliza a janela de 30 dias já usada pelo dashboard; não cria regra configurável nem intervalo por norma.
- A visão apresenta os dados registrados sem os alterar. Não calcula datas ausentes, não cria automaticamente OS e não declara conformidade regulatória.
- Follow-up de contato manual (data/canal/resultado/próxima ação) não tem entidade ou contrato existente. Fica como etapa dependente após a carteira, salvo decisão explícita de ampliar este primeiro corte.

## Regras acordadas no checkpoint do Designer
- Para extintores, as duas datas legadas são a fonte atual de leitura; não duplicar com `ServiceOrderItem.nextDate`.
- Para as demais famílias, a última conclusão por equipamento+atividade é a projeção corrente, inclusive quando seu `nextDate` for nulo; exibir data somente se houver valor. Nulo não recupera data de evento anterior.
- Exibir `nextDate` registrado mesmo com resultado não aprovado, sempre junto do resultado técnico e da origem. A data não significa aprovação nem conformidade.
- ADMIN vê todos os clientes; usuário de empresa vê somente seu escopo. A consulta e paginação devem aplicar o tenant scope no repositório, não em memória após carregar tudo.

## Critérios de aceite
1. A carteira retorna os vencimentos explícitos de extintores e de outras famílias, incluindo a família e atividade que explicam cada linha.
2. Atrasado/próximo/mais distante é calculado a partir da data atual e da janela de 30 dias, sem inferir uma data nova.
3. Filtros por família, cliente e situação funcionam e respeitam paginação/escopo de tenant.
4. Usuários de empresa não conseguem consultar linhas de outras empresas; ADMIN mantém visão global.
5. Resultado técnico e data de vencimento permanecem campos distintos e visíveis; a tela não anuncia aprovação ou conformidade com base apenas na data.
6. O fluxo de follow-up não envia mensagem a terceiros. Nesta fase ele é uma próxima entrega de produto, com registro manual a definir.

## Decisões registradas pelo Designer
1. Resultado não aprovado com `nextDate`: mostrar data, resultado técnico e origem. Não inferir aprovação, conformidade ou recomendação de serviço.
2. Evento mais recente sem `nextDate`: esse último evento governa; não exibir vencimento para a atividade nem recuperar uma data anterior. Não alterar o histórico persistido.
3. Follow-up manual: fora deste primeiro corte. Deve ser planejado depois com canal, resultado, responsável e próxima ação definidos.

## Fora de escopo
Prazos obrigatórios por família, cálculo legal/INMETRO/ABNT, atualização automática de datas, envio de WhatsApp/e-mail, orçamento e criação automática de OS.
