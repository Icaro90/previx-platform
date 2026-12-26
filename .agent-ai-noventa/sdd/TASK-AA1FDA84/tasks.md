# Tarefas — Segurança da aplicação

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Confirmar findings e especificar P2 reduzido | — | completed |
| T2 | designer | Referenciar revisão global `TASK-F3AA7F14` | T1 | completed |
| T3 | designer | Gate estreito de H2, SBOM e logs/PII | T1 | completed |
| T4 | builder | Desabilitar H2 padrão e gerar SBOMs | T3 | completed |
| T5 | fixer | Revisar T4 independentemente e executar critérios | T4 | completed |
| T6 | builder | Restringir startup local a loopback e alinhar proxy | T3 | completed |
| T7 | fixer | Revisar T6 independentemente e executar critérios | T6 | completed |

## Critérios de aceite do Builder T4 (H2/SBOM)

- H2 Console desabilitado no padrão, sem profile que o ative automaticamente. Preservar o uso da base H2 e os comandos de boot.
- SBOM CycloneDX do Gradle via plugin 3.6.1/task `cyclonedxBom`; frontend via `npm sbom --sbom-format=cyclonedx --package-lock-only --sbom-type=application`. Saídas ficam em diretórios build ignorados e não entram em Git.
- Nenhuma mudança de login/JWT/reset, nenhuma chave/credencial real e nenhum logging de senha/token/PII sensível.
- Sem scanner/gate de CVE bloqueante, cloud, proxy, CORS/CSP ou TLS.

## Critérios de aceite do Builder T6 (startup local)

- Backend iniciado por `run.ps1` e `run.sh` usa somente `127.0.0.1`; Vite proxy aponta ao mesmo IPv4 literal e a UI continua chamando a API.
- `admin`/`123` permanece apenas como credencial de teste dos scripts locais, com aviso explícito no README de que não deve ser usada em implantação.
- Não alterar autenticação, produção/deploy, schema ou dados. Não ampliar exposição do frontend.

## Evidência e limitações

Cada comando deve ser identificado como executado/passed/blocked. O pipe de workers do Windows pode impedir relatório XML; nesse caso, não declarar teste de integração aprovado. Node v24.11.0/npm 11.6.1 foram lidos localmente. O acesso ao cache de wrapper sob `C:\Users\pilpa\.gradle` foi negado por ACL; Gradle Wrapper 9.9.4 foi confirmado pelo Designer em propriedades/docs, com execução SBOM a confirmar no Builder/Fixer.

## Veredito T5

T4 foi aprovado em escopo. H2 ficou disabled-by-default, Gradle e npm SBOMs foram validados, compilação e `RateLimitSettingsTest` passaram. `DemoTestApplicationTests.contextLoads` falhou com XML porque o arquivo de teste `backend/src/test/resources/application.properties` não tem `app.security.rate-limit.*`; não é alteração de T4 e ficou encaminhada à trilha API6 como T7/T8. Não houve aprovação da suíte completa.

## Designer

T2 referencia o parecer global aprovado em `TASK-F3AA7F14/designer-review.md`. T3 foi aprovado com ajustes mínimos registrados em `designer-review.md`: H2 disabled-by-default sem profile de ativação; backend local e proxy Vite em `127.0.0.1`; preservar credenciais de teste locais com aviso; usar CycloneDX Gradle 3.6.1 + `npm sbom --package-lock-only`; não adicionar logger customizado de credenciais/PII. T4 e T6 têm ownership separado e Fixers distintos.

## Estado da trilha T6

T6 foi aprovado pelo Fixer T7. O relatório confirma PowerShell parser e build Vite independentes. Bash syntax e chamada HTTP end-to-end não foram executados e permanecem explícitos como limitações; não há defeito de código identificado. Relatório: [t7-fixer-report.md](t7-fixer-report.md).
