# Specification — Experiência de Ordens de Serviço

## Problema

A tela de Ordens de Serviço mantém a faixa de filtros em rolagem horizontal e concentra informação operacional extensa dentro das linhas da tabela. A criação da OS também pede dados da ordem e decisões diferentes por equipamento em um único formulário longo. Isso torna difícil localizar uma ordem, entender seu estado e cadastrar atendimentos com vários equipamentos.

## Objetivo

Deixar a fila de OS fácil de percorrer e revisar, e tornar a criação previsível em três etapas, sem alterar regras de negócio, dados persistidos nem contratos da API.

## Escopo confirmado

1. **Rolagem da fila:** remover a rolagem horizontal própria da faixa de filtros. Os filtros devem quebrar em mais de uma linha ou usar uma apresentação compacta em telas estreitas. A região da tabela é a única região do bloco de lista com rolagem horizontal e vertical; o scroll geral da página continua disponível quando a altura da viewport exigir.
2. **Lista e detalhe da OS:** reduzir cada linha a informação para localizar e priorizar a ordem. Tirar itens detalhados, transições do workflow, histórico e evidências da célula da tabela e movê-los para uma visão dedicada de detalhe dentro da mesma tela. O controle de retorno preserva busca, filtros, ordenação, paginação e posição da fila.
3. **Criação da OS:** organizar a criação em três etapas:
   - Cliente e equipamentos: selecionar cliente e equipamentos disponíveis, com busca e contagem de selecionados.
   - Serviços: definir atividade e caminho operacional por equipamento; permitir aplicar um valor aos selecionados e manter ajustes por equipamento.
   - Agendamento e revisão: data, técnico, observações e resumo final antes de salvar.

## Regras e compatibilidade

- Preservar o contrato atual `POST /api/service-orders` e o formato dos itens (`equipmentId`, `activityType`, `executionMode`).
- Preservar a regra de no máximo uma ocorrência do mesmo equipamento por OS, e exigir atividade e caminho operacional válidos para cada item.
- Preservar atividades existentes: inspeção, manutenção e recarga; e caminhos: campo e oficina.
- Preservar o prefill vindo da carteira de vencimentos, validar cliente/equipamentos recebidos e deixar clara a diferença entre data de vencimento e data agendada.
- Preservar as ações de concluir item, avançar etapa, consultar resultado, histórico e evidências no detalhe.
- Ao voltar de uma etapa do formulário, manter as escolhas feitas. Criar a OS somente ao confirmar na etapa final.
- A padronização do texto/estado do submit (`Salvar` / `Salvando…`), dos CTAs globais e do botão Sair pertence à execução separada `TASK-97BFCED2`. Nesta execução, preservar o comportamento de submit e deferir apenas o rótulo/estado visual para a branch de botões.
- Não introduzir edição/cancelamento de OS, novas regras de permissões, estado de rascunho ou novos campos nesta execução.

## Critérios de aceite

### Rolagem e filtros

- A faixa `service-order-queue` não exibe nem exige rolagem horizontal em desktop ou mobile; seus controles quebram de forma legível ou usam controle compacto acessível.
- Busca, filtros de status/progresso e chips de fila continuam funcionando e não ficam recortados.
- Apenas a região da tabela possui overflow interno horizontal/vertical; teclado pode focar e operar o scroll da tabela e seu cabeçalho permanece compreensível.
- A tabela não força a página inteira a exceder a largura da viewport.

### Lista e detalhe

- Linhas exibem o suficiente para reconhecer OS e cliente, data/técnico, estado da fila/status e resumo de progresso; não contêm painéis de evidência, histórico completo ou controles de workflow por item.
- A pessoa abre o detalhe da OS e retorna sem perder busca, filtros, ordenação, página ou posição da fila; o detalhe identifica OS e cliente e lista os itens com atividade, caminho e estado/próxima ação.
- Concluir item, avançar workflow, consultar resultado/histórico e acessar evidências continuam funcionando e exibem erro/sucesso existente.
- A visão dedicada tem título acessível, botão de retorno visível e navegação por teclado previsível; em viewport estreita ocupa a área principal sem scroll horizontal da página.
- Busca, filtros, ordenação e paginação da lista continuam operando sobre OS, não sobre seus itens internos.

### Formulário de criação

- A sequência e indicador de progresso são claros nas três etapas e a pessoa pode voltar sem perder escolhas.
- Cliente e equipamentos são configurados antes das decisões de serviço; cliente e equipamentos prefillados são mostrados e validados antes de salvar.
- Aplicar atividade/caminho em lote afeta só os equipamentos selecionados; alterações individuais continuam possíveis e são visíveis no resumo.
- A última etapa mostra cliente, equipamentos e decisões por item, data, técnico e observações, com erros associados ao campo/etapa.
- Não é possível avançar para salvar sem cliente, pelo menos um equipamento, atividade e caminho válidos por item; equipamento duplicado não pode ser criado na mesma OS.
- Confirmar salva exatamente uma OS no contrato atual; falha de API preserva o formulário e informa o erro. Sucesso fecha o fluxo e atualiza a fila como hoje.
- Mobile mantém inputs, seleção, botões de etapa e revisão utilizáveis sem scroll horizontal fora da área de tabela.

## Evidências e referência de design

- Código atual: `frontend/src/themes/service-orders/ServiceOrders.jsx`, `OrderModal.jsx`, `service-orders.css`, `WorkflowTransitionModal.jsx`, `ServiceOrderEvidencePanel.jsx` e `frontend/src/shared/ui/Primitives.jsx`.
- A fila usa `.service-order-queue { overflow-x: auto }`; a tabela tem seu próprio `.table-scroll`. O modal atual reúne seleção, dados por equipamento, agendamento e notas; cada linha da tabela também apresenta detalhes, workflow, histórico e evidências.
- Carbon Data Table orienta separar toolbar/ações globais e usar expansão para revelar detalhes sob demanda: https://www.carbondesignsystem.com/building-blocks/core/components/data-table/guidelines (acesso em 2027-01-02).
- NN/G aponta os custos de comparação com colunas distantes e leitura/edição de um registro único em tabela larga: https://www.nngroup.com/articles/data-tables/ (acesso em 2027-01-02).
- NN/G e UK Parliament recomendam revelar campos por contexto e agrupar perguntas relacionadas, considerando que usuários recorrentes podem preferir mais dados por tela: https://www.nngroup.com/articles/4-principles-reduce-cognitive-load/ e https://designsystem.parliament.uk/how-tos/designing-forms (acesso em 2027-01-02).
- Maersk recomenda conter o overflow dentro da tabela e manter identificador da linha visível quando há scroll horizontal: https://designsystem.maersk.com/components/table/index.html (acesso em 2027-01-02).

## Fora do escopo

- Padronização global dos botões, incluindo cor do logout; esta demanda segue em execução separada.
- Alterações de backend/API/banco, status de OS, regras de workflow ou regras de tenant.
- Pesquisa com usuários durante este ciclo; os critérios incluem validação manual com tarefas operacionais antes de liberar.

## Dúvidas e hipóteses

- Nenhuma decisão de produto bloqueia a especificação. O Designer rejeitou o drawer por falta de focus trap/restauração de foco no Modal atual e risco de modais aninhados; a visão dedicada preserva os modais existentes de concluir/transicionar.
