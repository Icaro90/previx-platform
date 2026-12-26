# Designer review — threat model Previx

Data: 2026-12-26  
Execução: `TASK-F3AA7F14`, checkpoint `T2`

## Resultado do checkpoint

**Ajustes necessários no backlog; sem decisão humana indispensável nesta etapa de discovery.** O plano está proporcional e o gate antes de Builders está correto. As categorias OWASP citadas fazem sentido, mas precisam ser descritas como hipóteses até que uma inspeção endpoint a endpoint e testes provem uma falha. Não liberar implementação antes de converter achados confirmados em tarefas pequenas e ordenadas.

## Evidência observável no repositório

- `SecurityConfiguration` está em modo stateless, autentica `/api/**` com Resource Server JWT e libera explicitamente login, conclusão de primeiro acesso/reset e pedido de reset. CORS não está configurado nesta classe; isso não prova que exista exploração cross-origin, pois depende de origem/servidor/deploy.
- A mesma configuração declara ADMIN em operações de fila de reset/primeiro acesso e `POST /api/customers`; a maioria das rotas autenticadas não tem regra explícita por role nela. Isso é **evidência de uma matriz de autorização incompleta no código de configuração**, não prova de BOLA: a instalação é single-prestadora e o impacto de acesso entre clientes exige definir o limite real de autorização e inspecionar cada controller/use case.
- JWT usa HS256, `iss=brasa`, `sub=username`, claim `role`, `iat`, `exp`; duração padrão vem de configuração. Não observar `aud`, revogação ou rotação nesta emissão. HMAC implica que todos os verificadores que possuem o segredo também podem emitir tokens; aceitabilidade e deployment topology precisam ser verificadas antes de propor mudança.
- O frontend mantém o access token numa variável de módulo em memória e envia `Authorization: Bearer`. Não há cookie de sessão nesta camada. Isso reduz persistência após recarregar/fechar a página, mas não elimina leitura por script XSS enquanto a página está aberta. `csrf.disable()` é coerente com autenticação exclusivamente por bearer header no fluxo atual; reconsiderar se a arquitetura introduzir cookie automático.
- Reset retorna mensagem genérica; tokens de uso único são persistidos como hash, por finalidade, com validade conforme serviço. A emissão por ADMIN devolve o token para entrega manual. Não foi demonstrado rate limit. Priorizar teste de token vencido/replay e abuso antes de mudar experiência de login.
- REST usa records de request e `@Valid` em vários endpoints, mas o plano deve conferir todos os DTOs, bounds, campos mutáveis e queries antes de afirmar mass assignment ou SQL injection. JPA não elimina riscos de queries customizadas ou autorização.
- Não encontrei funcionalidade de upload. O plano corretamente não inclui segurança de upload como feature atual.
- O contexto confirma H2 local e scripts de desenvolvimento; nenhum perfil/deployment de produção, TLS, proxy, firewall, backup ou secrets manager foi fornecido. Esses controles devem permanecer recomendações condicionais ao ambiente.

## Ajustes recomendados à decomposição e prioridade

1. **P0 — Inventário de autorização e teste de acesso por objeto/atributo (API1/API3).** Antes de corrigir, gerar matriz endpoint × método × role × relação com cliente/equipamento/OS; testar leitura e mutação com usuário normal e ADMIN, IDs inválidos e campos privilegiados (`role`, `customerId`, status, ownership). Acceptance: toda rota tem decisão documentada; chamadas não autorizadas recebem 403/404 sem dados; testes negativos cobrem recursos principais. Este inventário deve vir primeiro porque o app não é multi-tenant declarado e não se deve inventar isolamento entre prestadoras.
2. **P1 — JWT e ciclo de credenciais (API2).** Cobrir assinatura/algoritmo/issuer/expiração, segredo mínimo e ausência de defaults de produção, token inválido/expirado, reset/primeiro acesso expirado e replay. Acceptance: testes rejeitam tokens inválidos/vencidos e tokens one-time reusados; não há token/senha em logs; contrato de login continua aceitando a mesma forma de resposta. Não incluir refresh token/cookie/rotação até demonstrar necessidade e desenhar UX/CSRF.
3. **P1 — Controles de abuso para login e reset (API6).** Confirmar ausência e determinar proteção compatível com uma instalação local sem serviço externo; limites configuráveis para tentativas sensíveis, resposta e testes 429 sem revelar existência de conta. Não presumir distributed rate-limit.
4. **P1 — Validação, limites de request e respostas de erro.** Inventariar DTOs e handlers; impor limites coerentes para strings/coleções/payloads e validar enumeração/mass assignment. Acceptance: payloads malformados/excessivos são rejeitados; respostas não incluem stack, SQL, secret ou dados pessoais além do necessário.
5. **P2 — Browser boundary (CORS, CSRF e security headers/CSP).** Confirmar origens de produção e se API/frontend são same-origin antes de alterar CORS. Bearer em header não dispara automaticamente como cookie, então manter CSRF disabled pode ser correto; mudança para cookies exige novo desenho. Fazer CSP com inventário real de fontes/Google Fonts; não aprovar `unsafe-inline` por conveniência. Testar headers HTTP no servidor que efetivamente os emite.
6. **P2 — Configuração, logs/PII, backup e dependências/SBOM.** Separar controles de app (segredos sem default de produção, redaction, análise de dependências) dos que dependem do operador (TLS, backup criptografado/acesso, firewall, retenção, atualização). CycloneDX/Dependency-Check devem ter custo de build e política de falsos positivos definidos.

Não combinar trilhas 1–4 em mega tarefa: auth, autorização, rate limiting e validação têm ownership e testes diferentes. CORS/CSP/infra ficam após inventário das origens e do serviço que entrega os headers. Cada Builder deve ter paths exclusivos e Fixer independente.

## Compatibilidade e decisões

- Preservar o `issuer=brasa` existente durante hardening do branding Previx, salvo plano explícito de migração de tokens; tokens emitidos anteriormente deixam de validar se issuer/keys mudarem.
- Não exigir MFA, refresh token, revogação central, captcha, e-mail, multi-tenant, WAF, SIEM ou serviço distribuído nesta etapa. Se o threat model de deployment revelar requisito, abrir decisão separada.
- Nenhuma decisão de produto bloqueia o inventário e o backlog. CSP/allowlist de CORS final e controles de TLS/backup dependem do ambiente de deploy, que ainda não está especificado; tratar como decisão operacional futura, não bloquear tarefas de código independentes.

## Fontes

As fontes do SDD são adequadas como orientação, não como evidência de vulnerabilidade. A priorização API1/API2/API3/API6 é consistente com o [OWASP API Security Top 10 2023](https://api-security.owasp.org/editions/2023/en/0x11-t10/). Referências de autenticação, autorização, storage de senha e sessão: [OWASP Authentication](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html), [Password Storage](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html), [Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html), [Session Management](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html). Usar [OWASP ASVS 5.0](https://asvs.owasp.org/) como checklist de verificação sem afirmar certificação. O parecer sobre stateless bearer e CSRF deriva da configuração local revisada e deve ser conferido contra a versão compatível de [Spring Security CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) se cookies forem introduzidos.

## Liberação

**T2 aprovado com os ajustes acima.** A próxima etapa permitida é Planner atualizar `tasks.md` com o recorte priorizado e evidência a verificar. Builders só podem ser criados/liberados quando findings forem confirmados e as tasks tiverem acceptance criteria e ownership por arquivo; cada uma recebe Fixer independente. Nenhum código foi alterado neste checkpoint.
