# T4 — Revisão do Fixer

## Resultado

A revisão independente aprovou T3. O fluxo implementa a decisão de exigir troca de senha no próximo login para contas que concluíram o primeiro acesso. As ações administrativas são restritas a ADMIN; reemissão de primeiro acesso verifica o estado da conta e não gera token para conta que já definiu senha. A versão da credencial é conferida nas requisições autenticadas, revogando JWTs anteriores após a exigência ou atualização da senha. A credencial `PASSWORD_CHANGE` recebe apenas a autoridade para completar a troca, e a UI conduz esse fluxo antes de montar o workspace.

## Evidências executadas pelo Fixer

- `frontend/npm test`: passou, 34/34.
- `backend/gradlew.bat test --tests '*AuthHttpSecurityTests' --tests '*ApiAuthorizationMatrixTests' --tests '*AccountAccessApplicationServiceTest' --tests '*LoginApplicationServiceTest' --tests '*JwtIssuerValidationTest' -x buildFrontend`: passou, `BUILD SUCCESSFUL`.
- XMLs correspondentes confirmam: AuthHttpSecurity 4/4; ApiAuthorizationMatrix 7/7; AccountAccessApplicationService 7/7; LoginApplicationService 2/2; JwtIssuerValidation 2/2, sem falhas.
- `git diff --check`: passou.
- Revisão de segurança e contrato confirmou `@PreAuthorize` equivalente por regra de SecurityFilterChain em rotas `/api/customers/*/access/**`, resumo de acesso sem token bruto, autorização ampla apenas com `SCOPE_FULL_ACCESS` e bloqueio da credencial limitada em APIs de negócio.

## Limitações observadas

A execução da suíte backend inteira pelo Fixer terminou com erro interno de leitura/escrita dos resultados binários do Gradle (`EOFException`/arquivo `in-progress-results-generic.bin` ausente), enquanto outra execução Gradle usava a mesma pasta `backend/build/test-results/test`. Não há XML de falha para os testes focados; o comando focado acima encerrou com sucesso. O Builder registrou uma execução anterior da suíte inteira com sucesso em `t3-implementation-report.md`, mas esta revisão não declara a repetição independente da suíte inteira como aprovada.

`npm run build` não foi validado porque o Vite não está instalado na worktree; o relatório T3 registra falha de cache offline para `yallist`. O Fixer não criou arquivos descartáveis; os relatórios de testes e arquivos `backend/build` são saídas do projeto e foram preservados.

## Decisão

`pass` — critérios de segurança, contrato, fluxo e testes focados passaram. O risco residual é apenas a repetição da suíte backend inteira e o build React em ambiente com dependências instaladas.
