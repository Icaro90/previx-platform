# Especificação — Progresso por item

## Contexto e origem
Execução de implementação derivada da análise `TASK-B80BEC39` e do checkpoint aprovado `.agent-ai-noventa/sdd/TASK-F0ED6784/designer-checkpoint.md`. O Designer anterior recomenda protótipo reversível de resumo expansível por OS; a ação continua pertencendo ao item/equipamento.

## Objetivo
Tornar o próximo passo operacional encontrável em OS com múltiplos itens e caminhos mistos de campo e oficina, sem alterar contrato técnico, estados ou regras de domínio.

## Escopo
- Preservar listagem/tabela e filtros de OS como estrutura externa.
- Adicionar resumo por OS com contagens explicitamente qualificadas e disclosure expansível acessível.
- Na expansão, apresentar cada equipamento como unidade independente com modo, etapa atual e ação habilitada em destaque.
- Diferenciar claramente status da OS, fluxo operacional do item, resultado técnico e pré-requisito que bloqueia etapa futura.
- Reduzir densidade mobile mantendo contexto, item e ação relacionados.
- Preservar histórico, resultado técnico, evidência e handlers existentes; disclosures secundários podem continuar no item.

## Fora de escopo
Backend/API/persistência, estados e regras, inferência de transições ou resultado, notificação, novo filtro, configuração de fluxo, agrupamento principal por etapa e mudanças nos modais/rotas de negócio sem necessidade validada pelo Designer.

## Critérios de aceitação
1. Uma OS multi-item pode ser expandida/recolhida por controle acessível com nome e estado exposto; filtros/busca/status atuais permanecem funcionais.
2. Cada item expandido mostra rótulo do equipamento, modo e etapa, além da ação existente quando habilitada.
3. Se uma transição está bloqueada por conclusão técnica, a tela comunica o pré-requisito e destaca a ação técnica disponível, sem apresentá-la como uma etapa executável.
4. Item com serviço tecnicamente concluído e fluxo operacional ainda pendente não é marcado visualmente como entregue/finalizado.
5. A transição/conclusão aberta ainda identifica o item/OS corretos e mantém handlers atuais.
6. Desktop e viewport estreito permitem chegar à ação sem rolagem horizontal da tabela; histórico, resultado e evidência seguem associados ao item.
7. Não há mudança de API, payload, estado persistido, comportamento de habilitação, nem de `workflowPresentation` fonte da verdade.

## Critérios orientados a tarefas
Em protótipo validado com amostra de OS mista, pessoa deve (a) localizar próxima ação de item em campo, (b) localizar próxima ação de item em oficina, (c) perceber que conclusão técnica não significa entrega, e (d) escolher a ação disponível correta quando próxima transição depender de conclusão técnica. Repetir em viewport móvel; registrar erros e observações. Se não houver participante, reportar apenas verificação técnica e não alegar melhora de usabilidade.

## Riscos / decisões
- Um clique para expandir pode esconder ação urgente; avaliar expansão inicial apenas com evidência e não ativá-la por default nesta tarefa.
- Contagens devem descrever itens/ações e nunca se passar por estado agregado ou técnico da OS.
- Dados sem fluxo definido seguem sem ação inferida.
- Sem decisão humana pendente conforme checkpoint anterior; Designer da nova execução deve confirmar requisitos e sinalizar se o protótipo excede a apresentação ou suscita nova decisão.
