# Especificação de autenticação JWT

## Objetivo

Proteger o painel Brasa e todas as APIs de negócio com login e tokens JWT, mantendo a arquitetura hexagonal no backend e a organização React por temas no frontend.

## Requisitos

- Endpoint público `POST /api/auth/login` recebe `username` e `password`; sucesso responde `{ accessToken, tokenType: "Bearer", expiresIn, username }`.
- Credenciais são configuradas pelo operador via propriedades/variáveis de ambiente; não há cadastro público de usuários neste MVP.
- Exigir credenciais e chave JWT configuradas no ambiente; não fornecer credenciais ou chave secreta padrão, nem para desenvolvimento. Documentar comandos para configurar valores locais.
- Senhas são verificadas com hash BCrypt; nunca armazenar ou registrar senha em texto puro.
- JWT assinado com chave configurável, expiração definida e validação em todas as rotas `/api/**` exceto login.
- APIs de negócio exigem `Authorization: Bearer <token>` e respostas 401 para token ausente/inválido/expirado.
- Frontend mostra login sem token, mantém o token somente em memória, envia bearer em cada chamada, encerra sessão após 401 e oferece logout.
- A aplicação continua same-origin; arquivos estáticos e recursos de frontend são públicos para que a tela de login carregue.
- Não implementar refresh tokens, cadastro, recuperação de senha, RBAC ou multiempresa.

## Critérios de aceite

- Login válido retorna JWT e permite consultar APIs protegidas.
- Credenciais inválidas recebem 401 e não revelam se usuário ou senha falhou.
- APIs negam acesso sem token e token inválido/expirado.
- Frontend redireciona visualmente para login, mantém a sessão durante a navegação e encerra ao sair ou em 401.
- Segredos e credenciais não são fixados no código nem têm defaults; documentação explica configuração local e de produção.
- Fixer revisa cada entrega Builder antes de concluir suas tarefas.

## Decisões / hipóteses

- Instalação de uma prestadora; um usuário operador configurado via ambiente é suficiente para este MVP.
- Token fica em memória (não localStorage), reduzindo persistência de credencial no browser; atualizar a página exige novo login.
- Chave JWT e credenciais são obrigatórias por configuração externa e devem ser mantidas em secret manager/environment seguro em produção.
