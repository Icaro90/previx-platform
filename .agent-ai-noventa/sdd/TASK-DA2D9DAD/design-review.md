# Designer checkpoint — edição e estado de clientes

## Resultado

O fluxo é consistente com a regra confirmada pelo usuário, com a distinção abaixo entre iniciar uma nova relação operacional e continuar uma relação histórica já existente. Não encontrei finding que exija alterar a regra do usuário. Checkpoint concluído; Builders podem iniciar usando o contrato desta revisão.

## UX recomendada

- Reutilizar `CustomerModal` em modo de criação/edição. Edição preenche os campos atuais, preserva máscaras/validações de contato e envia o `PUT /api/customers/{id}` existente.
- Listagem de clientes mostra estado ativo/inativo. Incluir um filtro com `Todos`, `Ativos` e `Inativos`; o usuário explicitamente pediu filtrar ativos/inativos e a opção Todos evita ocultar registros ao abrir a tela.
- Ações por linha: `Editar`; `Desabilitar` para ativos; `Reativar` para inativos. Desabilitar pede confirmação e explica que o histórico continua disponível, mas novas operações não poderão ser iniciadas. Exibir feedback após sucesso/erro.
- Editar dados de cliente inativo é permitido. O PUT de dados nunca muda o estado, evitando reativação acidental. Mudança de estado é ação separada.
- Seletores de criação de venda/extintor/OS apresentam somente clientes ativos. Se não houver ativo, informar e oferecer caminho para cadastrar/reativar, sem permitir submit inválido.
- Listas/histórico existentes continuam exibindo seus clientes e equipamentos inativos. Filtragem administrativa de clientes não deve apagar ou filtrar silenciosamente registros de venda/extintor/OS.

## Contrato backend recomendado

- `Customer` e `CustomerView`: adicionar `boolean active`/`active` (JSON boolean). Clientes criados começam ativos.
- `GET /api/customers` segue retornando todos os clientes com `active`; filtro de tela é client-side, sem parâmetro/API extra necessário neste MVP.
- `PUT /api/customers/{id}` atualiza apenas dados de contato/empresa e preserva `active` do registro atual. Não incluir `active` no request de edição comum.
- Nova transição explícita e idempotente: `PATCH /api/customers/{id}/status` com `{ "active": false|true }`, retornando `CustomerView`; ou equivalente se a convenção local não suportar PATCH. Evitar excluir e evitar um campo de estado misturado ao PUT geral.
- Regra no caso de uso/domínio, não só no React: verificar status ao criar venda, extintor ou OS e rejeitar cliente inativo com conflito/invalid operation (HTTP 409 conforme mapeamento existente). Validar novamente mesmo quando a UI filtra opções.
- `updateExtinguisher`: permitir manter a associação que já existe se o cliente atual estiver inativo; rejeitar atribuição/reatribuição a cliente inativo. Comparar o cliente solicitado com o atual, em vez de bloquear qualquer atualização de equipamento histórico.
- `completeServiceOrder`: seguir permitido para OS existente mesmo que o cliente tenha sido inativado; completar uma atividade aberta é continuação do histórico, não nova vinculação.
- Leitura de vendas, extintores, OS, dashboard e histórico permanece disponível.

## Persistência e hexagonal

- Adicionar booleano não nulo `active` em `CustomerJpaEntity`, default true para clientes novos e transição segura das linhas existentes. Com H2/Hibernate, confirmar schema update da coluna para dados antigos; evitar inicializar existentes como inativos.
- Propagar flag no mapper entity↔domain e em `CustomerView`. Manter decisão e validação de negócio no domínio/caso de uso; REST é adaptador de entrada, JPA é adaptador de saída.
- Acrescentar comando de ativação na porta de entrada. Atualização da entidade de persistência precisa preservar/alterar active explicitamente.
- Dashboard hoje rotula `customerCount` como “Clientes ativos”, mas conta todos os registros. Passar a contar clientes ativos, sem alterar extintores/OS/vendas históricos.

## Testes de aceitação adicionais

- Criação ativa por padrão; inativar/reativar; PUT de edição não altera status.
- Criação de venda, extintor e OS rejeita inativo no backend.
- Atualização de equipamento associado ao mesmo cliente inativo pode editar campos; trocar o vínculo para inativo é rejeitado.
- OS previamente aberta pode ser concluída após inativação; consultas de histórico e relações seguem funcionando.
- Migração/fixture antiga sem valor de ativo resulta em ativo.
- Frontend testa prefill/PUT de edição, filtro, indicador, ações de estado, e omissão de inativos nos seletores de criação.

## Comunicação

Planner deve refletir esses detalhes no SDD/task contract antes de iniciar builders. A principal nuance (conclusão de OS já aberta e atualização de extintor histórico) é intencional e não conflita com bloquear novas operações.
