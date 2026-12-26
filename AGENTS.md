# Project instructions

<!-- AGENT AI NOVENTA START -->
Follow the collaboration protocol in .agent-ai-noventa/AGENT_AI_NOVENTA_PROTOCOL.md. Agent definitions are in .agent-ai-noventa/agents/. Use SDD artifacts under .agent-ai-noventa/sdd/. Communicate directly through the Noventa message log/CLI and never overwrite another agent's work.
<!-- AGENT AI NOVENTA END -->

O projeto mantém backend em `backend/` (Java 21, Spring Boot 4.2.1, Gradle e arquitetura hexagonal) e frontend React em `frontend/`, separado por temas de negócio. Preserve essa separação. Consulte `.agent-ai-noventa/context/project-context.md` para comandos e contexto.

## Execução colaborativa com Codex

- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
- Mostre ao usuário uma lista de status por agent antes e durante o trabalho, atualizando para `pending`, `running`, `blocked`, `review` ou `completed` conforme o estado real. Não apresente como iniciado um agent que ainda não foi lançado.
- Mantenha os status e resultados da execução no Noventa usando a CLI quando houver uma execução criada. Registre mensagens e dependências relevantes. O acompanhamento no chat deve refletir o trabalho real dos subagents.
- Cada entrega de Builder exige revisão independente do Fixer. Ao terminar, mantenha a tarefa em `review` e acione um Fixer para validar código, contrato e comandos de build/teste. Se houver correção, o Builder corrige e o Fixer revalida. Só marque a tarefa Builder como `completed` depois da aprovação do Fixer; aplique isso a cada Builder, inclusive quando houver vários em paralelo.
- Após o Planner fechar requisitos e tarefas, sempre inicie uma checagem do Designer antes de liberar qualquer Builder. O Designer registra se há questões de fluxo, arquitetura, contrato, UX ou riscos a resolver; se não houver, registra explicitamente `sem revisão de design necessária` e a justificativa. Só então o Planner libera Builders.
- Todo agent deve comunicar dúvidas, requisitos ambíguos, hipóteses contestadas ou discordâncias diretamente ao responsável pela tarefa/artefato. O responsável responde ou revisa o artefato; ninguém segue em silêncio com uma suposição contestada. Se não houver acordo, escale ao Planner e, para decisões de produto, ao usuário.
- Evite escrita simultânea nos mesmos arquivos. Divida arquivos sem sobreposição ou use worktrees quando houver conflito provável; integre e revise os resultados antes de concluir.
- No backend, mantenha domínio independente de Spring/JPA, casos de uso e portas na aplicação, REST em adaptadores de entrada e JPA em adaptadores de saída.
- No frontend, organize módulos React por tema de negócio (dashboard, customers, extinguishers, service-orders e sales); mantenha API e componentes compartilhados em módulos comuns.
- O Noventa CLI mantém estado e gera prompts, mas não inicia sessões Codex. O Codex é o executor nesta configuração e inicia os subagents pela sessão atual, sem token/API key do Codex.
- Para toda alteração no repositório — feature, correção, documentação ou débito técnico — crie uma branch exclusiva `feature/<assunto-curto>` a partir de `main` antes de editar. Não misture pedidos independentes na mesma branch.
- Use [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/) em todo commit, no formato `<type>(<scope>): <description>`; o escopo é opcional. Use tipos coerentes como `feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore` e `style`. Marque breaking changes com `!` no cabeçalho ou com um rodapé `BREAKING CHANGE: <descrição>`.
- Depois da implementação e das revisões necessárias, faça commit e push e abra um PR sempre com base em `main`. O Planner coordena esse fluxo; não faça merge sem pedido explícito do usuário.
- Ao concluir, o Planner entrega ao usuário um resumo do que foi feito, validações e resultados, branch, commit, link do PR e bloqueios ou riscos restantes. Se não for possível abrir o PR, mantenha a execução bloqueada e informe o motivo concreto.
