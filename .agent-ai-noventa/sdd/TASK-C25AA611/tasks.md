# Tasks — Contagem do histórico

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Confirmar escopo e registrar especificação/plano | — | completed |
| T2 | designer | Revisar alvo do ícone, badge, acessibilidade, contrato e riscos | T1 | pending |
| T3 | builder | Mostrar contagem de histórico por equipamento, inclusive zero, e validar comportamento | T2 | pending |
| T6 | fixer | Revisar implementação/contrato e executar validação focada independente | T3 | pending |

## Arquivos previstos
- `frontend/src/themes/equipment/Equipment.jsx`
- `frontend/src/themes/equipment/equipment.css` se o padrão visual exigir estilo do badge
- teste focado no módulo `equipment` se a implementação criar uma função isolável; hoje não há teste específico de `Equipment.jsx`.

## Nota de coordenação
- O CLI contém um T5 Fixer acidental criado sem dependência por uma chamada malformada; o CLI não permite cancelá-lo sem sessão reivindicada. Não o liberar. T6 é a validação planejada e depende de T3.
