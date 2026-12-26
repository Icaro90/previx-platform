# Plano — Threat model e backlog de hardening

## Método e gate
1. Inventariar controllers, security config, JWT adapters/claims, password/reset token, frontend token storage, CORS/CSRF/headers, DTOs/persistence, Gradle/npm deps, logs/errors/scripts/migrations.
2. Mapear superfícies reais para OWASP API Top 10 (priorizar API1 BOLA, API2 auth, API3 property-level auth, API6 sensitive-flow/resource consumption) e controles ASVS pertinentes.
3. Designer revisa ameaça/arquitetura e recomendações; sem Builders até T2 completo.
4. Criar uma execução/task pequena por finding aprovado; cada Builder recebe paths exclusivos e acceptance criteria testável, seguido de Fixer independente. Regressões de login/reset/JWT e builds devem passar.
5. Contramedidas por ordem: P0 exposições críticas comprovadas; P1 autorização/autenticação/abuso; P2 headers/config/SBOM/logging/deploy conforme validação.

## Backlog inicial (hipóteses para confirmar no código, ainda não task Builder)
| Ordem | Trilha candidata | Ameaça | Acceptance criteria mínimo | Ownership candidato |
|---|---|---|---|---|
| P0/P1 | Autorização por objeto/atributo (BOLA/API3) | usuário acessa/atualiza recurso por ID ou campos não autorizados | matriz endpoint × role; testes 401/403/404 sem vazamento em customers/equipment/OS/users; DTOs aceitam apenas campos permitidos | backend security + controllers/tests |
| P1 | JWT, reset e primeiro acesso | token forgery/replay, segredo ruim, enumeração, brute force | algoritmos/issuer/expiração testados; claims mínimos; reset tokens single-use/expiry; respostas de lookup genéricas; rate limits testados | auth backend + front auth, separados se sem overlap |
| P1 | Rate limiting / resource controls | tentativas login/reset e floods de API | limites definidos para auth/reset e endpoints sensíveis, respostas 429, configuráveis por instalação, tests sem infra externa | filtro/ports/config + auth tests |
| P1 | Validação, mass assignment e erros | payload altera papel/cliente, abuso de tamanho/estrutura ou detalhes internos | constraints e allowlists DTO; body size/collection bounds; sem stack/SQL/secrets em respostas; negative tests | API DTO/controller + exception handler |
| P1/P2 | Browser security config: CORS/CSRF/headers | cross-origin leakage, XSS/clickjacking | CORS allowlist por profile; documentar por que CSRF disabled/enabled para bearer; headers testados; CSP compatível com frontend real; sem unsafe-inline injustificado | SecurityConfig + index/meta/proxy docs |
| P2 | Secrets/config/logging/backups | credenciais ou PII em logs/config/artefatos, backup exposto | startup fail sem prod-secret padrão; nenhum token/password/PII sensível em logs; backups com permissão e caminho configurável, restore guide | config/scripts/log filters/docs |
| P2 | Dependency inventory/SBOM | CVE/supply-chain sem visibility | Gradle/npm audit com policy; CycloneDX SBOM reprodutível no build CI/local; documentar suppressions com prazo | build.gradle/package scripts |
| P2 | H2/deployment hardening | console/DB aberto em prod; deployment sem TLS | profile prod desabilita H2 console/dev credentials; deployment checklist registra TLS, headers, backup, least privilege | application profiles/run scripts/docs |

## Regras para decomposição final
Não criar um mega-PR de segurança. Confirmar no código se finding é real; mover mitigação inexistente para backlog e não apresentar hipótese como bug. Separar backend/frontend por paths, evitar editar JWT auth e shared App em paralelo. Bump de security-sensitive dependency só após compatibilidade Java21/Spring Boot4.2.1 e Fixer. Não adicionar OAuth, refresh token, captcha, external proxy, tenant, uploads ou SIEM sem necessidade demonstrada.

## Limitações
Assessment nesta execução é code-level. Sem configuração de produção, domínio/DNS, TLS termination, firewall, secrets manager, deployment manifests ou logs de tráfego, não certificar segurança de ambiente nem medir exploração real. OWASP material é referência, não legislação/garantia de conformidade.
