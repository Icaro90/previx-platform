# Plan

## Estado

Designer revisou o fluxo e o contrato. Produto confirmou convites apenas; não existe cadastro público. Bootstrap ADMIN é o operador atual configurado por environment. Builders podem iniciar após receberem este contrato.

## Arquitetura e UX

- Backend: manter hexagonal; usar adaptador de persistência de usuários e convites, casos de uso de criação/aceite, BCrypt e JWT com claim de role. A configuração atual de operador permanece como bootstrap `ADMIN`; convidados recebem `USER`. Role só distingue a criação de convites nesta entrega.
- Frontend: tema auth ganha modo “Tenho um convite”; admin ganha área mínima para gerar convite e copiar código/link. Não enviar e-mail.
- Contrato completo em `auth-api-contract.md`.

## Tarefas e dependências

1. Designer T11: contrato/fluxo revisado (concluído antes dos Builders).
2. Backend Builder T12: persistência de usuários/convites, operações hexagonais e autorização (depende de T11).
3. Frontend Builder T13: aceitar convite e UI admin para gerar/copy convite (depende de T11, consumindo contrato congelado).
4. Fixer T14: revisar T12 e T13 individualmente, registrar findings, pedir correções, revalidar; só então aprovar cada tarefa.

Builders podem implementar em paralelo por serem áreas diferentes. Fixer começa cada revisão assim que a respectiva Builder estiver em `review`; não precisa aguardar a outra entrega.

## Fora de escopo

E-mail automático, cadastro aberto, confirmação de e-mail, recuperação de senha, refresh tokens, multiempresa e gestão avançada de contas/roles.

## Rationale de produto

- Cadastro público foi explicitamente rejeitado pelo usuário. O fluxo é por convite; o admin compartilha o código fora do app porque não há serviço de e-mail configurado.
- O bootstrap atual via environment permanece como `ADMIN`; contas aceitas por convite recebem somente `USER`. A autorização `ADMIN` cobre apenas criação de convites, sem introduzir RBAC amplo.
- Não há campos de empresa no convite porque a instalação continua single-company.
