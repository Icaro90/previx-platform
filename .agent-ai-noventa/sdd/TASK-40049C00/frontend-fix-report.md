# Fixer review — frontend T23

## Escopo revisado

Revisão independente dos fluxos de primeiro acesso, reset, criação de cliente, fila ADMIN e contrato consumido pelo React.

## Evidências

- `npm test`: 11/11 testes passaram.
- `npm run build`: Vite 7.3.8 passou, transformou 1603 módulos.
- `Login.jsx` usa mensagem neutra ao solicitar reset e não apresenta token ao solicitante. Primeiro acesso e reset consomem token para definir senha e retornam ao login; não autenticam.
- `InvitationAdmin.jsx` lista solicitações e contas sem primeira senha, e só mostra token após ação ADMIN para entrega manual.
- `CustomerModal.jsx` exige username no cadastro quando ADMIN, exibe o token inicial uma vez e não envia username em edição.
- O backend Builder confirmou que implementa `POST /api/auth/password-reset/complete` com `{token,password}` e resposta `204`; o contrato compartilhado ainda precisa registrar esse endpoint.

## Finding aberto

**F-25-1 — criação rápida de cliente no dashboard não respeita a regra ADMIN e não envia username.**

- Arquivos: `frontend/src/themes/dashboard/Dashboard.jsx` e `frontend/src/App.jsx`.
- Evidência: `App` passa `isAdmin` ao tema ativo, mas `Dashboard` não o recebe; o botão rápido “Cadastrar cliente” aparece a todos e abre `CustomerModal` sem `isAdmin`. Como o modal assume `false`, ADMIN não vê o campo username e submete o POST sem o dado obrigatório; USER também vê a ação de cadastro.
- Correção solicitada ao Builder: passar `isAdmin` para `Dashboard`, exibir a ação apenas para ADMIN e repassar `isAdmin` a `CustomerModal`.
- Impacto: o caminho principal “Novo cliente” da carteira funciona, mas a ação do dashboard fica incompatível com o contrato obrigatório de conta e com a autorização ADMIN-only.

## Estado

**T23 não aprovado ainda.** O Builder recebeu a finding e deve corrigir e avisar para revalidação. A discrepância documental do endpoint de completar reset foi reportada ao Planner; Backend confirmou o endpoint e o Planner atualizará `api-contract.md`.

## Revalidação Fixer — T27 (T23 + T26)

### Resultado
**Aprovado.** A correção do dashboard removeu F-25-1; não encontrei findings novos no escopo frontend.

### Verificações
- Dashboard recebe `isAdmin`; a ação rápida e o `CustomerModal` de criação aparecem apenas para ADMIN. A tela de clientes também mantém criação ADMIN-only.
- Cliente novo exige username no formulário e envia esse campo somente no POST. Edição mantém username fora do payload.
- Login oferece Primeiro acesso, pedido de redefinição com confirmação genérica e consumo de token. Os fluxos de completar senha usam endpoints distintos e retornam ao login; não criam sessão.
- Admin UI lista pedidos de reset e contas sem primeira senha, e permite emitir token para entrega manual. Não encontrei UI ou rota de login por código de convite; referências remanescentes a `InvitationAdmin`/`invite-code-panel` são apenas nomes internos de componente/CSS.
- O endpoint consumido para completar reset é `POST /api/auth/password-reset/complete`, registrado no contrato compartilhado com `{token,password}` e `204`.
- A UI de cadastro consome a resposta de criação conforme contrato: `customer`, `userAccount` e `firstAccessToken`.
- `npm test`: 11/11 passaram.
- `npm run build`: passou (Vite 7.3.8; 1603 módulos).

### Findings
Nenhum finding aberto.

### Estado
T23 e T26 aprovados após revalidação. T27 concluído. T25 foi o review inicial que identificou F-25-1; finding corrigido e aprovado nesta rodada.
