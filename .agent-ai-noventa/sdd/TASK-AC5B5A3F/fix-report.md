# Revisão Fixer — T13 (frontend de convites)

## Escopo e resultado

Revisão exclusiva de T13. T12 backend não foi revisada nem alterada nesta tarefa. T13 aprovada após correção do finding abaixo.

## Verificações

- Login e aceite seguem o contrato: `POST /api/auth/invitations/accept` envia `invitationCode` e `password`; em `201`, retorna ao login com username preenchido e sem autenticação automática.
- Gestão de convites usa `POST /api/auth/invitations` com username aparado e exibe código de uso único apenas na resposta em memória, além de permitir cópia e apresentar expiração.
- Área administrativa só aparece na navegação com claim de sessão `ADMIN`; isso é controle de UX, com autorização real esperada no backend.
- Finding corrigido: removido `maxLength=72`, que impedia entrada longa sem explicação. O submit agora valida comprimento 12–72 e mostra mensagem explícita; o placeholder informa o limite.
- `npm run build` executado após a correção: passou (Vite 7.3.8, 1600 módulos).

## Limites

Não foi feita chamada HTTP contra o backend nesta revisão. T13 aprovada pelo contrato e build; T12 permanece fora do escopo.
