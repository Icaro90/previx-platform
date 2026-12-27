# Plano — Progresso de ordens de serviço

## Estado
Planejamento e checkpoint de design concluídos; Builder não liberado. O conteúdo SDD está pronto, porém o registro CLI deixou T1 em `review` e manteve T2 pendente: a CLI não permite concluir T1 após passar para `review` e não aceita retornar seu status a `running`. Nenhum código foi alterado.

## Direção de produto/UX a validar
Manter tabela/listagem de OS como estrutura externa e prototipar resumo expansível por OS, com cartões/linhas independentes por equipamento. Item continua como unidade de ação, coerente com handlers/endpoints. No detalhe, destacar a ação habilitada por item; explicar pré-requisito sem chamar transição bloqueada de ação disponível. Separar explicitamente status OS, etapa operacional, conclusão técnica e evidência. Não usar agrupamento por etapa como organização principal: campo e oficina têm trilhas distintas. Não expandir OS automaticamente sem evidência de teste de tarefa.

## Sequência
1. Planner registra requisitos, critérios e limites (T1).
2. Designer revisa fluxo, arquitetura, contratos, responsividade e riscos; registra checkpoint em `designer-checkpoint.md` (T2).
3. Após checkpoint aprovado e eventuais decisões registradas, Builder prototipa/implementa somente a apresentação nos arquivos frontend definidos (T3).
4. Fixer independente revisa o resultado, verifica os critérios e executa apenas comandos de build/teste necessários, registrando evidência (T4).

## Limites técnicos
- Sem alteração backend, API, persistência, estados ou regra que governa elegibilidade das ações.
- Reutilizar `nextWorkflowAction`, rótulos/estágios e handlers já existentes como fonte de verdade.
- Não renomear ou fundir status operacional, resultado técnico e status geral da OS.
- Preservar suporte a dados sem modo/etapa e os disclosures de histórico, resultado e evidência.
- Não manter duas interfaces completas sem evidência; resumo expandível deve ser implementável como camada de apresentação com retorno à tabela/visão existente em caso de falha de usabilidade.

## Validação de UX
Executar cinco tarefas: (a) achar item e ação habilitada em campo; (b) achar item e ação habilitada em oficina; (c) distinguir conclusão técnica de etapa operacional pendente (por exemplo, entrega); (d) identificar pré-requisito técnico e selecionar ação disponível; (e) acionar item correto em desktop e viewport estreito. Registrar sucesso, tempo/erros e observações; sem participantes, validar apenas semântica/layout técnico e não alegar ganho de usabilidade.

## Riscos/dependências
- O Designer pode identificar questão de descoberta visual/acessibilidade, que deve ser resolvida no checkpoint antes do Builder.
- Critérios de sucesso requerem tarefas de teste com usuário/proxy; sem participantes, Builder/Fixer podem validar semântica e layout técnico, mas não alegar ganho comprovado de tempo ou usabilidade.
- Uma futura mudança de regras de transição ou encerramento exigiria especificação separada e decisão de produto.
