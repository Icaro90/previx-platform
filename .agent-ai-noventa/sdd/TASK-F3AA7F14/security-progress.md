# Security backlog — status consolidado

Data: 2026-12-26  
Execução de planejamento: `TASK-F3AA7F14` — “Segurança da aplicação”

Este documento consolida entregas das execuções filhas. `completed` significa que o Builder recebeu Fixer aprovado dentro do escopo descrito; um teste de integração sem XML nunca é contado como aprovado.

| Prioridade | Execução | Resultado observado |
|---|---|---|
| P0 API1/API3 autorização | `TASK-BA3427C3` | Correção T5 em review; T6 Fixer ainda running/evidence-blocked. Testes de matriz e DTO compilaram, mas `:test` não gerou XML por attach-pipe. Nenhuma vulnerabilidade de produção confirmada neste ciclo; autorização permanece sem veredito integral. |
| P1 JWT/reset | `TASK-F0B39B26` | T3/T4 testes de contrato passaram 19/19; hardening issuer `brasa` aprovado 2/2 com compatibilidade. Sem mudança do formato de token. |
| P1 API6 limites login/reset | `TASK-1EEA81E9` | T3 Builder em review e T4 Fixer evidence-blocked: testes unitários isolados passaram 6/6, mas MockMvc não produziu XML por worker Windows. T7 corrige somente fixture de propriedades; `RateLimitSettingsTest` passou, mas `DemoTestApplicationTests.contextLoads` repetiu attach-pipe sem XML. T7 permanece review; T8 permanece running/evidence-blocked sem veredito. |
| P1 validação/erros | `TASK-CF2ABB17` | DTO tests 4/4; compilação e build Vite passaram. MockMvc compilou, mas não produziu XML por attach-pipe. `ApiExceptionHandler` não mudou, pois vazamento 500 não foi reproduzido. T3 review/T4 evidence-blocked. |
| P2 H2/SBOM/startup local | `TASK-AA1FDA84` | T4/T5 e T6/T7 completos/aprovados. H2 Console desabilitado por padrão; scripts locais backend e proxy Vite apontam para `127.0.0.1`; `admin/123` permanece apenas como credencial de teste local com aviso no README; SBOM Gradle CycloneDX 1.6 e npm CycloneDX 1.5 foram verificados. Bash syntax e E2E live não foram testados. |

## Evidência P2

- Builder T4: `t4-builder-report.md`; Fixer T5: `t5-fixer-report.md`.
- Builder T6: `t6-builder-report.md`; Fixer T7: `t7-fixer-report.md`.
- SBOM Gradle: `backend/build/reports/cyclonedx/application.cdx.json` (133 componentes; SHA-256 registrado nos relatórios). O plugin emitiu JSON e `xmlOutput: null`.
- SBOM npm: `frontend/build/reports/sbom.cdx.json` (116 componentes na execução independente). O grafo vem do `package-lock.json`; timestamp/UUID do npm fazem os bytes variar entre execuções.

## Limites restantes

- O worker Java/Gradle no Windows produz erro de attach-pipe e em algumas execuções não fecha nem escreve XML. Tarefas que dependem de HTTP/contexto permanecem evidence-blocked, sem veredito pass/fail. Não há evidência para declarar a suíte completa aprovada.
- CORS, CSP, TLS, headers de borda, backups, firewall e gestão externa de secrets dependem da origem/topologia de implantação que ainda não foi definida; não foram configurados nem declarados satisfeitos.
- `backend/src/test/resources/application.properties` foi atualizado em T7 e os testes focados passaram, mas o teste de contexto não gerou XML pós-correção. O Fixer T8 ficou sem veredito; a alteração permanece em review.

## Planner follow-up — 2026-12-26

O Designer aprovou retomada estreita, sem finding de produção confirmado que autorize mudança de código. As três validações reabertas permanecem sem veredito atual: F1 API1/API3 bloqueada por execução sem resultado/XML; F2 API6 bloqueada porque a tentativa não teve retorno do Fixer e não há processo nem XML atuais; F3 API4: a tentativa inicial parou antes de `:test` porque Vite estava ausente. `npm ci --ignore-scripts` encerrou com `npm error Exit handler never called!`; para destravar a dependência, foram copiados localmente os módulos de `demo-test/frontend/node_modules` após confirmar hashes idênticos de `package-lock.json` e Vite 7.3.8 nos dois projetos. O retry construiu frontend e compilou os testes, mas falhou no attach-pipe do worker Gradle e não produziu XML. Portanto, nenhuma dessas trilhas é declarada aprovada ou reprovada por teste.

JWT/reset e P2 H2/SBOM/startup local mantêm os resultados históricos já registrados acima; não foram reabertos. CORS/CSP/TLS, backups, firewall e gestão externa de secrets continuam condicionados a uma topologia de deploy não fornecida. Não houve mudança de produção nem houve escopo seguro de Builder liberado sem finding e critério objetivo. O backlog de segurança não está completo.

## Revalidação final de código — 2026-12-26

Execução CI `Security validation` [51998300527](https://github.com/Icaro90/previx-platform/actions/runs/51998300527), head `3623f947302ed583d4905661659750846f35fdbe`: **verde**. O job registrou 9 suítes, 28 testes, 0 falhas, 0 erros e 0 ignorados; `:test` concluiu com `BUILD SUCCESSFUL` e os XML foram anexados no artifact `security-validation-reports`.

| Escopo | Status atual | Evidência e entrega |
|---|---|---|
| P0 API1/API3 autorização | completed no escopo focado | `ApiAuthorizationMatrixTests` e `AuthHttpSecurityTests` passaram. Corrigido fixture que acumulava cabeçalhos Authorization; não houve relaxamento de política. |
| P1 JWT/reset | completed (evidência histórica) | T3/T4 e issuer `brasa` permanecem aprovados conforme histórico; não reabertos. |
| P1 API6 login/reset | completed no escopo focado | Configuração, limiter local, integração HTTP e contexto passaram. Seleção de path trata servletPath vazio; forwarded headers continuam ignorados. |
| P1 validação/erros API4 | completed no escopo focado | `ApiDtosValidationTest` e `ApiInputValidationSecurityTests` passaram. |
| Migrações/schema encontrados pelas rotas | completed | `EquipmentSchemaMigrationTest` passou. Migrações preservam IDs existentes; V6 renomeia as colunas sales legadas e adiciona `notes` nullable. |
| P2 H2/SBOM/startup local | completed (evidência histórica) | Conforme relatórios T4–T7. |
| CORS/CSP/TLS/edge/backup/firewall/secrets externos | pending, deployment-dependent | Topologia de deployment ainda não fornecida. |

O workflow rodou Gradle serialmente em Ubuntu 24.04, Java 21 e Node 20. Isso encerra os bloqueios anteriores do worker Windows para os testes selecionados; não atesta os controles de deployment ainda sem contexto.

