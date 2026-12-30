# Spec — sincronizar Noventa com upstream

## Contexto

O usuário pediu para atualizar o framework Agent AI Noventa incorporado ao Previx a partir de `src/` da branch `main` do repositório `Icaro90/agent-ai-noventa`. A cópia local está em `.agent-ai-noventa/cli/src`.

Base já importada anteriormente no Previx pela PR #60: `bef43c0`. Alvo fixado para esta sincronização: upstream `main` em `0550bb1fc890538ebe35e264e20421255039e402` (merge da PR #9, liveness, heartbeats, métricas e perfil Devin).

## Objetivo

Atualizar de forma controlada os arquivos de TypeScript em `.agent-ai-noventa/cli/src` que diferem ou ainda não existem localmente, para refletir o alvo upstream fixado, preservando extensões e configurações próprias do Previx.

## Escopo

- Sincronizar somente os arquivos sob `src/` cuja diferença foi confirmada por comparação de blobs entre a base importada e o alvo. A comparação do runner do Planner encontrou 9 arquivos alterados/ausentes e nenhum arquivo extra local no escopo.
- Os arquivos observados no diff incluem `cli/index.ts`, `context/project-context.ts` (novo), `domain/types.ts`, `index.ts`, `observability/metrics.ts` (novo), `runtime/agent-runtime.ts`, `runtime/execution-profile.ts` e `workspace/prompt-builder.ts`; reconciliar a lista final com a comparação de blobs antes da cópia, pois a contagem confirmada é nove.
- Não substituir o pacote inteiro nem executar atualização ampla do Noventa.

## Fora de escopo

- Alterações de produto no Previx ou no backend/frontend da aplicação.
- Atualizar documentação, skills, templates ou demais arquivos upstream fora de `src/`, salvo se o Designer comprovar que um arquivo complementar é requisito técnico para compilar ou executar a mudança. Nesse caso, registrar o motivo e limitar a inclusão ao necessário.
- Alterar dependências sem necessidade demonstrada.

## Requisitos

1. Os arquivos sincronizados devem corresponder ao conteúdo do commit upstream fixado, sem misturar versões de commits diferentes, exceto o hardening de contexto aprovado pelo usuário em `cli/index.ts` e `context/project-context.ts`.
2. Configuração, contexto e extensões locais do Previx fora dos arquivos divergentes de `src/` devem ser preservados.
3. Imports, exports, tipos e comandos acrescentados pelo upstream devem permanecer coerentes com o pacote local.
4. A implementação deve esclarecer os limites de segurança do novo contexto lexical local, incluindo quais arquivos podem alimentar prompts e se a funcionalidade é habilitada por padrão.
5. O monitoramento de heartbeat e métricas deve observar estado local sem cancelar ou alterar tarefas automaticamente.
6. O perfil Devin deve ser tratado como configuração de CLI; não adicionar SDK, credenciais ou dependência de serviço externo sem pedido explícito.
7. A recuperação lexical deve permanecer desativada por padrão e só ser executada com `--context=local`.
8. Quando a recuperação lexical for explicitamente ativada, arquivos ignorados pelo Git (incluindo regras de `.gitignore` aninhados) não devem ser incluídos.

## Critérios de aceite

- Os nove caminhos divergentes/ausentes sob `src/` foram sincronizados do commit `0550bb1fc890538ebe35e264e20421255039e402`; a revisão registra a exceção local de hardening e uma comparação de conteúdo para os outros caminhos.
- Nenhuma mudança não relacionada fora do escopo foi introduzida.
- `package.json` e `tsconfig.json` locais foram comparados com upstream; ambos aparentam estar idênticos à versão upstream inspecionada. Se a revisão final achar dependência ou configuração necessária, justificar no PR.
- O Builder registra validação pertinente de compilação e testes do CLI, ou explica objetivamente por que não foi possível executá-los.
- Designer avalia, antes do Builder, a fronteira de contexto/prompt, defaults de comandos e compatibilidade com extensões locais. Fixer revisa critérios e validação depois do Builder.

## Evidências iniciais e riscos

- A mudança upstream adiciona um provedor lexical local de contexto de projeto, heartbeats/estado de liveness, métricas e um perfil de execução Devin.
- O provedor lexical trabalha offline e limita arquivos/snippets, mas a inspeção inicial indica exclusões por diretório e padrões de nome de arquivo, sem cobertura geral de `.gitignore`. O Designer deve verificar o comportamento real e decidir se os limites existentes são adequados ou se cabe ajuste dentro deste sync.
- O contexto recuperado pode ser incorporado aos prompts salvos/enviados ao runtime. A política de exclusões e a ativação padrão precisam ser explícitas.
- Os comandos de monitoramento e métricas leem o estado local da execução. Confirmar que sua semântica é apenas observacional.
- A inspeção do pacote mostrou `package.json` e `tsconfig.json` idênticos ao upstream; a necessidade de trazer materiais complementares fora de `src/` não está demonstrada.
- Decisão humana registrada em 2026-12-30: opção B — sincronizar o upstream e endurecer a recuperação lexical para ser opt-in e respeitar `.gitignore`.
- Incluir um arquivo texto portável com prompt de handoff para outro projeto, registrando o escopo, a política de contexto e os critérios de validação.
