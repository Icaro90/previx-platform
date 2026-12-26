# Builder correction — UI hidrantes, mangueiras e válvulas

**Execução:** `TASK-66287EFA` · **Tarefa:** `T5` · **Data:** 2026-12-26

## Correção
- Desabilitei o seletor de família ao editar um equipamento persistido (`editor.item` existe). O valor original permanece visível, sem permitir trocar família e apagar detalhes da extensão mantendo o mesmo EquipmentId.
- A criação continua permitindo escolher família.
- Não alterei rotas compartilhadas, `App.jsx`, API comum ou backend.

## Validação Builder
- `npm run build` em `frontend/`: passou; Vite transformou 1606 módulos.
- `npm test` em `frontend/`: passou, 13/13.
- O módulo ainda não está integrado em `App.jsx`; a validação de importação no bundle e rotas fica para tarefa de integração.

## Revisão
Deixei a correção em `review`; T6 Fixer deve revalidar o bug da família imutável e os testes acima.
