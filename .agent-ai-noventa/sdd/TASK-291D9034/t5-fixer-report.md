# T5 — Fixer report: primeiro acesso

## Veredito

**Aprovado.** A implementação atende aos critérios revisados por inspeção do diff e compilação, sem achado impeditivo.

## Critérios e evidências

- **Primeiro acesso inicia só com login:** `Login.jsx` apresenta o campo de usuário no modo `FIRST_ACCESS`; senha e confirmação só são renderizadas quando `firstAccessEligible` é verdadeiro.
- **Estados de elegibilidade:** preflight retorna somente `ELIGIBLE`, `NOT_FOUND`, `DISABLED` ou `ALREADY_ACTIVATED`; o frontend apresenta mensagem específica para cada estado.
- **Conta desabilitada:** `ConfiguredAndPersistedUserAdapter` valida a senha antes de emitir `AuthenticationResult.disabled()`. Login inexistente, conta sem senha e senha incorreta continuam no caminho genérico; cliente inativo com senha correta recebe `403` claro.
- **Revalidação no servidor:** conclusão usa `findByUsernameNormalizedForUpdate`, bloqueia o Customer com `findByIdForUpdate`, revalida estado ativo e primeiro acesso pendente dentro da transação antes de persistir a senha.
- **Abuso e cache:** preflight, conclusão e login POST passam pelo rate limiter existente; check/completion recebem `Cache-Control: no-store` antes da cadeia de filtros e os erros explícitos de primeiro acesso também são no-store. O preflight não retorna nome, ID, tenant ou token.
- **Autorização e tenant:** preflight usa login normalizado sem aceitar `providerId`; operações administrativas continuam recebendo provider do `TenantScopePort` e consultas existentes permanecem `providerId`-scoped. Rotas de primeiro acesso estão explicitamente limitadas aos métodos POST públicos.
- **Compatibilidade:** troca administrativa obrigatória permanece fora do fluxo novo; nenhum endpoint de reset/recuperação ou prova adicional foi acrescentado.

## Verificações executadas

- `backend\\gradlew.bat compileJava` no diretório `backend`: passou (`BUILD SUCCESSFUL`, 1 tarefa up-to-date).
- `npm run build` no diretório `frontend`: passou (Vite 7.3.8, 1.631 módulos).
- `git diff --check`: passou; somente avisos de normalização LF/CRLF do Git.
- Testes automatizados não executados.

## Riscos e limites

- A decisão de autenticar o primeiro acesso somente pelo login foi aceita pelo usuário e continua enumerável, mitigada por rate limit local, resposta mínima e no-store.
- A garantia concorrente é sustentada pelo lock do usuário e do Customer no adapter; não foi exercitada por teste automatizado nesta revisão.

## Estado Noventa

Revisão independente registrada em `TASK-291D9034` T5. Não alterei código nem dados.
