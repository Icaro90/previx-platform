# Plan — primeiro acesso e redefinição de senha

## Estado

O usuário confirmou conta interna da prestadora vinculada ao Customer (sem portal de cliente) e link/token único gerado por ADMIN para entrega manual. Designer concluiu v3: reset solicitado em login entra na fila ADMIN, com mensagem genérica; token é mostrado uma vez apenas ao ADMIN; sem SMTP.

## Fluxo existente

- `UserAccountJpaEntity`: username normalizado, password hash e role; sem vínculo Customer. ADMIN inicial usa propriedades de ambiente.
- Convites admin-only persistem username + hash de invitation code + expiração + consumedAt. A UI mostra o código uma vez para entrega externa; não há SMTP.
- A tela de login hoje oferece aceite de convite por código. Login normal é username/password e JWT.
- O cadastro de Customer não cria usuário. Customer guarda e-mail de contato não verificado.

## Contrato a fechar com Designer

- Tokens de primeiro acesso/reset são aleatórios, armazenados como hash, de uso único e expiram em 24 horas. Senha nunca é alterada só com username.
- No cadastro de Customer novo, ADMIN informa username obrigatório e cria usuário pendente de senha; recebe link/token de first-access uma vez para entrega externa. Customer legado sem conta não é migrado automaticamente.
- Criar Customer fica ADMIN-only para garantir conta/username obrigatório. A UI e o endpoint bloqueiam USER; restantes permissões atuais de USER seguem preservadas.
- Solicitação pública cria pedido interno; resposta genérica para evitar enumeração. ADMIN lista pedidos e emite token de reset; UI/API administrativa exige ADMIN.
- Token altera senha; não autentica nem emite JWT. Login permanece username/password.
- Remover endpoints e UI públicos/admin de criação/aceitação de convite por código, preservando contas USER existentes, ADMIN via env e JWT username/senha.
- Usuário ligado ao cliente segue sendo interno. Não introduzir autorização/isolamento por Customer sem requisito explícito.

## Divisão após checkpoint

- Backend: customer/user linkage e username único; emissão/consumo de primeiro acesso e reset; contrato seguro e persistência; convites substituídos sem quebrar contas atuais; testes de validade, expiração, consumo, não enumeração e autorização.
- Frontend: username no cadastro de Customer; botão/fluxo Primeiro acesso; solicitação/fluxo de reset; controles ADMIN para token manual; remover UI de aceitar convite/código.
- Frentes escrevem em `backend/` e `frontend/` respectivamente. Fixer independente revisa cada entrega e testa contrato/build antes de concluir.

