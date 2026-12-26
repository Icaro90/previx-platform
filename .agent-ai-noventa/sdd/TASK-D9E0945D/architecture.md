# Parecer do Designer — Modelo comum de equipamentos e OS Previx

**Execução:** `TASK-D9E0945D` · **Checkpoint:** `T2` · **Data:** 2026-12-26

## Veredito

**Ajustes necessários; decisão de design registrada e checkpoint aprovado para implementação da base comum.** Usar `Equipment` como identidade canônica do ativo, manter dados técnicos em extensões por família e transformar a OS em cabeçalho com itens individuais. Não há decisão de produto que impeça a implementação do núcleo conforme os requisitos já confirmados. Os Builders de família devem aguardar o núcleo/porta compartilhada ou trabalhar apenas em superfícies que não dependam dela.

## Evidência do estado atual

- `Extinguisher` hoje contém os dados de identidade operacional (cliente, localização e status) e dados técnicos (número de série, agente/tipo, capacidade e fabricante) no mesmo agregado.
- `ServiceOrder` e `ServiceOrderJpaEntity` apontam para exatamente um extintor; o `result` fica no cabeçalho. A API request exige `customerId` + `extinguisherId`; o frontend em `themes/service-orders/OrderModal.jsx` segue o mesmo contrato.
- `ExtinguisherJpaEntity` tem `customer_id`, `location`, `status` e datas; o banco H2 local usa `ddl-auto=update` e não há migrações versionadas no `src/main/resources`.
- Frontend tem temas separados e pode manter a experiência de cada família isolada, com transporte/seletores comuns em `shared`.

## Contrato recomendado

### Identidade e famílias

- Criar agregado comum `Equipment` com ID estável (`Long`, compatível com o estilo e API atuais), `customerId`, `family`, `locationDescription` opcional e status de cadastro/atendimento. Entidades de domínio não importam JPA/Spring.
- `EquipmentId` é a identidade canônica dos itens de OS e histórico. Identificadores de série, patrimônio ou ponto são campos da família, não IDs globais. Não generalizar unicidade entre famílias; preservar a unicidade atual de série de extintor na primeira migração.
- Extintores permanecem uma família. Dados próprios ficam em extensão 1:1 (`ExtinguisherDetails`) e compartilham o ID da identidade. Hidrante/mangueira/válvula, alarme e iluminação têm extensões/pacotes próprios. Evitar uma tabela-base com dezenas de colunas nulas ou JSON livre para dados técnicos consultáveis.
- `locationDescription` começa como texto opcional por equipamento, conforme a ficha atual de extintor. Não criar `Site/Location` com endereço ou filial reutilizável sem requisito confirmado de múltiplos locais cadastráveis por cliente.
- Identidade comum inclui o cliente, não presume equipamentos transferíveis entre clientes. Transferência, exclusão e política de baixa/inativação não foram requisitadas; não permitir exclusão física de ativo com histórico. Restrições de criação de OS para inativos devem seguir a semântica já adotada para `Customer` e ser explicitadas no Planner antes da implementação.

### Grupos e sistemas opcionais

- Confirmo agrupamento **opcional**; ativo autônomo é válido. Usar entidade nomeada `EquipmentGroup` associada ao mesmo cliente, com `kind` (por exemplo, sistema, circuito ou fonte) e relação de membros por `EquipmentId`.
- Não introduzir árvore pai-filho no MVP: não há requisito de navegação hierárquica. Permitir no máximo um vínculo de cada equipamento por dimensão/tipo de grupo, com mais de uma dimensão opcional (por exemplo, sistema e circuito), evitando conflito entre conceitos. Área física fica em `locationDescription`, não como grupo obrigatório.
- Uma central pode ser membro de um grupo sem exigir que todos os dispositivos tenham grupo. Um hidrante pode ser cadastrado como componente individual; eventual agrupamento de ponto, abrigo e itens internos é extensão da família e não muda a identidade canônica.

### Ordens, itens e histórico

- `ServiceOrder` é o cabeçalho da visita/trabalho, com cliente, agendamento, técnico, observações gerais e status. `ServiceOrderItem` liga o cabeçalho a um `EquipmentId`, com atividade/tipo de serviço, status e resultado próprios. Cada conclusão/observação é atribuída ao equipamento, nunca apenas ao cabeçalho.
- Resultado por item contém no mínimo `observedAt/completedAt`, responsável opcional, resultado/estado observado, achados/notas e próxima data opcional. Extensões de família carregam medições/campos técnicos; anexos podem ser vinculados ao item. Guardar eventos concluídos como histórico imutável; correção posterior deve criar registro de auditoria ou nova observação, não sobrescrever evento passado.
- Uma OS pode incluir múltiplos equipamentos; um mesmo equipamento pode aparecer em visitas/OS distintas e terá linha do tempo própria. Item não testado, indisponível e falha devem ser resultados distintos de aprovado. Não inferir conformidade legal pela ausência de achados.
- Não criar um segundo registro de resultado em paralelo ao item de OS para os serviços deste escopo. Se surgir inspeção independente de OS, reavaliar com Planner/Designer a introdução de `EquipmentServiceRecord` e vinculação opcional ao item, evitando duplicar a mesma observação.
- Proposta de fluxo: iniciar item ao abrir OS; registrar conclusão por item; cabeçalho só fica concluído quando todos os itens estiverem concluídos. A operação em lote exige uma disposição por equipamento. Cancelamento de item e estados detalhados de oficina não estão especificados; manter fora do primeiro contrato ou pedir decisão antes de adicioná-los.

### Compatibilidade REST

- A API nova deve ser aditiva. `POST /api/service-orders` aceita `items: [{equipmentId, activityType}]`; pode também aceitar o antigo `extinguisherId` como forma legada de um único item, normalizando para a mesma aplicação/porta e persistência. Validar que equipamento pertence ao `customerId` do cabeçalho e que família é válida.
- Listagem/detalhe retornam `items[]` com identidade e resultado por item. Preservar `extinguisherId`, `type` e `result` legados como campos de compatibilidade quando a OS contém exatamente um item de extintor; não usar esses campos como segunda fonte de verdade. Para OS multi-item, a aplicação antiga precisa ignorar os campos legados nulos e usar a coleção.
- Manter `POST /api/service-orders/{id}/complete` para completar uma OS legada de item único, mapeando `result` ao item correspondente. Adicionar rota por item, por exemplo `POST /api/service-orders/{orderId}/items/{itemId}/complete`; rejeitar conclusão geral ambígua de OS multi-item com 409 e mensagem indicando conclusão individual.
- A camada REST traduz DTO para porta de entrada. Casos de uso coordenam cliente, equipamento e OS. Portas de saída segregadas (`EquipmentStore`, `ServiceOrderStore`/item store), adaptadores JPA implementam persistência; tipos de Spring/JPA não atravessam o domínio/aplicação.

### Migração e recuperação

- Não executar migração/desenho de tabelas diretamente por `ddl-auto=update`. Adotar migração versionada (Flyway ou mecanismo equivalente) como tarefa própria antes da alteração de schema.
- Fazer backup do arquivo H2 antes da primeira migração; criar `equipment` e relações de extensão/itens de OS de forma aditiva, copiar identidades atuais de extintor preservando referência estável e cliente/local/status, e copiar cada OS legada para uma linha de item com tipo/resultado/datas existentes. Validar contagens, FKs, e amostras antes de liberar escrita pelo novo modelo.
- Manter colunas/entidades legadas durante transição. O identificador interno comum deve mapear de forma determinística para cada ID de extintor existente; não recriar extintores nem alterar os IDs aceitos pelas rotas antigas. Depois de rollout e verificação, remover duplicação só em migração separada e reversível.
- Como DDL do H2 pode comprometer rollback transacional, plano de recuperação primário é restaurar o backup validado. Migração inclui checagens pré-condição/pós-condição e não apaga tabela/linha antiga na fase inicial.

## Ownership para trabalho paralelo

- **Builder do núcleo:** novo pacote backend `equipment` (domínio, aplicação/portas, adapters REST/JPA próprios), migração, integração de `service-orders` e contrato de DTO comum; API/porta canônica e `frontend/src/shared` de tipos/serialização e seleção de equipamento. Não refatora auth, clientes, vendas ou marca.
- **Builders de família:** módulos backend próprios sob `equipment/<family>` e temas frontend próprios sob `frontend/src/themes/<family>`; não editam o núcleo, `ExtinguisherJpaEntity`, controller/API comum, migrações comuns ou `shared`. Para backend só começar após a porta/contrato do núcleo estar disponível; UI pode avançar contra o contrato de DTO documentado em arquivos de tema, com integração posterior.
- **Extintores:** manter `themes/extinguishers` e pacote existente durante compatibilidade. Mudanças à API/JPA atuais pertencem ao Builder do núcleo; não fazer refactor em massa simultâneo com novos módulos.
- Fixer separado para cada Builder, com build/teste backend e frontend relevantes e revisão de migração/compatibilidade. Integrar cada tarefa depois do seu Fixer; sem escrita paralela nos arquivos compartilhados.

## UX comum e extensão

- Base compartilhada: seletor de cliente, pesquisa/filtros, identificação e status comum, seletor de equipamento em OS, timeline por item e resumo da visita. Tema de família controla campos técnicos, agrupamento pertinente e apresentação dos resultados de inspeção/ensaio.
- Alarmes e iluminação confirmaram a necessidade de agrupamento opcional e resultado próprio por componente; hidrantes/mangueiras/válvulas precisam de identificação e registros próprios. Não forçar campos exclusivos de uma família em outra.

## Limites regulatórios

Não há UF inicial definida. Não adicionar prazos, checklist ou badge de conformidade nacional. Campos de próxima data permanecem opcionais e as futuras regras/presets devem guardar jurisdição, órgão, referência, edição/versão, escopo e origem. As referências estaduais e oficiais já reunidas em `plan.md`, `TASK-23DEDB0E/design-review.md` e `TASK-66287EFA/spec.md` sustentam somente a necessidade de configuração por jurisdição/escopo; acesso atual às normas ABNT não foi confirmado.

## Decisões pendentes antes da execução de famílias

1. Planner precisa nomear a semântica de ativo inativo/retirado e validar se cliente/status inativo impede nova OS. Não bloqueia o modelo-base se o núcleo mantiver campo de status e nenhuma regra de operação nova.
2. Não há decisão necessária agora sobre múltiplos endereços/unidades: começar com descrição de localização por equipamento e reabrir se cliente precisar de cadastro de locais reutilizáveis.
3. Campos técnicos e tipos de atividades por família ficam nos SDDs delas; não armazenar novos valores regulatórios por padrão.

## Fontes

Fontes oficiais e limites de aplicação por jurisdição registrados em `TASK-D9E0945D/plan.md`, `TASK-23DEDB0E/design-review.md` e `TASK-66287EFA/spec.md`, consultados em 2026-12-26. Não foi necessária nova pesquisa: este checkpoint trata da arquitetura baseada no código local; as fontes citadas não definem contrato de software.
