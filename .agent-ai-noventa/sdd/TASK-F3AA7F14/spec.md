# Threat model e backlog de segurança Previx

## Objetivo
Fazer revisão de segurança baseada no código atual, identificar ameaças reais no backend Spring Boot/Java 21 e frontend React e criar backlog incremental. Esta execução é discovery e priorização: **nenhum Builder está autorizado antes do checkpoint Designer e do backlog final**. Não declarar conformidade ASVS sem avaliação completa.

## Contexto e limites confirmados
- Backend Spring Boot 4.2.1 com Spring Security, autenticação JWT stateless; users persistidos, BCrypt, reset/primeiro acesso por token de uso único entregue manualmente; frontend React/Vite.
- Aplicação single-prestadora; não assumir multi-tenant, gateway/WAF, cloud, TLS terminador, e-mail/SMTP, storage de anexos ou SIEM.
- H2 local por padrão, migrations Flyway V1–V4 em andamento, run.sh/run.ps1 de desenvolvimento.
- Preservar login/JWT e compatibilidade de API; decisões que mudem token/experiência precisam de desenho e testes de regressão.

## Inventário de ameaças para verificação
1. **Auth/session:** roubo/replay de JWT, expiração/logout, assinatura/issuer/audience/algoritmo, armazenamento token no browser, reset/primeiro acesso enumerável ou replay, segredos fracos.
2. **Autorização de objetos/fluxos:** acesso a IDs de clientes/equipamentos/OS de outro cliente (BOLA), role gates, ADMIN-only, operações de alto impacto e inativação.
3. **Abuso de API:** brute force, reset spam, criação massiva, ausência de limites/tamanho/paginação; requests lentos ou payloads exagerados.
4. **Cross-origin/browser:** CORS allowlist, CSRF coerente com bearer versus cookies, XSS e CSP, framing/MIME/referrer/permissions headers.
5. **Entrada/persistência:** validação de DTO/Bean Validation, mass assignment, SQL injection (JPA/queries), path/serialization/deserialization, erros que revelem stack/secrets.
6. **Secrets/config:** defaults/credenciais/test passwords, JWT secret no ambiente, debug flags e H2 console, profiles e scripts com exposição de variables.
7. **Supply chain:** Gradle/npm lockfiles, CVEs diretas/transitivas, dependabot/equivalente local, SBOM, reprodutibilidade e assinatura/verificação.
8. **Dados/logs:** tokens/passwords/PII em logs, exceções, reports e audit trails; retenção/backup de banco e sensibilidade do backup.
9. **Deploy/hardening:** HTTPS é requisito do ambiente de produção, não comprovado localmente; headers/timeouts/secure cookie se aplicável. H2 não deve virar banco de produção sem decisão.

## Fontes oficiais consultadas — 2026-12-26
- OWASP [ASVS 5.0.0](https://asvs.owasp.org/): catálogo verificável de requisitos técnicos; usar como checklist/referência e mapear controles pertinentes, sem afirmar certificação.
- OWASP [API Security Top 10 2023](https://api-security.owasp.org/editions/2023/en/0x11-t10/): prioriza BOLA, broken authentication, unrestricted resource/business-flow consumption, SSRF e inventory management; traduzir para testes na superfície real deste app.
- OWASP [REST Security Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html) e [Session Management Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html): guidance para TLS, JWT lifecycle e revogação, sem assumir que todas as opções de sessão são usadas.
- Spring [Boot Security](https://docs.spring.io/spring-boot/reference/web/spring-security.html) e [Spring Security servlet CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html): base oficial para defaults/config. Verificar versão compatível com Boot 4.2.1 antes de recomendar APIs.
- [OWASP Dependency-Check](https://owasp.org/www-project-dependency-check/) e CycloneDX [Gradle plugin](https://github.com/CycloneDX/cyclonedx-gradle-plugin): possíveis controles de análise/SBOM; custo/integração deve ser revisto pelo Designer.

## Critérios de resultado
- Threat model lista ativo, fronteira de confiança, atacante/capacidade, ameaça, evidência no código, impacto/risco e controle/teste.
- Cada finding classificado como **fato observado**, **hipótese a verificar** ou **recomendação**.
- Prioridade P0/P1/P2 com ameaça mitigada, critério de aceite mensurável, ownership de arquivos e dependência.
- Recomendações distinguem controles implementáveis no app de controles de deploy que dependem do operador.
- Login/JWT, reset e dados existentes cobertos por regressões; sem segredos em logs; testes negativos para objetos não autorizados.

## Decisões não presumidas
- Onde guardar access token no navegador e se introduzir refresh token/cookie HttpOnly; não mudar até desenho de UX/CSRF e compatibilidade.
- Rate limits podem ser locais por instalação sem infraestrutura externa; se precisar de distributed rate-limit, isso depende de deploy multi-instance e não se assume.
- Evidência upload não existe; validar apenas que inputs não prometem upload enquanto storage não está pronto.
- CSP deve ser compatível com Google Fonts e os assets reais; evitar `unsafe-inline` sem justificativa.
- Security headers/HTTPS produção exigem confirmação do ambiente, mas o app pode emitir headers compatíveis onde servir frontend/API.
