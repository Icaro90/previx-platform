# Fixer revalidation — UI hidrantes, mangueiras e válvulas

**Execução:** `TASK-66287EFA` · **Builder correction:** `T5` · **Fixer:** `T6` · **Data:** 2026-12-26

## Veredito: PASS para a correção isolada
- `HydrantFamilyPanel.jsx` usa `disabled={Boolean(editor.item)}` no seletor de família. Em criação, `editor.item` é nulo e a escolha permanece habilitada; em edição, a família não pode mudar, então o handler que limpa `details` não é acessível.
- Não alterei código de produto. O módulo continua fora do grafo de rotas integrado; este PASS cobre a imutabilidade da família e parsing/build/testes, não a feature fim a fim.

## Evidências independentes
- `npm run build` em `frontend/`: passou; Vite transformou 1606 módulos.
- `npm test` em `frontend/`: passou, 13/13.
- Transformação explícita de `src/themes/hydrants/HydrantFamilyPanel.jsx` com Vite `transformWithEsbuild`: passou.

## Cleanup
Nenhum arquivo temporário de validação foi criado. `frontend/dist` foi preservado como artefato de build do projeto.
