# T3 — Relatório de implementação

## Entrega

- Persisti `must_change_password` e `credential_version` em `auth_users` via `V10__account_password_change_state.sql`.
- Adicionei resumo de acesso por empresa para ADMIN, ação ADMIN idempotente para exigir troca na próxima autenticação e reemissão de token de primeiro acesso somente para conta pendente. Leituras de clientes não contêm token, hash ou segredo.
- Login agora declara `mustChangePassword` e emite JWT com tipo de acesso, id da conta e versão da credencial. A autorização consulta estado e versão da conta em cada requisição; a marcação invalida sessões normais anteriores, credenciais limitadas não acessam APIs de negócio e ficam restritas ao endpoint explícito de troca.
- A conclusão persiste a nova senha, limpa a exigência, incrementa a versão e retorna uma sessão normal. O frontend exibe as ações na edição do cliente e conduz o usuário pela troca obrigatória antes de montar o workspace.
- Mantive a separação hexagonal: caso de uso e portas em `application`, rotas e DTOs em `adapter.in.rest`, entidade/repositório/migração em persistência, e JWT/autorizações em adaptadores de segurança.

## Validação observada

| Comando | Resultado |
|---|---|
| `backend/.\gradlew.bat compileTestJava -x buildFrontend` | passou |
| `backend/.\gradlew.bat test --tests '*AuthHttpSecurityTests' --tests '*ApiAuthorizationMatrixTests' --tests '*AccountAccessApplicationServiceTest' --tests '*LoginApplicationServiceTest' --tests '*JwtIssuerValidationTest' -x buildFrontend` | passou |
| `backend/.\gradlew.bat test -x buildFrontend` | passou |
| `frontend/npm test` | passou: 34 testes |
| `frontend/npm run build` | não passou: `vite` não está instalado na worktree |
| `frontend/npm ci --offline` | bloqueado: cache local sem `yallist-3.1.1.tgz` |

O teste backend precisou de `APP_AUTH_USERNAME=test-operator` e `APP_AUTH_PASSWORD=test-only-password` para sobrepor valores do ambiente local às credenciais de `test/resources`. O parâmetro `-x buildFrontend` pula apenas o build Vite ausente; os testes Java executaram completos.

## Revisão

T3 fica em `review` para validação independente do Fixer T4. A interface React ainda precisa de build em ambiente com dependências instaladas. Não fiz commit nem push.
