# Tarefas — Segurança da aplicação: validação/erros

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | planner | Confirmar findings preliminares e ownership | — | completed |
| T2 | designer | Revisar nested validation, bounds e erros seguros | T1 | completed |
| T3 | builder | Corrigir falhas demonstradas em DTO/erro e testar | T2 | review |
| T4 | fixer | Revisão independente de T3 | T3 | running |

## Ownership disjunto
T3 deve limitar-se a `ApiDtos.java`, `ApiExceptionHandler.java` e testes REST/DTO específicos. Não tocar SecurityConfiguration, filter/rate-limit, JWT, frontend ou modelo de domínio.

## Findings iniciais (não são ainda vulnerabilidades confirmadas)
- `ServiceOrderRequest.items` recebe DTO aninhado sem `@Valid` aparente, então constraints do elemento podem não executar. Testar por Bean Validation e request real.
- Collections e `details` map não têm tamanhos máximos explícitos; Designer deve confirmar limites de negócio/operacionais antes da implementação.
- Handler trata erros conhecidos com respostas curtas, mas não há catch-all observado; comportamento de exceção inesperada deve ser observado em teste, não presumido.
- Request records/field constraints e família allowlists existem; preservar contratos de entrada válidos.

## Checkpoints
- Designer aprova bounds e alcance antes do Builder; user decision somente se valores propostos cortarem fluxo normal conhecido.
- Fixer requer resultado executável de testes e resposta HTTP sem stack, SQL, segredo ou valores pessoais desnecessários.

## Resultado do Designer
- T2 aprovado; nested @Valid gap confirmado.
- Bounds: 500 OS items, 500 group IDs, 32 details keys, @Digits DECIMAL(19,2); sem general body cap sem medição de deployment.
- Test unknown exception, only add generic 500 if it leaks sensitive diagnostics. No product decision required.
- Builder T3 está rodando; Fixer T4 será lançado após T3 entrar em review.

T3 report: [builder-t3-report.md](builder-t3-report.md). DTO validation emitted 4/4 XML passes, compileTestJava/Vite pass. MockMvc integration is evidence-blocked by the Windows worker pipe (no XML); error handler unchanged because no unexpected 500 leak was observed. T4 independent Fixer is running.

## Resultado do Designer
- Confirmado gap de cascata @Valid em ServiceOrderRequest.items; testar invalid nested input antes do use case.
- Bounds aprovados: 500 OS items, 500 group IDs, 32 detail keys; alinha DECIMAL a V1 DECIMAL(19,2). Não fixar body cap geral sem topologia/medição.
- Exceção inesperada deve ser exercitada em MockMvc. Não adicionar catch-all se o Boot já devolve body genérico; se vazamento comprovado, generic 500 sem exception text e sem log de payload/token/PII.
- Nenhuma decisão de produto necessária para escopo atual. Parecer: designer-review.md.
