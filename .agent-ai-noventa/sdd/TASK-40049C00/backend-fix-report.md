# T24 — Revisão independente do backend

**Execução:** `TASK-40049C00`  
**Builder revisado:** T22  
**Resultado:** aprovado, sem correção de código solicitada.

## Verificações

- `SecurityConfiguration` libera publicamente apenas login, conclusão de primeiro acesso/reset e criação de pedido de reset. Leitura da fila de reset, emissão de token de reset, fila de primeiro acesso e reemissão de token exigem `ROLE_ADMIN`. `POST /api/customers` também exige `ROLE_ADMIN`; as demais rotas `/api/**` continuam autenticadas.
- O handler de criação exige `username` no DTO e cria Customer e UserAccount na mesma transação. O account adapter normaliza username com `trim().toLowerCase(Locale.ROOT)`, verifica username existente, username reservado do ADMIN configurado e associação prévia, e mantém constraint única no banco. A conta fica associada ao Customer; a atualização `PUT /api/customers/{id}` não aceita nem altera login.
- Contas legadas sem Customer associado continuam permitidas (`customer_id` nullable), e `firstAccessPending` usa default `false`, preservando o login legado. O adapter de autenticação continua aceitando o ADMIN configurado por ambiente.
- Tokens são gerados com `SecureRandom` (32 bytes), persistidos somente como SHA-256, expiram em 24 horas e têm consumo protegido por locks pessimistas de usuário/token. A finalidade do token é verificada e o token é marcado consumido na transação que atualiza a senha; emissão/reemissão invalida os tokens não consumidos anteriores. A conclusão só troca a senha e não emite JWT.
- O pedido de reset retorna mensagem fixa e só cria registro para conta existente que já concluiu primeiro acesso. A emissão fica atrás da rota ADMIN. As respostas de listagem contêm apenas metadados, sem hash/raw token; o token bruto só vem na resposta da emissão/reemissão autenticada como ADMIN.
- Não há controller/rota para convites. As rotas antigas de criação/aceite são cobertas por teste HTTP que espera 404; os artefatos de convite remanescentes não têm handler REST e não formam caminho para login.

## Testes executados

Comandos executados em `backend/`, usando `GRADLE_USER_HOME=backend/.gradle-review` e cache de projeto isolado (`--project-cache-dir .gradle-review/project-cache`):

```powershell
./gradlew.bat --no-daemon --project-cache-dir .gradle-review/project-cache test --tests com.example.icaro.demo.test.extinguisher.application.auth.AccountAccessApplicationServiceTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AccountAccessControllerTest
```

**Resultado:** `BUILD SUCCESSFUL` em 18s. Cobriu hash/expiração/uso único de tokens, troca de senha, request genérico e contratos de controller.

Também tentei executar `AuthHttpSecurityTests` isoladamente. O Gradle chegou a `:test`, emitiu `[attach] could not open (5) pipe ... javatool...` e não concluiu; interrompi somente esse processo de teste. Portanto, as verificações HTTP de autorização, rotas antigas 404 e fluxo integrado estão presentes no código de teste, mas não foram confirmadas nesta revisão por causa do bloqueio JDK attach/ByteBuddy. Não há resultado XML novo dessa execução e ela não é reportada como aprovada.

## Conclusão

Os guards por rota e os invariantes de persistência/token foram confirmados por inspeção independente; os testes direcionados de serviço/controller passaram. T24 aprova a entrega T22. A integração Spring/MockMvc permanece uma limitação de validação reproduzida e documentada, sem mascarar como sucesso.
