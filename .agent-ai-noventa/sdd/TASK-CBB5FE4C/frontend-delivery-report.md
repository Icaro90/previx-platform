# Entrega Builder — frontend (T4)

## Alterações
- Movi o composition root `App.jsx` para `frontend/src/app/App.jsx`; `main.jsx` segue como entrypoint.
- Mantive sessão, fetch e resposta HTTP em `shared/api/client.js`.
- Extraí utilitários puros de data, moeda, prazo e rótulos para `shared/lib/formatters.js` e atualizei os temas consumidores.
- Adicionei testes de regressão para os formatadores. Temas de negócio continuam co-localizados; não foram criadas pastas vazias.

## Validação executada
- `npm test` em `frontend/`: sucesso, 13 testes passaram, 0 falhas.
- `npm run build` em `frontend/`: sucesso, Vite transformou 1604 módulos e gerou `dist`.

## Compatibilidade
Nenhuma dependência, endpoint, fluxo de produto ou estilo foi alterado. Não reiniciei o servidor. Tarefa T4 permanece em review para validação independente pelo Fixer.
