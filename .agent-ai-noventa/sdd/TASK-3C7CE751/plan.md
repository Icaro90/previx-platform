# Plano — sincronização controlada do Noventa

## Estado

Planner, Designer, implementação e revisão independente concluídos. Decisão humana B registrada: contexto lexical opt-in e respeito a `.gitignore`. `npm run build` passou; testes não executados. T5 consolida os artefatos e prepara commit/PR.

## Abordagem

1. Comparar os blobs da cópia local com `bef43c0` e `0550bb1fc890538ebe35e264e20421255039e402`; registrar a lista exata dos nove arquivos divergentes/ausentes.
2. Designer avalia exposição de contexto em prompts, exclusões de arquivos, defaults/flags, efeitos de heartbeat/monitor/metrics, perfil Devin e necessidade de conteúdo complementar fora de `src/`.
3. Builder sincroniza os nove caminhos aprovados em `src/`, preservando alvo de commit único, e aplica somente o hardening decidido pelo usuário nos dois arquivos de contexto. Não usar comando amplo de upgrade.
4. Fixer compara os sete arquivos sem hardening com o SHA fixado, revisa a exceção local de contexto e confirma importação, default opt-in, exclusões e build. Revisão independente aprovada.
5. Registrar conclusão e limitações na execução Noventa e no PR.

## Validação proposta

- Comparar conteúdo/hashes dos arquivos sincronizados com o commit de upstream fixado.
- No diretório `.agent-ai-noventa/cli`, `npm run build` foi executado e passou. Testes não foram executados nesta etapa.
- Inspecionar o diff final para confirmar que arquivos de Previx fora do escopo não foram alterados.

## Gate do Designer

Antes da implementação, revisar especialmente `context/project-context.ts` e o caminho de inclusão do contexto em prompts. Confirmar se `.gitignore` deve ser respeitado, se a filtragem por nomes e diretórios é suficiente e se há risco de material sensível entrar em contexto persistido. Avaliar também se heartbeat/metrics são apenas observacionais e se o perfil Devin não exige dependências adicionais. Registrar `sem revisão de design necessária` para qualquer subárea sem impacto material, com justificativa.

## Riscos e mitigação

- **Contexto local contém informação sensível:** avaliar exclusões e opt-in/default no checkpoint do Designer; manter correção restrita ao código sincronizado se necessária.
- **Divergência local deliberada:** os arquivos `cli/index.ts` e `context/project-context.ts` diferem do SHA upstream para aplicar a decisão humana B; preservar esse registro no PR.
- **Fonte vendorizada mistura versões:** fixar um SHA e comparar todos os arquivos divergentes antes/depois.
- **Mudanças de runtime alteram estado da execução:** revisar semântica de liveness e garantir que monitoramento não muta nem cancela tarefas.
- **Arquivos complementares ausentes:** não trazer documentação/skills por conveniência; incluir apenas se a análise comprovar requisito de compilação ou execução.
