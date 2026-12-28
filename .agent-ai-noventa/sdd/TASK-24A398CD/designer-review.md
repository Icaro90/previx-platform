# Designer checkpoint — Consulta genérica de equipamentos

## Parecer
**Ajustes necessários; nenhuma decisão humana adicional necessária.** A decisão registrada pelo usuário em T1 resolve a alternativa de produto: remover consulta genérica e consulta/agrupamento transversal; manter cadastro unificado compartilhado; levar a contagem de histórico para telas por tipo.

## Arquitetura e navegação
Hoje, `App.jsx` associa a rota `equipment` ao componente `Equipment`. Os botões “Novo equipamento” em Extintores, Alarmes/Iluminação e Hidrantes navegam para essa rota com `createFamily`; `Equipment.jsx` abre `EquipmentCreateModal` e, depois de salvar, atualiza a carteira. Remover o componente/rota sem re-hospedar o modal quebra o cadastro compartilhado.

Recomendação: mover a responsabilidade de controlar/abrir `EquipmentCreateModal` para um host compartilhado no shell (`App.jsx` ou componente de criação comum), preservando o contrato de família inicial, a chave de pedido, fechamento, refresh de dados e feedback de erro/sucesso. As telas específicas devem solicitar a abertura desse host através de uma ação explícita de criação com a família adequada. `familyForSpecializedCreate` permanece a regra de pré-seleção.

Remover entrada “Equipamentos” da navegação, página de consulta/paginação e agrupamentos transversais de sistemas/circuitos/fontes. Não excluir cadastro canônico, API, detalhes técnicos ou telas específicas. Não há pedido para migrar/remover entidades ou registros de grupos no banco; o escopo aqui é UI/consulta. O Planner deve deixar explícita essa fronteira para evitar uma migração destrutiva implícita.

## Histórico e dependência
A contagem já tem execução própria `TASK-C25AA611`, inicialmente apontada para `Equipment.jsx`. Esse destino deixa de existir por esta decisão. Sequenciar a retirada da página antes do trabalho de badges, ou colocar os badges por família como etapa dependente desta execução; o Planner deve atualizar os dois planos para evitar conflito e requisito órfão. Fontes: extintores usam `GET /api/extinguishers/{id}/history`; alarmes/iluminação usam itens concluídos de `data.orders`; hidrantes recebem mapa de itens concluídos derivado em `App.jsx`. Os badges devem seguir os resultados dos respectivos modais. Sem endpoint adicional identificado.

## Pesquisa
Pesquisa externa desnecessária: escopo e decisão são do usuário e os pontos de integração estão no repositório. Evidência inspecionada: `App.jsx`, `Equipment.jsx`, `equipmentCreateFlow.js`, `Extinguishers.jsx`, `FamilyEquipmentPage.jsx` e `HydrantFamilyPanel.jsx`.

## Liberação
Manter Builder bloqueado até o Planner atualizar spec/plan/tasks com a realocação do modal, remoção somente da consulta/agregação, impacto de navegação e coordenação explícita com `TASK-C25AA611`. A decisão humana já está respondida.
