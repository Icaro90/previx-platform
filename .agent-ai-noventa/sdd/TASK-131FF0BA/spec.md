# Specification

## Solicitação original
Planejar seleção e criação de uma ordem de serviço revisável em lote a partir da Carteira de Vencimentos. Respeitar tenancy/cliente, equipamento validado, agrupamento por mesmo cliente e localização existente, admitir atividades compatíveis por item, rever itens antes de salvar, sem inventar regras regulatórias.

## Requisitos confirmados
- Na Carteira de Vencimentos, permitir selecionar mais de um vencimento/equipamento e abrir um único formulário revisável de OS.
- A OS aceita um cliente ativo e múltiplos equipamentos; cada item mantém escolha própria de atividade e caminho operacional (campo/oficina), conforme `OrderModal` e `MvpApplicationService.createServiceOrder`.
- Seleções de clientes diferentes não podem resultar em uma única OS. A revisão deve deixar cliente, equipamento, localização e vencimento visíveis antes da criação.
- A mesma OS pode incluir equipamentos do mesmo cliente em localizações diferentes, exibindo claramente a localização de cada item durante a revisão.
- Se um equipamento selecionado possuir múltiplas atividades vencidas, sinalizar a duplicidade e exigir que o usuário escolha/resolva ou divida antes de criar; não descartar vencimentos implicitamente nem enviar IDs duplicados.
- A data agendada e o técnico são campos da OS e devem ser escolhidos/revisados pelo usuário; não devem ser inferidos de uma data de vencimento.
- Usar o endpoint atual `POST /api/service-orders`; não criar um endpoint ou contrato backend se o fluxo existente atender à seleção múltipla.
- Preservar validação de equipamento/cliente, itens sem repetição e checagem de cliente ativo já aplicada pelo backend.
- Não afirmar conformidade regulatória com base somente em datas da carteira.

## Decisões humanas
- Permitido agrupar localizações diferentes de um cliente na mesma OS, com local explícito por equipamento na revisão.
- Atividades vencidas múltiplas no mesmo equipamento precisam ser resolvidas/escolhidas ou separadas antes de criar a OS.

## Hipóteses do Planner
- Um lote cria uma OS para um único cliente; a localização pode variar entre equipamentos e fica explícita na revisão. O domínio atual não restringe uma OS a uma localização.
- A seleção acompanha o usuário enquanto navega páginas e filtros da carteira, sem incluir itens não selecionados implicitamente.
- Um equipamento só entra uma vez na OS. Se tiver mais de um vencimento/atividade na carteira, a UI deve impedir seleção duplicada e deixar a atividade por item revisável.
- A ação de lote deve funcionar em desktop e em largura mobile, mantendo operação compreensível por teclado/leitor de tela.

## Checkpoint do Designer
- Aprovado após as duas decisões acima.
- Manter seleção de um cliente e estados claros entre paginação/filtros.
- Revisão mostra equipamento, local, atividade(s), caminho operacional, data/técnico; usuário pode remover itens e deve resolver equipamentos com múltiplas atividades.
- Preservar validação final do backend de cliente ativo, tenant, pertencimento e duplicidade.
- Nenhuma alteração de backend prevista; avaliar se OrderModal precisa receber metadados de vencimento para revisão.

## Fora de escopo
- Agrupar automaticamente OS por cliente/local/data/técnico.
- Definir datas/técnicos por heurística ou declarar que uma visita cobre um requisito regulatório.
- Alterações de API/backend, salvo se Designer encontrar lacuna indispensável.
