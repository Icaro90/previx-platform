# T5 Designer review — issuer validator para JWT `brasa`

Data: 2026-12-26
Execução: `TASK-F0B39B26`

## Parecer

**Approved: adicionar validação explícita do issuer `brasa` é hardening apropriado, em tarefa separada e com teste HTTP/decoder.** O adapter emite HS256 com claim `iss=brasa`; o decoder configura HS256, mas não configura validação explícita de issuer. A ausência não demonstra uma exploração no ambiente single-prestadora: um token com outro issuer ainda precisaria de uma assinatura válida com o mesmo segredo HMAC, e não há serviço emissor com segredo compartilhado comprovado.

O controle é barato e estreito, segue defesa em profundidade e preserva tokens válidos já emitidos com `iss=brasa`. Em Spring Security `JwtIssuerValidator` compara o claim `iss` como valor textual, então a string histórica `brasa` pode ser validada sem exigir URL ou alterar o token. A API `JwtValidators.createDefaultWithIssuer("brasa")` também inclui os validadores padrão; adicionar no builder do `NimbusJwtDecoder` deve ser acompanhado por teste de compatibilidade.

## Acceptance criteria para Builder futuro

- Decoder da aplicação aceita token HS256 expirando/assinando corretamente com `iss=brasa` e rejeita, por validação de issuer, token corretamente assinado com issuer diferente.
- Teste de recurso protegido comprova que issuer diferente resulta em 401; teste com issuer atual comprova que token legado `brasa` continua aceito.
- Preservar HS256, `iss=brasa`, subject, role, `iat`, expiração, payload e resposta de login; nenhuma rotação de chave/token.
- Não tocar reset/first-access; Fixer independente valida os dois cenários HTTP/decoder.
- O finding deve ser descrito como controle defensivo condicional, não como BOLA/forja já explorada.

## Recomendação de escopo

Criar Builder e Fixer próprios, ownership em `SecurityConfiguration.java` e teste dedicado de decoder/filter chain. Esta trilha pode avançar após T3/T4 JWT concluídos e sem tocar P0 tests, exceto coordenação com quaisquer mudanças posteriores a `SecurityConfiguration.java`.

## Fontes

- Spring Security [OAuth 2.0 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html): configuração mínima baseada em issuer valida `iss`, `exp` e `nbf`; validators customizados podem compor validators padrão.
- Spring Security [JwtValidators API](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/oauth2/jwt/JwtValidators.html): `createDefaultWithIssuer(String)` inclui validators padrão quando um issuer é conhecido.
- Cache local do projeto: Spring Security 7.2.1 `JwtIssuerValidator` compara o claim `iss` com o expected issuer como texto; fonte inspecionada em `spring-security-oauth2-jose-7.2.1.jar` (acesso 2026-12-26). A validação precisa ser confirmada pelo Builder com o teste real da aplicação.
