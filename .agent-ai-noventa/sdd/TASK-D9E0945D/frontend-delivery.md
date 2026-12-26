# Entrega Builder — Equipamentos e OS multi-item (frontend)

**Execução:** `TASK-D9E0945D` · **Tarefa:** `T5` · **Data:** 2026-12-26

## Implementado
- Adicionei a tela “Equipamentos” com filtros por identificação/local, família, cliente e situação.
- Exibi o histórico por equipamento a partir dos itens das OS; cada evento mostra atividade, resultado, observação, responsável/data e próxima data informada quando disponível.
- Adicionei criação de grupos opcionais por cliente e edição dos membros com os endpoints do contrato comum.
- Adaptei a criação de OS para selecionar múltiplos equipamentos do mesmo cliente e indicar a atividade por item.
- A listagem de OS mostra cada atividade e resultado por item e oferece conclusão individual usando `outcome` separado do estado `OPEN/COMPLETED`.
- Mantive as próximas datas específicas de extintor (`nextInspectionDate`, `nextRechargeDate`) e a data genérica opcional (`nextDate`) para extensões futuras.
- O cadastro técnico de extintor continua no módulo existente. O núcleo ainda não oferece POST genérico de equipamento, conforme contrato.

## Arquivos alterados
- `frontend/src/app/App.jsx`
- `frontend/src/themes/equipment/Equipment.jsx`
- `frontend/src/themes/equipment/equipment.css`
- `frontend/src/themes/service-orders/OrderModal.jsx`
- `frontend/src/themes/service-orders/ServiceOrders.jsx`
- `frontend/src/themes/service-orders/CompleteOrderModal.jsx`
- `frontend/src/themes/service-orders/service-orders.css`

## Validação Builder
- `npm run build` em `frontend/`: exit code 0; Vite transformou 1606 módulos e gerou bundle de produção.
- `npm test` em `frontend/`: 13 testes passaram, 0 falharam; o Fixer repetiu build e testes após a correção da timeline.
- Não adicionei testes unitários.
- A integração foi feita contra `api-contract.md`. O backend T3 segue em implementação paralela; a validação de comportamento conectado depende do Fixer e da integração dos dois Builders.
- Após a primeira revisão Fixer, corrigi a timeline para omitir itens de OS ainda abertos/agendados; a revalidação T6 passou. Evidência completa em `fixer-report.md`.

## Limites
- Não incluí formulários técnicos de hidrante, mangueira, válvula, alarme ou iluminação; eles pertencem aos módulos de família.
- O contrato de atividade permite códigos string extensíveis; a seleção base permanece com inspeção/manutenção/recarga para extintores. Os fluxos específicos de cada família ficam para suas execuções.
- Não há cadências, checklists ou status de conformidade regulatória automáticos.

## Revisão
T5 deixada em `review` para o Fixer independente. O Fixer deve verificar correspondência com DTO, build, comportamento multi-item, histórico e preservação do fluxo legado antes de aprovar.
