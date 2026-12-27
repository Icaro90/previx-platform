# Plan — Carteira de vencimentos multi-família

## Estado
T1 Planner e T2 Designer concluídos. O Designer aprovou o primeiro corte read-only sem decisão humana. T3 backend está `ready` e pode ser atribuída pelo Planner. Nenhum Builder desta execução foi reivindicado.

## Recorte recomendado
Consultar e exibir datas explicitamente gravadas, sem adicionar campos de vencimento a `Equipment`, recalcular cronogramas ou alterar histórico. Extintores usam os campos legados; demais famílias usam a última conclusão por equipamento+atividade. Exibir resultado/origem junto de data registrada mesmo quando o resultado não for aprovado. Follow-up comercial manual fica fora.

## Sequência e dependências
1. **T1 — Planner:** auditoria do modelo, aceites, perguntas e riscos. `completed`.
2. **T2 — Designer:** checkpoint de arquitetura. `completed`, aprovação registrada em `designer-review.md`.
3. **T3 — Builder backend:** endpoint/consulta read-only, DTO/port, filtros, paginação e tenant scope. `ready`, liberado.
4. **T4 — Fixer backend:** revisão independente de T3. Iniciar após T3; T3 não fica `completed` antes da aprovação desta revisão.
5. **T5 — Builder frontend:** módulo isolado `frontend/src/themes/due-portfolio/`, consumir contrato de T3 e exibir estados/filtros. Embora a CLI permita ficar `pending` após T3, Planner mantém a liberação bloqueada até T4 aprovar.
6. **T6 — Fixer frontend:** revisão independente de T5.
7. **T8 — Builder de integração host:** adicionar rota/entrada em `frontend/src/App.jsx`, dono exclusivo do arquivo comum. Só depois de T5/T6; coordenar de novo com o Planner de OS se surgir outra rota comum.
8. **T9 — Fixer host:** revisão independente da integração de navegação.

## Arquivos e conflito com outros workstreams
- T3: arquivos de backend novos para DTO/port/adaptador/controller/consulta e testes; evitar `MvpApplicationService` e `ServiceOrder` se possível. Se necessários, combinar com Planner de fluxo de OS antes da alteração.
- T5: dono dos arquivos novos em `frontend/src/themes/due-portfolio/`; sem editar navegação host.
- T8: dono exclusivo de `frontend/src/App.jsx`, sequencial após UI. O Planner de OS informou que não pretende editar esse arquivo neste escopo.
- A aprovação da navegação não antecipa a entrada do fluxo de OS; qualquer integração futura usa coordenação de arquivo e decisão separada.

## Riscos e controles
- `ServiceOrderItem.nextDate` é dado por evento, não propriedade de `Equipment`. Usar evento de maior `completedAt` por equipamento+atividade, tratando empate de forma determinística; último evento nulo não recupera data histórica anterior.
- `Extinguisher` e item de equipamento compartilham ID/detalhes legados. Não duplicar extintores na carteira.
- Um `nextDate` pode coexistir com resultado técnico não aprovado nas famílias não extintoras. Mostrar ambos juntos; nunca rotular como aprovação/conformidade.
- Aplicar tenant scope no acesso a dados antes de consulta, contagem e paginação; testar acesso cruzado. Não confiar na UI.
- Datas registradas são dados do produto, não interpretação de norma. Não usar internet/prazos legais para completar datas faltantes.
- T7 foi criada pela CLI como revisão ampla redundante ao adicionar um Fixer manual. A CLI já criou Fixer por Builder (T4/T6/T9); T7 não deve ser atribuída nem iniciada.
