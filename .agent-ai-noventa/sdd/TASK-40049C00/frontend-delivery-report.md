# Builder delivery — frontend T23

## Implementação

- `Login.jsx` substitui aceite de convite por modos Login, Primeiro acesso, Solicitar redefinição e Definir nova senha. First-access/reset consomem token com senha e voltam ao login; token não autentica.
- Requests públicos de reset sempre mostram confirmação genérica. A UI não exibe token ao solicitante.
- Links `?mode=first-access&token=...` e `?mode=reset-password&token=...` preenchem o fluxo de senha e limpam query/token do histórico do navegador.
- `InvitationAdmin.jsx` agora mostra fila de reset e contas pendentes de primeiro acesso; emite/reemite e mostra token somente uma vez para ADMIN copiar e entregar manualmente.
- Customer create é oferecido somente a ADMIN. Formulário exige username, envia-o no POST e exibe uma única vez o token inicial retornado. Edição não altera vínculo/username. USER continua sem ação de criar cliente e mantém edição disponível.
- API alinhada ao backend Builder: `POST /api/customers` response `{ customer, userAccount, firstAccessToken }`; `POST /api/auth/first-access/complete`; `POST /api/auth/password-reset-requests`; Admin GET das duas filas e POST de emissão.
- Adicionado `authFlow.js` e testes para links de acesso, separação de endpoints e política de 12–72 caracteres.

## Validação executada

- `npm test`: 11/11 testes passaram, 0 falhas.
- `npm run build`: passou com Vite 7.3.8, 1603 módulos.

## Limite conhecido

Não há dependência de testes DOM no frontend atual. Os testes cobrem helpers de fluxo e o build valida bundling; T25 deve revisar a experiência e compatibilidade com a implementação backend antes de aprovar.

## Status

T23 foi deixada em `review`, aguardando validação independente do Fixer T25.

## Correção T26 — F-25-1

- `Dashboard` agora recebe `isAdmin`; a ação rápida “Cadastrar cliente” e o `CustomerModal` correspondente só são renderizados para ADMIN. O modal recebe `isAdmin`, portanto exige username e envia-o no cadastro rápido. A edição de clientes continua no tema `Customers` para os papéis que já a tinham.
- `npm test`: 11/11 testes passaram após a correção.
- `npm run build`: passou com Vite 7.3.8, 1603 módulos.
- O fluxo React de conclusão de reset usa `POST /api/auth/password-reset/complete` com `{ token, password }` e espera `204`; a implementação/backend confirmou essa rota. O contrato compartilhado deve registrá-la.
- T26 permanece em `review` aguardando revalidação independente de T25; T23 também não deve ser concluída até essa aprovação.

