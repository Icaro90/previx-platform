# Plano — TASK-CBB5FE4C

## Decisão do Planner
Tratar como refatoração de localização, não redesenho arquitetural. A estrutura básica já corresponde aos requisitos. Aplicar recomendações específicas do checkpoint Designer, manter profundidade proporcional e nenhum comportamento funcional alterado.

## Alvo aprovado no checkpoint Designer
- Backend: manter `domain`, `application` (incluindo DTOs e portas), `adapter/in/rest`, `adapter/out/{persistence,security}` e `adapter/config`. Separar os tipos aninhados em `domain/Model.java` em arquivos Java próprios no mesmo package; manter `MvpData` agrupado. Imports estáticos `Model.*` e respectivos testes são atualizados. Sem Spring Modulith.
- Frontend: mover composition root `src/App.jsx` para `src/app/App.jsx`, manter `main.jsx` como entrypoint; extrair formatadores/data/status genéricos de `shared/api/client.js` para `shared/lib/formatters.js`; preservar `themes` e `shared` existentes e arquivos de cada tema co-localizados. Sem pastas genéricas vazias.

## Fases e agentes
1. Planner discovery/SDD: concluído.
2. Designer checkpoint: concluído e registrado em `design-review.md`; sem blocker, valida escopo independente.
3. Backend Builder T3: executa somente `backend/`, deixa tarefa em review e informa comandos/evidências.
4. Frontend Builder T4: executa somente `frontend/`, deixa tarefa em review e informa comandos/evidências.
5. Fixer T5 revisa T3 em separado; Fixer T6 revisa T4 em separado. Builder fica em review até aprovação/revalidação individual.
6. Planner consolida diffs, evidências, status e limitações.

## Restrições operacionais
- Não editar processos executando; não reiniciar aplicativo.
- Não alterar contrato/fluxo de produto nem adicionar dependências.
- Escopos de código sem sobreposição: backend e frontend. Arquivos SDD têm owners separados (Planner: spec/plan/tasks/report; Designer: design-review; builders e fixers seus relatórios).
- A validação de cada frente pode ocorrer em paralelo após a respectiva entrega e deve usar build/testes existentes.
