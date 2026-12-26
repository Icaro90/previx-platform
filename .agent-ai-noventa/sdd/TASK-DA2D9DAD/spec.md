# Specification — editar e desabilitar clientes

## Solicitação

Adicionar ações para editar e desabilitar um cliente na carteira comercial. Os clientes desabilitados permanecem visíveis, identificados como inativos; a tela oferece filtro entre ativos e inativos; e é possível reativar.

## Requisitos confirmados pelo usuário

- Editar os dados de um cliente existente.
- Desabilitar sem apagar o cliente nem seu histórico.
- Cliente inativo continua na listagem com indicação visual de inativo.
- Oferecer filtro Ativos/Inativos.
- Permitir reativação.
- Cliente inativo não pode ser usado para iniciar novas operações vinculadas: venda, cadastro de extintor ou ordem de serviço. A regra foi revisada pelo Designer.

## Contrato fechado pelo Designer

- Cliente expõe `active: boolean`; registros existentes e novos clientes começam ativos.
- `GET /api/customers` retorna todos com o booleano. `PUT /api/customers/{id}` altera apenas os dados cadastrais e preserva `active`.
- Transição de estado em `PATCH /api/customers/{id}/status` com `{ "active": true|false }`.
- Novos fluxos de venda/extintor/OS aceitam somente clientes ativos. É permitido concluir OS aberta antes da inativação e editar extintor mantendo o vínculo ao mesmo cliente inativo; não se pode iniciar novo vínculo nem reatribuir para cliente inativo.
- Frontend lista Todos/Ativos/Inativos, mostra estado por linha e oferece Editar, Desabilitar (com confirmação) e Reativar. Edição de cadastro não muda estado. Selectores de criação exibem só ativos.
- Dados históricos permanecem consultáveis; o dashboard “Clientes ativos” deve contar apenas ativos.

## Fatos observados

- `Customer` não tem estado ativo/inativo.
- REST já expõe `GET/POST/PUT/DELETE /api/customers`; `PUT` atualiza dados do cliente.
- A UI lista clientes e cadastra em `CustomerModal`, sem ação de editar ou filtro de estado.
- O backend tem exclusão física bloqueada quando há extintores ou vendas vinculados; OS referenciam extintor e cliente.
- Selectores e fluxos de extintor, venda e OS devem bloquear novos vínculos com cliente inativo, mantendo registros já existentes legíveis.

## Critérios de aceitação

1. A tela permite editar os campos de um cliente e salva por meio do contrato REST de atualização existente, com validações e máscara atuais preservadas.
2. Ações de desabilitar, reativar e filtro Ativos/Inativos funcionam e o estado do cliente é persistido.
3. Inativar não apaga dados nem vínculos históricos. Cliente inativo não é aceito para criar venda, extintor ou OS; é permitido concluir OS já aberta e atualizar dados de extintor mantendo seu vínculo histórico.
4. Histórico, dados existentes e associações continuam consultáveis.
5. Testes backend cobrem transições de estado e bloqueio de novas operações; testes frontend cobrem editar, filtro e ação de estado.
6. Fixer revisa separadamente cada entrega Builder e valida os comandos pertinentes antes de aprovação.

## Fora de escopo

- Excluir cliente pela UI/API, limpar ou migrar vínculos, bloquear leitura de histórico, remover registros anteriores, ou introduzir regras de autorização por papel.
- Alterar o conteúdo de vendas, extintores ou OS históricos.

## Questões e hipóteses

- Resposta do usuário: inativos devem continuar visíveis, ter filtro Ativos/Inativos e permitir reativação.
- Designer revisou a regra e confirmou consistência, com a distinção entre iniciar nova relação e continuar/editar relação histórica existente.
