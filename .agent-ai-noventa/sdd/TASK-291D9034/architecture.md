# Designer checkpoint — TASK-291D9034

## Veredito

Checkpoint concluído. A implementação pode seguir sem nova decisão de produto: o usuário já aceitou login como única prova no primeiro acesso e pediu estados explícitos para login inexistente e cliente desabilitado. Essa decisão implica enumerabilidade do login; o preflight precisa aplicar o rate limit existente e não retornar dados de cliente/prestadora.

## Fronteiras e recomendações

### Primeiro acesso

- O estado inicial do frontend deve mostrar apenas o campo de login. Usar um `POST` de preflight para evitar colocar o login em URL, histórico do navegador, access logs de query strings ou referers.
- O preflight responde somente com um enum de elegibilidade: elegível, não encontrado, cliente desabilitado ou primeiro acesso já concluído. Não retornar username canônico, IDs, nomes, provider, tokens, senha/hash ou detalhes de persistência.
- É uma exceção deliberada à prevenção de enumeração: o usuário solicitou uma mensagem distinta quando o login não existe e outra quando o cliente está desabilitado, além da decisão anterior de prova somente por login. Aplicar o rate limiter antes do lookup e `Cache-Control: no-store` tanto no resultado quanto em erros; não incluir o login em logs de aplicação.
- O estado visual de “senha e confirmação” é apenas UX. `completeFirstAccess` precisa verificar novamente `firstAccessPending`, cliente associado e `customer.active` no servidor imediatamente antes de persistir a senha.
- O `AccountAccessJpaAdapter` já usa transação e `findByUsernameNormalizedForUpdate`, mas isso bloqueia a conta; não há evidência de lock do registro Customer que contém `active`. Para impedir que desabilitação concorrente seja ignorada, considere lock do Customer dentro da mesma transação e ordem consistente de locks com a operação de desabilitar. Retorne o resultado real da conclusão ao caso de uso: hoje o `boolean` de `completeFirstAccess` é descartado e o controller sempre responde 204.

### Login normal e estado desabilitado

- A conta cliente não tem flag individual `active`; o impedimento vem de `customer.active=false`.
- `ConfiguredAndPersistedUserAdapter.authenticate` atualmente filtra cliente inativo antes de verificar a senha, e `LoginApplicationService` mapeia ausência a `InvalidCredentialsException`, resultando em “Usuário ou senha inválidos.”
- Para dar motivo claro sem permitir que qualquer pessoa descubra se um login existe ou está desabilitado, valide a senha primeiro. Só depois de `passwordEncoder.matches` retornar true diferencie cliente inativo e responda com o erro de autenticação específico. Nome desconhecido, senha incorreta, conta provisionada sem senha e combinação inválida continuam usando resposta genérica.
- Evite lançar exceção de domínio a partir do adaptador de saída. Modele um resultado de autenticação que consiga representar inválido, usuário autenticado e cliente desabilitado, ou crie um fluxo equivalente na aplicação; o adaptador REST/Security traduz o estado para resposta segura e clara.
- Mensagem sugerida: `O acesso desta empresa está desabilitado. Peça à prestadora responsável para reativá-lo.` Não expor ID ou nome do cliente. A interface deve orientar o usuário para o responsável pelo acesso.

### Segurança e compatibilidade

- `AuthenticationRateLimitFilter` limita hoje somente `/api/auth/login` e `/api/auth/first-access/complete`. Incluir o novo preflight no mesmo limite por IP antes de qualquer consulta. A limitação existente é local e best-effort, não proteção distribuída.
- Definir a nova rota explicitamente como pública em `SecurityConfiguration` e limitar exatamente o método/caminho, sem alargar outros endpoints `permitAll`.
- Preservar o isolamento por `providerId` em todas as ações administrativas. A checagem pública usa o login global normalizado já utilizado pelo login e não aceita `providerId` enviado pelo navegador.
- Não alterar o endpoint administrativo `/api/customers/{id}/access/require-password-change`: sua semântica segue sendo autenticar com senha atual no próximo login e trocar a senha sob token restrito `PASSWORD_CHANGE`.
- O fluxo de recuperação para senha esquecida continua fora deste escopo; a checagem de primeiro acesso não pode ser reaproveitada como reset de credenciais já ativas.

## Pontos de implementação revisados

- `frontend/src/themes/auth/Login.jsx`: hoje renderiza usuário e os dois campos de senha simultaneamente em `FIRST_ACCESS`.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/in/rest/AccountAccessController.java`: só expõe conclusão 204; falta preflight e resultado de conclusão.
- `backend/src/main/java/com/previx/platform/extinguisher/application/auth/AccountAccessApplicationService.java`: normaliza login, mas descarta o booleano de conclusão.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/out/persistence/AccountAccessJpaAdapter.java`: conclusão sob lock do usuário; checa cliente ativo.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/config/AuthenticationRateLimitFilter.java`: incluir preflight na lista de caminhos limitados.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/out/security/ConfiguredAndPersistedUserAdapter.java` e `backend/src/main/java/com/previx/platform/extinguisher/application/auth/LoginApplicationService.java`: manter inválidos genéricos e distinguir inativo somente depois de comprovar a senha.
- `backend/src/main/java/com/previx/platform/extinguisher/adapter/in/rest/AuthExceptionHandler.java` / tratamento de falha do endpoint login: adicionar resposta estável para cliente inativo sem quebrar a resposta genérica.

## Validações independentes requeridas

- Elegível, inexistente, disabled, já ativado, inativado entre preflight e conclusão, login inativo com senha correta, senha incorreta para login inativo.
- Rate limit no preflight e conclusão; nenhuma PII/token/IDs na resposta; `no-store`; endpoint de preflight público e apenas no método previsto.
- Regressão do login normal, do primeiro acesso e da exigência administrativa de troca de senha; manter proteção tenant/admin.
- A cobertura do Fixer deve incluir concorrência de status ou evidência de que o lock impede conclusão após o cliente ser desabilitado.

## Decisão humana

Nenhuma pendente. A exposição de “login não encontrado”/“conta desabilitada” no preflight foi solicitada e o risco de login-only foi aceito pelo usuário. Não foi aprovada uma alteração visual para expor a ação administrativa de troca obrigatória diretamente na tabela de Clientes; ela permanece fora do escopo.
