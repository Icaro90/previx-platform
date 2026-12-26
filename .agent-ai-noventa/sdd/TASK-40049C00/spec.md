# Specification — primeiro acesso e redefinição de senha

## Solicitação do usuário

- Na tela inicial de login, substituir a ação de aceitar convite/código por um botão **Primeiro acesso**.
- No cadastro de cliente, permitir definir um login para o sistema.
- O usuário deve definir a senha no fluxo de primeiro acesso.
- Permitir solicitar e concluir redefinição de senha pela tela de login.
- Remover o fluxo de código usado para entrar/aceitar convite; login normal continua com username e senha.

## Fatos observados no projeto

- O app é single prestadora; não há isolamento multiempresa ou acesso externo por cliente definido.
- `Customer` e `UserAccountJpaEntity` são conceitos separados, sem vínculo de conta a cliente.
- O usuário ADMIN inicial vem de `APP_AUTH_USERNAME`/`APP_AUTH_PASSWORD`.
- Usuários adicionais são criados como convite ADMIN-only: código aleatório de uso único e 24h, entregue por canal externo; não há SMTP.
- A tela `Login.jsx` permite username/password e aceite do convite por código.
- O cadastro de clientes persiste dados da empresa/contato, incluindo e-mail, mas não cria credenciais.

## Decisões confirmadas pelo usuário

1. A conta é de usuário interno da prestadora, vinculada ao cliente no cadastro. Não é conta/portal externo do cliente.
2. Primeiro acesso e redefinição usarão link/token de uso único gerado pelo ADMIN e entregue manualmente fora do sistema. Não será configurado SMTP nesta entrega.
3. Não será usado código de convite para login; a tela de entrada terá ação Primeiro acesso e acesso a pedido de reset.
4. Pedido de reset iniciado na tela de login cria uma solicitação interna associada à conta e mostra mensagem genérica igual para usernames existentes/inexistentes. ADMIN vê a fila, emite token e compartilha manualmente; a tela pública nunca revela nem apresenta o token.
5. Cada Customer novo deve receber um username único obrigatório no cadastro e um login interno vinculado. ADMIN recebe o token/link de primeiro acesso uma única vez para entrega manual.
6. Customers antigos sem conta continuam válidos, sem migração obrigatória de login; não quebrar acessos existentes.
7. Cadastro de Customer passa a ser ADMIN-only, garantindo que cada Customer novo receba login no mesmo fluxo. Outros privilégios atuais de USER permanecem; não introduzir isolamento por Customer.

O e-mail de contato do Customer não será tratado como verificado. O link/token ADMIN é a prova de posse; conhecer username não basta. O vínculo do usuário ao cliente não cria, por si só, portal externo nem isolamento de consultas que o usuário não solicitou. Usuário define a senha pelo link/token; autenticação posterior continua username + senha.

## Critérios de aceitação

- No cadastro de cada novo cliente, exigir username único para uma conta interna vinculada; ADMIN recebe o token/link inicial uma única vez para entrega manual.
- POST de criação de Customer exige ADMIN; usuário USER recebe 403. Leitura e permissões restantes atuais não mudam.
- A tela inicial oferece Primeiro acesso para definir senha por token/link de uso único ADMIN-gerado; a aceitação do convite/código não fica como fluxo de login.
- A tela de login permite solicitar reset, e senha nova é definida por token/link único ADMIN-gerado entregue manualmente.
- Definir operação/admin UI para gerar e exibir tokens uma só vez, mantendo token hash, expiração e consumo no backend; username sozinho nunca autoriza mudança de senha.
- Administrador consegue ver e processar pedidos de reset pendentes, sem e-mail/SMTP e sem expor tokens na página pública.
- Associar de forma explícita a conta interna ao Customer, preservar ADMIN existente e não introduzir portal/tenant scoping nesta tarefa.
- Tokens têm validade curta de 24 horas, uso único e consumo atômico; backend persiste só o hash e não registra segredo em logs.
- Remover o fluxo/rotas de criação e aceite de convite por código; contas já provisionadas e login username/senha permanecem funcionais.
- Reset request só gera pedido para conta provisionada/ativa; resposta pública permanece genérica para nomes inexistentes e conta indisponível.
- Senhas continuam armazenadas apenas como hash BCrypt; login por username/senha emite JWT.
- Cobrir estados de token (válido, expirado, usado, inválido), unicidade de username, autorização e testes de UI.

