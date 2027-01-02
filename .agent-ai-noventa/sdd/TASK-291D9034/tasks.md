# Tarefas — TASK-291D9034

| ID | Agente | Atividade | Dependências | Critérios de aceite | Status |
|---|---|---|---|---|---|
| T1 | Planner | Refinar requisitos, contrato, riscos e sequência; enviar checkpoint persistente ao Designer | — | Spec/plan/tasks detalhados; decisão existente preservada; Designer acionado | completed |
| T2 | Designer | Revisar segurança, tenant, contrato HTTP, rate limit, UX e risco de divulgação de estado | T1 | Registrar feedback/ajustes; liberar Builder ou escalar escolha material | completed |
| T3 | Builder | Implementar lookup de primeiro acesso, respostas claras e login inativo explícito | T2 | Lookup minimalista; senha somente após elegibilidade; status revalidado ao concluir; reset admin atual preservado | review |
| T4 | Fixer | Revisão automática gerada pelo CLI | T3 | Verificação independente | pending (gate do CLI) |
| T5 | Fixer | Revisar elegibilidade, segurança, tenant e compilação | — | Evidência de segurança e builds | completed — pass |
| T6 | Planner | Consolidar SDD, commit e PR | T5 | Evidências e estado Noventa atualizados; PR para `main`; sem merge | completed — PR #65 aberto |

## Evidência de T5

- Revisão de estados de elegibilidade, mensagens de conta desabilitada, rate limit/no-store, revalidação com locks, tenant scoping e compatibilidade aprovada.
- `backend\\gradlew.bat compileJava` passou no diretório `backend`; `npm run build` passou no `frontend` (Vite 7.3.8, 1.631 módulos); `git diff --check` passou.
- Testes automatizados não foram executados. Relatório detalhado em `t5-fixer-report.md`.

## Entrega

- Commit `7c907c7` enviado para `feature/customer-first-access`.
- PR [#65](https://github.com/Icaro90/previx-platform/pull/65) aberto com base `main`; nenhum merge foi feito.

## Decisões e limites

- O usuário aceitou prova de identidade por login somente no primeiro acesso. Não perguntar novamente.
- Mensagem de conta desabilitada em login normal só após validar a senha; segredo incorreto continua indistinguível de usuário inexistente.
- A ação administrativa de exigir nova senha já existe no modal de editar cliente. Não movê-la para a tabela de clientes nesta tarefa sem autorização explícita.
- Não há solicitação funcional de reset esquecido analisada/implementada neste escopo; não inventar entrega de e-mail/token.
