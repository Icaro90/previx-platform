# Especificação — Remoção de tokens de acesso

## Solicitação original
Remover a opção e os endpoints de geração de token de acesso para usuários. O primeiro acesso deve usar uma conta de login com troca obrigatória de senha, conforme TASK-5A8A66C2.

## Contexto verificado
- `POST /api/customers/{id}/access/first-access-token` em `ExtinguisherApiController` emite token de primeiro acesso.
- A resposta de criação do cliente expõe `firstAccessToken`.
- `CustomerModal.jsx` exibe e copia o token; a tela de login expõe modos de primeiro acesso, redefinição por token e solicitação de token.
- `AccountAccessController` também expõe endpoints de emissão de tokens para primeiro acesso e redefinição.
- `POST /api/auth/login` emite JWT Bearer para sessão/API. Esse JWT é distinto dos tokens de primeiro acesso e redefinição e permanece necessário para autenticação.
- Há endpoint administrativo `POST /api/customers/{id}/access/require-password-change` para marcar troca de senha obrigatória.

## Requisitos confirmados
1. Remover a emissão e apresentação de códigos one-time de primeiro acesso e redefinição para contas de usuário.
2. O onboarding deve ser integrado com TASK-5A8A66C2: conta de login criada com credencial inicial e troca obrigatória de senha no primeiro login, sem token de ativação.
3. Manter JWT Bearer de login e renovação/revalidação de sessão; não confundir JWT de sessão com códigos one-time administrativos.
4. Para conta ativa, manter o caminho administrativo de exigir troca de senha no próximo login, se Designer confirmar que o contrato atual é suficiente.
5. Remover UI, endpoints, DTOs e testes que existam exclusivamente para emitir/usar códigos one-time; preservar APIs e fluxos sem token que ainda atendam aos requisitos.
6. Não remover colunas/dados persistidos de códigos antigos nesta entrega sem uma migração de dados aprovada; parar de emitir/aceitar esses códigos pode ser feito sem apagar histórico.

## Implementação vinculada ao primeiro acesso
- Primeiro acesso usa login cadastrado, nova senha e confirmação; não exige nem revela código.
- Reset administrativo marca `mustChangePassword` e mantém o login normal seguido da troca obrigatória.
- Contas inativas são bloqueadas pelo backend.
- JWT Bearer de sessão permanece.

## Dependências e bloqueios
- Dependência obrigatória: TASK-5A8A66C2 definir e revisar o fluxo de credencial inicial/troca obrigatória.
- T2 (Designer) é gate obrigatório antes de liberar Builder.
- Confirmar no checkpoint de design se o pedido cobre também o fluxo de “esqueci minha senha” e os pedidos de redefinição existentes, ou somente tokens de primeiro acesso. A recomendação do Planner é eliminar todos os códigos one-time de conta e manter somente a ação administrativa de exigir troca no próximo login; a decisão de produto não deve ser presumida.

## Critérios de aceite
- Não existe opção administrativa de gerar código de primeiro acesso ou redefinição.
- Nenhum endpoint emite códigos one-time para usuários após o fluxo substituto de TASK-5A8A66C2 ser implementado.
- Uma conta recém-criada consegue concluir o primeiro login e é obrigada a definir senha própria sem código one-time.
- Login de sessão por JWT Bearer e autorização das APIs continuam funcionando.
- Contas antigas que ainda estejam pendentes são tratadas pelo fluxo substituto ou ficam identificadas como bloqueio de migração; não são ativadas silenciosamente.
- Testes cobrindo contratos removidos e fluxos mantidos passam.
