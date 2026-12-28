# Checkpoint de arquitetura — primeiro acesso e troca obrigatória

## Resultado

**Checkpoint aprovado; risco de produto aceito pelo usuário. O estado Noventa aguarda confirmação interativa da decisão já dada no chat.**

## Fluxo escolhido pelo usuário

- A pessoa escolhe “Primeiro acesso”, informa o login e define/confirma uma senha, sem token de ativação.
- Conta desabilitada não pode autenticar.
- Após reset solicitado pelo administrador, a pessoa usa login normal e o sistema exige troca da senha.
- O usuário confirmou que aceita o risco de permitir o primeiro acesso baseado somente no username, sem senha temporária nem código.

## Evidência e risco aceito

O fluxo atual usa um código de primeiro acesso de uso único para provar que a pessoa recebeu a credencial de ativação. Com a decisão aceita pelo usuário, qualquer pessoa que conheça o username pode definir a senha e assumir uma conta habilitada. Username não é prova de identidade; esse risco é conhecido e aceito para o fluxo solicitado.

## Direção técnica

Implementar o fluxo escolhido: username, nova senha e confirmação, sem token de ativação nem senha temporária. A resposta pública não deve revelar se o username existe. Não expor nem devolver credenciais geradas.

Para contas ativas, a ação administrativa existente `require-password-change` pode marcar `mustChangePassword`; o login normal autentica com a senha atual e só permite completar a nova senha.

## Safeguards obrigatórios

- O backend nega login e conclusão de primeiro acesso para contas desabilitadas; ocultar o botão na UI não é suficiente.
- Após autenticação inicial/reset, `mustChangePassword` restringe a sessão às operações de troca de senha até concluir a alteração.
- Manter JWT Bearer de sessão; remover somente códigos avulsos de ativação/reset.
- Aplicar limite de tentativas ao endpoint de primeiro acesso e respostas que não revelem a existência do username.

## Liberação

O Designer não identifica outra decisão técnica pendente. O usuário aceitou o risco, e o Planner registrou a confirmação Noventa `TASK-5A8A66C2/T3` como pergunta operacional pendente. Builder pode ser liberado depois que a confirmação interativa for registrada pelo CLI. Fixer deve revisar a guarda backend para conta desabilitada, `mustChangePassword`, JWT Bearer, limite de tentativas e resposta uniforme.
