# Project instructions

<!-- AGENT AI NOVENTA START -->
Follow the collaboration protocol in .agent-ai-noventa/AGENT_AI_NOVENTA_PROTOCOL.md. Agent definitions are in .agent-ai-noventa/agents/. Use SDD artifacts under .agent-ai-noventa/sdd/. Communicate directly through the Noventa message log/CLI and never overwrite another agent's work.
<!-- AGENT AI NOVENTA END -->

O projeto mantém backend em `backend/` (Java 21, Spring Boot 4.2.1, Gradle e arquitetura hexagonal) e frontend React em `frontend/`, separado por temas de negócio. Preserve essa separação. Consulte `.agent-ai-noventa/context/project-context.md` para comandos e contexto.

## Execução colaborativa com Codex

### Atualização da `main` local e execução da aplicação

- Antes de atualizar a `main` local, pare a aplicação Previx que estiver rodando neste workspace. Identifique o processo e confirme que pertence ao Previx antes de encerrá-lo; não finalize processos desconhecidos apenas por ocuparem uma porta.
- Atualize a `main` com `git fetch origin main`, `git switch main` e `git pull --ff-only origin main`.
- Depois do fast-forward, reconstrua e inicie a aplicação a partir da `main` atualizada usando o comando documentado em `.agent-ai-noventa/context/project-context.md`.
- Verifique que o backend responde no endereço esperado e que o frontend servido corresponde ao build novo. Informe a URL e qualquer limitação encontrada.
- Se uma porta, banco ou outro processo impedir a parada ou reinicialização, não declare a atualização concluída nem altere/remova dados para contornar o bloqueio; identifique o processo/causa e comunique o bloqueio.

- **Classifique antes de iniciar agentes ou artefatos.** Pergunta, análise ou pesquisa somente de leitura não cria branch, worktree, execução Noventa ou SDD. Responda com evidências e fontes quando aplicável.
- Para ajuste pequeno e isolado, use branch e PR conforme o fluxo Git, mas registre contexto, critério de pronto e validação no próprio PR/tarefa; não exija pacote completo de SDD, Planner e Designer. Acione Fixer quando houver impacto comportamental relevante, risco, ou quando o autor não puder validar independentemente.
- Para feature, mudança de fluxo, bug de escopo médio ou débito técnico com impacto, use Planner e SDD enxuto (spec/plan/tasks). Faça checkpoint do Designer quando houver UX, arquitetura, segurança, contrato/API, migração ou risco material. Para mudança trivial, o Planner registra que o checkpoint não se aplica, sem abrir uma tarefa de Designer apenas por formalidade.
- Para segurança, autenticação, isolamento de tenant, dados persistidos, migração ou decisão arquitetural difícil de reverter, use SDD detalhado, Designer e Fixer independente.
- ADR registra decisões técnicas estruturais e consequências; não substitui spec de produto e não é necessário para cada tarefa.
- Não espere autorização separada para criar branch/worktree quando a implementação já foi autorizada. Peça decisão humana apenas quando houver escolha de produto material sem resposta no pedido ou evidência suficiente. Se uma ferramenta ou vaga de agent bloquear um gate, avise o usuário imediatamente e continue frentes independentes; não deixe agentes `running` ociosos esperando.
- Subagents encaminham imediatamente qualquer pedido ou dúvida — acesso/permissão, contexto, regra de negócio, requisito, ferramenta, validação ou decisão de produto — ao Planner/root, informando a ação bloqueada, o motivo, as opções e a recomendação. O Planner/root centraliza a pergunta no chat. Não dependa de a interface encaminhar automaticamente pedidos internos de subagent e nunca espere em silêncio.
- Antes de lançar trabalho paralelo, confira as vagas de agents. Planeje gates dependentes em sequência; ao concluir sua etapa, o Planner deve entregar artefatos/status e encerrar para liberar a vaga ao Designer/Builder/Fixer. Use worktree só para branch de implementação ou conflito provável, não para leitura.
- Mantenha uma fila explícita de etapas autorizadas que aguardam vaga. Quando uma vaga liberar, inicie automaticamente a próxima etapa dependente já aprovada (Designer, Builder ou Fixer) e atualize o status; não espere o usuário pedir novamente. Se não houver etapa pronta ou existir bloqueio/decisão humana, informe o usuário imediatamente e continue qualquer trabalho independente.
- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
- Mostre ao usuário uma lista de status por agent antes e durante o trabalho, atualizando para `pending`, `running`, `blocked`, `review` ou `completed` conforme o estado real. Não apresente como iniciado um agent que ainda não foi lançado.
- Mantenha os status e resultados da execução no Noventa usando a CLI quando houver uma execução criada. Registre mensagens e dependências relevantes. O acompanhamento no chat deve refletir o trabalho real dos subagents.
- Para Builders liberados em features, fluxos e mudanças de risco/impacto material, mantenha a tarefa em `review` e acione Fixer independente para validar critérios, contrato e validação pertinente. O Builder corrige e o Fixer revalida. Não exija sessão de Fixer para pesquisa somente de leitura ou alteração trivial já coberta por revisão/CI; registre a validação proporcional.
- Após o Planner fechar uma feature ou mudança de risco, inicie Designer antes do Builder. O Designer registra questões de fluxo, arquitetura, contrato, UX e riscos ou `sem revisão de design necessária` com justificativa. Para ajuste trivial, registre por que checkpoint não se aplica e não abra uma etapa pendente sem trabalho.
- Todo agent deve comunicar dúvidas, requisitos ambíguos, hipóteses contestadas ou discordâncias diretamente ao responsável pela tarefa/artefato. O responsável responde ou revisa o artefato; ninguém segue em silêncio com uma suposição contestada. Se não houver acordo, escale ao Planner e, para decisões de produto, ao usuário.
- Evite escrita simultânea nos mesmos arquivos. Divida arquivos sem sobreposição ou use worktrees quando houver conflito provável; integre e revise os resultados antes de concluir.
- No backend, mantenha domínio independente de Spring/JPA, casos de uso e portas na aplicação, REST em adaptadores de entrada e JPA em adaptadores de saída.
- No frontend, organize módulos React por tema de negócio (dashboard, customers, extinguishers, service-orders e sales); mantenha API e componentes compartilhados em módulos comuns.
- O Noventa CLI mantém estado e gera prompts, mas não inicia sessões Codex. O Codex é o executor nesta configuração e inicia os subagents pela sessão atual, sem token/API key do Codex.
- Para toda alteração no repositório — feature, correção, documentação ou débito técnico — crie uma branch exclusiva `feature/<assunto-curto>` a partir de `main` antes de editar. Não misture pedidos independentes na mesma branch.
- Use [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/) em todo commit, no formato `<type>(<scope>): <description>`; o escopo é opcional. Use tipos coerentes como `feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore` e `style`. Marque breaking changes com `!` no cabeçalho ou com um rodapé `BREAKING CHANGE: <descrição>`.
- Depois da implementação e das revisões necessárias, faça commit e push e abra um PR sempre com base em `main`. O Planner coordena esse fluxo; não faça merge sem pedido explícito do usuário.
- Ao concluir, o Planner entrega ao usuário um resumo do que foi feito, validações e resultados, branch, commit, link do PR e bloqueios ou riscos restantes. Se não for possível abrir o PR, mantenha a execução bloqueada e informe o motivo concreto.
