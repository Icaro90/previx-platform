# Tasks

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Avaliar intenção atual, contratos por família, recomendação e critérios | — | review |
| T2 | designer | Revisar fluxo, arquitetura, compatibilidade entre extintores e registro comum, riscos e necessidade de decisão humana | T1 | pending |
| T3 | designer | Reabrir checkpoint vigente após T2 depender de T1 em review | — | completed |
| T4 | builder | Implementar cadastro central preservando páginas e contratos por família (escopo inicial incompleto; supersedido) | T3 | blocked |
| T5 | fixer | Revisar independentemente a implementação, contratos, testes e build | T4 | pending |
| T6 | builder | Implementar cadastro central para todas as famílias, registrar adapters ausentes e cobrir fluxos | T3 | ready |
| T7 | fixer | Revisar independentemente T6, os contratos, testes e build | T6 | pending |

## Feedback do Designer (T3)
Cadastro central por família é compatível com a arquitetura e não requer decisão humana se as páginas operacionais forem mantidas. `ExtinguisherJpaEntity` compartilha `@MapsId`/ID com `EquipmentJpaEntity` e a validação V2 cobre contagens/IDs/clientes. Porém `POST /api/equipment` exige extensão de família e não há extensão `EXTINGUISHER`. Portanto, extintores devem continuar usando o formulário/`POST /api/extinguishers`; demais famílias usam o contrato atual de `/api/equipment`. Não alterar contratos, IDs nem migrar dados neste escopo. Evidência completa em `designer-review.md`.

T4 depende do checkpoint vigente T3. O Noventa cria T5 Fixer automaticamente como validação independente de T4; nenhum Builder foi reivindicado/iniciado.

## Substituição de escopo
T4 permanece bloqueada e não deve ser retomada: sua descrição encaminhava famílias hidráulicas ao endpoint genérico antes de registrar seus adapters como beans. T5 segue ligada a T4 e não valida a substituta. T6 é a tarefa vigente e inclui `HydrantFamilyExtensionAdapter`, `FireHoseFamilyExtensionAdapter` e `ValveFamilyExtensionAdapter`, os testes backend existentes `EquipmentApiContractTest`/`EquipmentFamilyExtensionTest` e novo teste frontend `equipmentCreateFlow.test.jsx`; não referencia o inexistente `Equipment.test.jsx`. T7 é o Fixer automático de T6. Ambas aguardam execução do usuário/coordenação; nenhum Builder foi iniciado.


## Reabertura do checkpoint
T2 permanece pendente e depende de T1 (em review), portanto não é reivindicável. O Planner reabriu a checagem pelo procedimento Noventa criando T3 (architecture-review) sem dependências, que passa a ser o checkpoint vigente. Nenhum Builder está liberado até T3 concluir.
