# Plan

## Estado

Planner concluiu a análise e o Designer aprovou o checkpoint. Builder backend e frontend podem iniciar em paralelo com o contrato em `design-review.md`; cada entrega terá Fixer independente.

## Fluxo atual

- Backend: `Customer` no domínio; persistência `customers`; `CustomerStore`; `MvpApplicationService`; REST `ExtinguisherApiController` com GET/POST/PUT/DELETE; há operações de criar venda/extintor/OS.
- Frontend: `themes/customers/Customers.jsx` lista e abre `CustomerModal.jsx` apenas para criação. Os formulários de vendas, extintores e OS usam clientes carregados no estado global do app.
- Compatibilidade: projeto usa H2 local e Hibernate schema update; verificar alteração de entidade sem quebrar dados existentes.

## Decisões de escopo

- Adicionar estado ativo/inativo persistido ao cliente; preservar histórico.
- Manter inativos visíveis na tela de clientes, marcar o estado e oferecer filtro Todos/Ativos/Inativos.
- Permitir ativação e reativação.
- Bloquear novos vínculos em extintores, vendas e OS; preservar leitura histórica. Permitir concluir OS já aberta após inativação e editar extintor mantendo o mesmo cliente inativo; bloquear reatribuição para ele.
- Contrato: `active` boolean em `Customer`/`CustomerView`; `PATCH /api/customers/{id}/status` com `{active}` muda estado; `PUT /api/customers/{id}` edita os dados e preserva estado.
- Cliente inativo pode ter seus dados editados sem reativação implícita. Novos formulários/seletores mostram somente ativos. O dashboard “Clientes ativos” conta só ativos.
- A UI oferece filtro Todos/Ativos/Inativos, indicador, Editar, Desabilitar com confirmação e Reativar.

## Decomposição proposta

- Builder backend: estado persistente, operações de alterar estado, regras de bloqueio de novos vínculos, compatibilidade e testes. Escopo `backend/`.
- Builder frontend: edição no modal existente, ação desabilitar/reativar, filtro e indicação de inativo. Escopo `frontend/`.
- Fixer: revisão independente de cada Builder, com relatório/testes por entrega.

## Coordenação

Os dois Builders podem trabalhar em paralelo: backend possui `backend/`; frontend possui `frontend/`. Frontend consome o contrato fechado pelo Designer e avisa Planner/Designer se encontrar incompatibilidade. Inatividade em H2 existente deve migrar registros antigos para `active=true`. Cada entrega permanece em `review` até sua revisão Fixer; iniciar cada Fixer assim que sua própria entrega chegar a review, sem aguardar a outra trilha.
