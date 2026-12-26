# Segurança da aplicação — ciclo JWT, reset e primeiro acesso (P1)

## Escopo
Verificar emissão/decodificação JWT e lifecycle de first-access/reset com testes focados; corrigir somente falha comprovada. Preservar contrato atual, `iss=brasa`, claims, role ADMIN/USER, expiração configurada e login bearer. Sem refresh token, cookie, MFA, OAuth ou alteração de experiência sem decisão e revisão separadas.

## Evidência inicial
- `AuthSettings` exige username/password não vazios, segredo JWT ≥32 bytes UTF-8 e expiração positiva.
- `JwtAccessTokenAdapter` emite HS256 via encoder configurado, `iss=brasa`, `sub=username`, `role`, `iat`, `exp`.
- `SecurityConfiguration` fixa decoder em HS256 e converte claim role em ROLE_*; não mudar esse arquivo sem coordenação com P0 `TASK-BA3427C3`, que referencia security config.
- `OneTimeTokenAdapter` gera 32 bytes CSPRNG e guarda SHA-256 do token opaco.
- `AccountAccessApplicationServiceTest` cobre hash/one-time/expiração e generic reset behavior em fake store; `AccountAccessControllerTest` e `AuthHttpSecurityTests` cobrem contratos HTTP, mas P0 é dono do último arquivo.
- Nenhum finding de forja, replay, expiração fraca ou enumeração foi confirmado até agora.

## Acceptance criteria
1. Testar emissão JWT: HS256, issuer emitido `brasa`, subject/role claims esperados, instante `iat/exp`; token malformado, assinatura divergente e expirado são rejeitados nos testes de decoder apropriados. A rejeição de `iss` diferente pelo decoder real da aplicação é uma questão separada em T5, não coberta pela atual entrega T3.
2. Validar limites de `AuthSettings` (secret bytes, lifetime) sem imprimir segredos em mensagens.
3. First-access/reset: hash persistido diferente do bearer bruto, one-time/replay e expiry, purpose separation, reissue invalida token anterior, password inválida não consome token; resposta pública continua não enumerável.
4. Preservar payload/status de login e first-access/reset; não adicionar claims ou estado de refresh/revogação.
5. Corrigir produção somente com finding reproduzido. Toda mudança de token/API exige revisão Designer adicional e migração/compatibilidade definida; caso contrário manter apenas testes.
6. Builder e Fixer usam arquivos de autenticação e testes disjuntos da P0 `TASK-BA3427C3`; não editar `SecurityConfiguration.java` nem `AuthHttpSecurityTests.java` enquanto P0 estiver aberto.

## Ownership inicial
- Builder: testes unitários novos em `adapter/out/security` para `JwtAccessTokenAdapter`/`OneTimeTokenAdapter`; testes existentes `AuthSettings`/`AccountAccessApplicationServiceTest`/`AccountAccessControllerTest` somente se precisar reforçar lifecycle. Produção de AuthSettings/JWT adapter só em finding confirmado e isolado.
- Fixer independente com validação em cima de artefatos/paths disjuntos.

## Incertezas
`aud` e revogação não estão emitidos. Não introduzir sem fronteira de serviços, logout/revocation requirement ou topologia que justifique. HMAC secret rotation não tem playbook de deploy confirmado; documentar, não trocar unilateralmente.
