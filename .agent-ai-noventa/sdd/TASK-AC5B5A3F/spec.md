# Especificação: convite e cadastro de usuários

## Solicitação original

Adicionar opção de cadastro na área de login, com acesso restrito a usuários convidados pelo administrador. Após aceitar o convite e criar senha, o usuário deve conseguir entrar no Brasa.

## Decisão confirmada pelo usuário

- Não há cadastro público. Somente pessoas convidadas por um administrador podem criar conta.
- O MVP permanece em uma instalação de uma prestadora, sem isolamento multiempresa.

## Requisitos funcionais

- A conta atual configurada por `APP_AUTH_USERNAME`/`APP_AUTH_PASSWORD` é o administrador inicial e recebe role `ADMIN`.
- Um administrador autenticado pode criar um convite para um username único. O sistema gera código aleatório, de uso único, com expiração padrão de 24 horas.
- Sem serviço de e-mail configurado, a UI administrativa mostra o código/link uma única vez para o administrador compartilhar por canal externo. Não registrar token bruto em logs.
- Na tela de login, a opção “Tenho um convite” abre o formulário de aceite. O convidado informa o código e define uma senha. A conta recebe role `USER`; depois do aceite, o usuário faz login normalmente.
- Usuários e convites ficam persistidos no armazenamento existente. A senha é armazenada somente com BCrypt. Nome de usuário é único sem diferenciação de maiúsculas/minúsculas.
- O usuário configurado por ambiente continua válido como bootstrap do administrador; novas contas persistidas recebem role `USER`.
- APIs de convites exigem JWT e role `ADMIN`; APIs de negócio exigem autenticação e aceitam qualquer usuário existente. O endpoint de aceite é público, mas exige código válido, não expirado e ainda não usado.
- Login continua com username/password e emite JWT incluindo role. Tokens das contas persistidas e do administrador inicial seguem o mesmo formato.

## Segurança e limites

- Não permitir self-signup sem convite, recuperação de senha, refresh token, edição de roles ou multiempresa.
- Guardar somente hash do convite; consumir o convite atomicamente no aceite para impedir reutilização.
- Senhas nunca são registradas em logs. Código de convite nunca é logado; resposta de criação é exibida uma vez.
- Invalidar credencial quando o convite expirou ou foi usado; responder com erro genérico para convite inválido.
- Exigir senha com no mínimo 12 caracteres e no máximo 72 caracteres, sem truncamento silencioso pelo BCrypt.

## Critérios de aceite

- Usuário sem convite não consegue cadastrar conta.
- ADMIN consegue gerar convite, recebe código uma vez e apenas ADMIN pode acessar a operação.
- Convite válido cria um usuário persistido sem devolver JWT; esse usuário consegue fazer login e acessar endpoints protegidos.
- Convite expirado, usado ou inválido é recusado; username duplicado é recusado sem criar segunda conta.
- Usuário comum não consegue gerar convites; ADMIN e USER conseguem usar APIs operacionais.
- A interface mostra login e aceite de convite, e uma área administrativa para gerar convite. A tela permite copiar o código/link sem enviar e-mail.
- Fixer revisa backend e frontend separadamente antes de liberar cada Builder.

## Hipótese de entrega

- Convite compartilhado manualmente pelo administrador, pois ainda não existe integração de e-mail. Se o produto exigir envio automático, deve ser uma tarefa separada com configuração SMTP/provedor.
