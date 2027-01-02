# Specification — primeiro acesso e conta desabilitada

## Solicitação

Reorganizar o primeiro acesso da conta de usuário vinculada a um cliente: a tela começa pedindo somente o login; depois de validar o login, se a conta for elegível, revelar campos para nova senha e confirmação. Se não existir conta com esse login, informar claramente que o login não foi encontrado. Se a conta existir, mas o cliente estiver desabilitado, informar claramente o estado desabilitado. No login normal, também explicar explicitamente quando uma conta válida estiver desabilitada, em vez de usar apenas a mensagem genérica de credenciais.

## Decisões de produto confirmadas

- A prova de identidade no primeiro acesso é somente o login. O usuário aceita o risco de outra pessoa que conheça o login assumir a conta.
- Não introduzir token, link de e-mail, senha temporária, envio de mensagem ou outra prova de identidade nesta mudança.
- A troca administrativa de senha já existe: no próximo login normal, o usuário autentica com a senha atual e então recebe um token limitado para escolher uma nova senha. Essa lógica permanece separada do primeiro acesso.
- Não adicionar nesta tarefa uma ação “resetar senha” à linha da carteira. A análise de visibilidade dessa ação é uma recomendação separada; o usuário ainda não aprovou sua inclusão visual.

## Estado atual verificado

- `Login.jsx` entra em modo `first-access` e atualmente mostra login e senha na mesma etapa; o envio chama `POST /api/auth/first-access/complete`.
- `AccountAccessController` expõe a conclusão de primeiro acesso, mas não uma verificação prévia do login.
- A conclusão atual responde `204` sem distinguir conta inexistente, primeiro acesso já concluído ou cliente desabilitado: o caso de falha booleana do adapter é descartado pelo application service.
- A elegibilidade efetiva requer `firstAccessPending`, associação com cliente e `customer.active=true`.
- `UserAccount` não tem flag independente `active`; conta desabilitada significa que o cliente vinculado está com `active=false`. O login filtra cliente inativo antes de validar a senha e `AuthExceptionHandler` usa resposta genérica.
- O `AuthenticationRateLimitFilter` limita login e conclusão de primeiro acesso com o limite de login; o novo preflight público deve entrar no mesmo controle de abuso.
- O endpoint administrativo `POST /api/customers/{id}/access/require-password-change` continua admin-only e scopa a consulta pelo `providerId` atual.

## Requisitos funcionais

1. Ao selecionar “Primeiro acesso”, mostrar inicialmente apenas o campo de login e uma ação para verificar/continuar.
2. A checagem informa um dos estados mínimos: `ELIGIBLE`, `NOT_FOUND`, `DISABLED` ou `ALREADY_ACTIVATED` (nomes internos podem seguir convenção existente).
3. `ELIGIBLE`: revelar nova senha e confirmação; validar comprimento de 12–72 caracteres e igualdade da confirmação no frontend, mantendo validação no backend.
4. `NOT_FOUND`: mostrar uma mensagem clara de login não encontrado, sem revelar outros dados de conta ou empresa.
5. `DISABLED`: não revelar campos de senha e mostrar que a conta está desabilitada e que o usuário deve procurar o responsável pela prestadora.
6. `ALREADY_ACTIVATED`: explicar que o primeiro acesso já foi concluído e orientar retorno ao login normal.
7. A conclusão revalida estado de conta e cliente no backend; se a elegibilidade mudar entre checagem e conclusão, responder claramente sem salvar senha.
8. No login normal, credenciais corretas de uma conta vinculada a cliente inativo devem receber explicação clara de conta desabilitada. Usuário inexistente ou senha incorreta continuam recebendo resposta genérica.
9. Nenhum endpoint deve devolver senha, hash, token de primeiro acesso/reset ou identificadores internos no fluxo de checagem.
10. Consultas e alterações administrativas continuam isoladas por prestadora (`providerId`). A checagem pública é pela chave global de login normalizada já usada pelo login; não retorna nome de cliente ou prestadora.
11. A checagem pública e a conclusão devem obedecer ao rate limit local de autenticação. A limitação por IP permanece uma mitigação best-effort da configuração atual, não proteção distribuída.
12. Preservar o comportamento de redefinição administrativa: usuário que concluiu primeiro acesso ainda faz login normal com a senha atual e completa a troca obrigatória por token de escopo limitado.

## Contrato de API proposto

- Adicionar endpoint público de preflight, preferencialmente `POST /api/auth/first-access/check` com `{ "username": "..." }`. Responder apenas o estado de elegibilidade; evitar GET para não colocar login em URL/logs/proxies.
- Adicionar o endpoint ao `AuthenticationRateLimitFilter`, contando contra limite de login existente, a menos que Designer justifique limite separado sem aumentar exposição.
- Manter `POST /api/auth/first-access/complete` como conclusão. Alterar sua resposta/erro para distinguir estado não elegível e desabilitado caso o estado tenha mudado depois do preflight; nunca retornar sucesso falso.
- Se Designer recomendar contrato diferente, registrar a razão e conservar os estados/requisitos funcionais.

## Critérios de aceite

- A etapa inicial mostra login somente; os campos de senha aparecem apenas para `ELIGIBLE`.
- Os estados inexistente, desabilitado e primeiro acesso já concluído têm mensagens específicas e acessíveis; nenhum estado mostra dados além do login digitado e motivo mínimo.
- Cliente desabilitado não consegue concluir primeiro acesso nem iniciar sessão normal. Login normal diferencia conta desabilitada apenas depois de validar a senha, mantendo resposta genérica para login inexistente/senha incorreta.
- A checagem e conclusão são limitadas por taxa; a conclusão revalida sob transação/lock para evitar corrida entre preflight e alteração de status.
- Política de identidade login-only está documentada como risco aceito pelo usuário; nenhum token/link/entrega externa é acrescentado.
- Revisão independente cobre contrato, enumeração de contas, limitação de taxa, condição de inatividade e compatibilidade com troca de senha obrigatória existente.

## Fora de escopo

- Esqueci minha senha ou recuperação para pessoa que perdeu a senha atual.
- Tornar a ação administrativa “Exigir troca de senha no próximo acesso” visível diretamente na tabela de Clientes; registrar como possível melhoria separada, sem implementação presumida.
- Alterar o ciclo de vida ou a habilitação do cliente além de usar `customer.active` como estado atual.
- Criar SMTP, entrega de códigos, token de reset, credencial temporária ou MFA.

## Riscos e mitigação

- **Assunção de conta por conhecimento do login — risco aceito pelo usuário:** manter a política sem segredo adicional como decidido; limitar respostas à enumeração explicitamente pedida, evitar dados auxiliares e aplicar rate limit antes do lookup.
- **Enumeração/força bruta do endpoint de preflight:** rate limit IP usando o mecanismo existente, resposta sem PII, sem cache (`Cache-Control: no-store`), e não retornar login normalizado; documentar limite local por instalação e ausência de distribuição.
- **Login normal revelar estado inativo:** revelar desabilitado só depois de senha correta; para desconhecido/senha incorreta usar o mesmo status e corpo genérico atuais.
- **Corrida entre preflight e conclusão:** revalidar com lock na transação de conclusão; a interface não é fonte de autorização.
- **Confundir cliente desabilitado com usuário desabilitado:** comunicar que `customer.active=false` é o estado que bloqueia o usuário, já que não existe flag individual de ativação.
- **Regressão na troca administrativa já existente:** preservar `mustChangePassword`, versão de credencial e token limitado de password change; testar separadamente primeiro acesso e troca obrigatória.
- **Testes antigos de contrato:** ajustar a suíte de segurança/integracão para status e mensagens sem enfraquecer autorização do endpoint admin-only.

## Evidência de código

- `frontend/src/themes/auth/Login.jsx`: modos login/primeiro acesso/alteração obrigatória.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/in/rest/AccountAccessController.java`: endpoint atual de conclusão.
- `backend/src/main/java/com/previx/platform/extinguisher/application/auth/AccountAccessApplicationService.java`: valida senha e atualmente descarta retorno booleano de `completeFirstAccess`.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/out/persistence/AccountAccessJpaAdapter.java`: valida pending access e cliente ativo sob lookup com lock.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/out/security/ConfiguredAndPersistedUserAdapter.java` e `adapter/in/rest/AuthExceptionHandler.java`: inatividade hoje é filtrada antes da senha e erros são genéricos.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/config/AuthenticationRateLimitFilter.java`: limite atual de login e conclusão de primeiro acesso.
