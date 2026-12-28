# Tasks

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Categorizar falhas da PR #46 e definir correções de testes | — | completed |
| T2 | designer | Revisar contratos atuais, cascatas de helpers e plano de regressão | T1 | completed (sem mudança de arquitetura) |
| T3 | builder | Atualizar testes e helpers backend para os contratos vigentes | T2 | review |
| T4 | fixer | Reexecutar casos categorizados e revisar cobertura independentemente | T3 | completed (pass) |

## Evidência do Builder

- Atualizados os helpers de `ApiAuthorizationMatrixTests` e `ServiceOrderWorkflowApiTest` para concluir primeiro acesso com `{username,password}` e usar `accessToken` do login JWT.
- Atualizados os testes HTTP e unitários para primeiro acesso sem token e reset administrativo por `mustChangePassword`.
- Atualizados os filtros e cenários de rate limit para login e `POST /api/auth/first-access/complete`; endpoints legados de reset deixaram de ser tratados como operações anônimas limitadas.
- Nenhum arquivo de produção foi alterado.
- Validação direcionada: `gradlew.bat test --tests ...` para os seis grupos alterados — `BUILD SUCCESSFUL` (26 testes).
- Validação backend completa: `gradlew.bat test` — `BUILD SUCCESSFUL`.
- Ambas as execuções usaram variáveis de ambiente isoladas no processo: `APP_AUTH_USERNAME=test-operator`, `APP_AUTH_PASSWORD=test-only-password`, `APP_JWT_SECRET=local-test-jwt-secret-32-bytes-for-suite`.
- Resultado: os 9 testes que falhavam por contrato antigo passaram; Fixer ainda precisa revisar os diffs e reproduzir/verificar a suíte de forma independente.

## Revisão independente do Fixer

- Diff revisado: somente seis arquivos de teste backend; nenhuma alteração em produção.
- Reexecução independente dos seis grupos alterados: `BUILD SUCCESSFUL` (26 testes), com `APP_AUTH_USERNAME=test-operator`, `APP_AUTH_PASSWORD=test-only-password` e `APP_JWT_SECRET` local de teste definidos apenas no processo.
- Aprovação: contratos de first access, reset administrativo, rate limiting e autenticação JWT estão representados e a suíte direcionada passou. Não foram encontrados testes de service-order quebrados em cascata.
- Limitação de registro: o comando `noventa` não está disponível no PATH desta sessão; tentei `noventa status` e `noventa task review`, ambos falharam como comando não reconhecido. Este arquivo registra a revisão, mas o estado CLI T4 precisa ser sincronizado pelo Planner quando a CLI estiver disponível.
- Limpeza: não foram criados scripts ou arquivos temporários próprios para a revisão; Gradle gerou apenas saídas normais de build/teste do projeto.
