# Specification

## Solicitação original
criar usuario de login com senha temporaria obrigando troca no primeiro acesso sem token de ativacao

## Requisitos confirmados
- O cadastro de usuário precisa criar uma conta que possa autenticar com uma credencial inicial.
- A conta deve exigir troca de senha no primeiro acesso.
- O primeiro acesso não deve depender de token de ativação.
- Preservar autenticação JWT, persistência de contas e arquitetura hexagonal existentes.
- Não alterar tokens de sessão JWT; a solicitação trata do token avulso de ativação/primeiro acesso.

## Evidências do fluxo atual
- `AccountAccessApplicationService.provisionForCustomer` cria uma senha aleatória inutilizável, gera um token avulso de primeiro acesso por 24 horas e persiste somente os hashes.
- `Login.jsx` mostra um formulário “Primeiro acesso” que exige esse token para definir a primeira senha.
- O modelo de conta já contém `mustChangePassword` e o fluxo de troca obrigatória após autenticação.
- O sistema não tem SMTP; tokens e senhas temporárias precisam ser compartilhados fora da aplicação.

## Decisões confirmadas
- No primeiro acesso, a pessoa informa o login já cadastrado e digita a nova senha em dois campos (senha e confirmação). Não há senha temporária, código de ativação ou token.
- A pessoa confirmou que aceita o risco de primeira ativação baseada apenas no login. Qualquer pessoa que conheça o login de uma conta habilitada pode reivindicá-la; esse risco foi aceito para este fluxo.
- Uma conta vinculada a cliente desabilitado não pode concluir o primeiro acesso, autenticar nem usar a sessão existente.
- O reset administrativo usa o login normal: o administrador marca `mustChangePassword`, e a próxima autenticação válida recebe uma sessão limitada até definir nova senha.
- JWT Bearer de sessão permanece. Códigos one-time de ativação e redefinição deixam de ser emitidos e aceitos.

## Critérios de aceite
- Cadastro de cliente cria conta pendente vinculada ao login, sem retornar credenciais ou códigos one-time.
- O formulário de primeiro acesso mostra login, nova senha e confirmação; senhas divergentes não são enviadas.
- O backend aceita primeiro acesso apenas para conta pendente vinculada a cliente ativo, com limite de tentativas e resposta que não distingue login inexistente, já ativado ou conta desabilitada.
- Conta desabilitada não autentica no backend e sessões existentes deixam de autorizar chamadas.
- O reset administrativo marca troca obrigatória; a conta autentica pelo login normal e só completa a troca usando a sessão limitada.
- JWT de sessão e APIs protegidas continuam funcionando.
