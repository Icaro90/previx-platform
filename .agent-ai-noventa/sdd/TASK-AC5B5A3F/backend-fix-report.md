# Revisão Fixer — T12 (backend de convites)

## Escopo e resultado

Revisão exclusiva de T12. T12 aprovada após revisão de contrato, autorização, persistência e testes de integração.

## Evidências

- Security stateless permite login e aceite públicos; `POST /api/auth/invitations/**` exige `ROLE_ADMIN`, e demais `/api/**` exigem autenticação. O JWT converte claim `role` para authorities `ROLE_*`.
- Bootstrap ADMIN compara credenciais via BCrypt. Usuários convidados persistem com role `USER`; autenticação de usuários persistidos compara o hash BCrypt.
- Convites usam código aleatório de 32 bytes, retornado na criação e armazenado somente como SHA-256 Base64 URL hash. Expiração é de 24 horas; aceite rejeita convite expirado/consumido e valida senha de 12–72 caracteres.
- Aceite persiste usuário e marca convite consumido dentro de método `@Transactional`; consulta usa lock pessimista. `InvitationJpaAdapter` não é `final`, permitindo proxy CGLIB transacional.
- `AuthHttpSecurityTests` cobre admin cria convite, aceite válido e segunda tentativa rejeitada, login posterior como `USER`, acesso a API de negócio, e proibição de USER criar convite. Também cobre login admin, APIs sem/invalid bearer e login inválido.
- Coordenador reportou execução de `gradlew test --no-daemon --max-workers=1`: `BUILD SUCCESSFUL`, incluindo build Vite e teste de integração após a correção CGLIB. Minha inspeção de fonte confirmou o teste e a correção; não fiz novo Gradle run nesta rodada.

## Resultado

Não encontrei findings pendentes no escopo T12. A implementação atende ao contrato revisado e T12 está aprovada pelo Fixer.
