# Tarefas — Threat model e hardening de segurança Previx

## Status da execução

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Inventário inicial de ameaças e backlog priorizado | — | completed |
| T2 | designer | Revisar arquitetura, evidências, prioridades e decomposição | T1 | completed |

Nenhum Builder foi liberado. Os itens abaixo são propostas de feature para confirmação pelo Designer e validação de evidência no código. Após T2, o Planner deve criar execuções pequenas e independentes apenas para findings confirmados. Cada Builder terá Fixer próprio.

## Backlog proposto, ordem inicial

| Ordem | Feature candidata | Ameaça e objetivo | Acceptance criteria para execução posterior | Ownership inicial, sem sobreposição |
|---|---|---|---|---|
| 1 (P0) | Previx: inventário e testes de autorização por objeto/propriedade | API1 BOLA/API3. O review notou ausência de matriz explícita por role em muitas rotas; isso não prova BOLA num sistema single-prestadora | Documentar endpoint × método × role × relação com cliente/equipamento/OS; testar usuário normal/Admin, IDs inválidos e campos privilegiados; toda rota tem decisão explícita e negativas não expõem dados indevidos | Backend security/application e testes; dividir controllers por tema sem disputar arquivos |
| 2 (P1) | Previx: ciclo de vida de JWT e credenciais | API2: token inválido/replay, configuração insegura, reset/primeiro acesso | Testar assinatura HS256, issuer `brasa`, validade, segredo mínimo, reset/primeiro acesso expirado e replay; preservar contrato atual de login; não introduzir refresh/cookie/rotação sem necessidade demonstrada | Backend auth; frontend somente se contrato exigir, em task coordenada |
| 3 (P1) | Previx: limites locais para login/reset e recursos sensíveis | API6: brute force, spam e consumo excessivo | Confirmar ausência de limites; definir configuração por instalação e resposta 429; testes determinísticos; sem dependência de rate-limit distribuído ou gateway | Backend filtro/config/testes, sem infra externa |
| 4 (P1) | Previx: validação, mass assignment e erros | Entrada excessiva/malformada, alteração de campos indevidos e exposição de detalhes | Inventariar DTOs; validar campos/bounds; provar campos protegidos indisponíveis; payloads abusivos são rejeitados e erros não expõem stack, SQL, segredo ou PII excessiva | DTO/validation/exception handler; separar por módulos se necessário |
| 5 (P2) | Previx: browser boundary e headers | CORS/CSRF/XSS/clickjacking/MIME | Confirmar se frontend/API são same-origin e origens implantadas antes de configurar CORS; bearer em header e token em memória tornam CSRF disable coerente no fluxo atual; revisar CSP contra assets reais e testar headers no servidor que os emite | SecurityConfig e frontend/serving com ownership acordado; mudanças condicionadas ao ambiente |
| 6 (P2) | Previx: segredos, PII, logs, dependências e SBOM | Defaults inseguros, vazamento de dados e supply-chain sem inventário | Confirmar defaults/logging; nenhum token/senha em logs; SBOM e política de dependências reproduzíveis; registrar backup/TLS/firewall como controles do operador quando aplicável | Separar build files, config/scripts e logging/docs em tasks sem overlap |

## Regras de divisão

- Designer deve aprovar ou corrigir prioridades e dependências antes de criar tarefas Builder.
- Confirmar cada achado no código; recomendações de deploy ficam explicitamente condicionais.
- Preservar login/JWT e dados existentes. Não adicionar refresh token, OAuth, captcha, multi-tenant, uploads, proxy/WAF ou SIEM sem necessidade demonstrada.
- Evitar Builders em arquivos compartilhados simultaneamente; cada feature exige Fixer independente e evidência de comandos executados.

## Resultado do Designer

T2 aprovado sem decisão de produto bloqueadora. O Designer confirmou que reset já responde genericamente e os tokens one-time são persistidos como hash; não observou rate limiting. O token frontend é mantido em memória e enviado como bearer header; `csrf.disable()` é coerente com o fluxo atual, sujeito a revisão se forem introduzidos cookies. CORS/TLS/backups dependem da topologia de deploy, ainda não informada. Parecer completo: [designer-review.md](designer-review.md). Nenhuma implementação foi iniciada nesta execução.

## Execuções filhas e status atual

O backlog foi dividido em execuções pequenas com Builder/Fixer independentes. Status consolidado, evidências e limites estão em [security-progress.md](security-progress.md). P0/API6/validação permanecem evidence-blocked nos testes HTTP/contexto Windows; P2 de H2, SBOM e startup local passou pelo Fixer. CORS/CSP/TLS e controles operacionais continuam condicionais a deployment.
