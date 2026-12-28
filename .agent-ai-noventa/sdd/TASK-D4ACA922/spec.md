# Specification

## Solicitação original
Avaliar se a tela Equipamentos deveria ser a entrada única de cadastro dos tipos de equipamento, exibindo campos específicos após selecionar o tipo, dado que hoje existem telas separadas e a tela Equipamentos direciona para Extintores. Explicar o intuito da tela atual, recomendar uma organização e apontar impacto/decisões. Sem implementação nesta etapa.

## Evidências no repositório
- `frontend/src/app/App.jsx` apresenta Extintores, Equipamentos, Hidrantes e mangueiras, Alarmes de incêndio e Iluminação de emergência como páginas separadas.
- `frontend/src/themes/equipment/Equipment.jsx` é uma carteira agregada: busca e pagina dados de `/api/equipment/page`, filtra família/cliente/situação e permite agrupar itens por sistema, circuito ou fonte. A chamada principal e o estado vazio oferecem apenas “Cadastrar extintor”, navegando para a página Extintores. Portanto, a tela já tem papel transversal de consulta e agrupamento, mas o CTA não acompanha essa abrangência.
- `frontend/src/themes/extinguishers/Extinguishers.jsx` tem tabela operacional de extintores com datas de inspeção e recarga, histórico e formulário próprio. `ExtinguisherModal.jsx` grava por `/api/extinguishers` com campos próprios (número de série, tipo, capacidade, fabricante e prazos).
- Hidrantes/mangueiras/válvulas usam formulário de ficha com seleção de família em `HydrantFamilyPanel.jsx`; alarmes e iluminação usam listagens especializadas em `FamilyEquipmentPage.jsx` e, no estado observado, não expõem a mesma ação de cadastro.
- O backend também possui registro comum em `/api/equipment`, `EquipmentFamily`, `EquipmentRequest` (inclui `family` e `details`) e `EquipmentFamilyExtensionPort`. Há capacidades de criação/edição genéricas e extensões de detalhes por família.
- O frontend mantém coleções separadas `data.equipment` e `data.extinguishers`; a leitura local não prova se todo dado legado de extintor já está representado no registro comum nem se as rotas são intercambiáveis. Não presumir migração ou identidade de IDs.

## Requisitos para a avaliação
1. Explicar que Equipamentos é hoje a carteira transversal de inventário e agrupamento, e identificar a inconsistência do CTA que só oferece extintores.
2. Avaliar uma entrada única de cadastro que selecione família/tipo e apresente campos comuns e específicos, sem perder validação nem ficha técnica por família.
3. Distinguir cadastro central de páginas operacionais especializadas (prazos, histórico, serviço/OS) e recomendar a navegação entre elas.
4. Mapear compatibilidade entre o fluxo legado de Extintores e o registro comum, sem assumir que a migração de dados já está resolvida.
5. Documentar a recomendação, limites da evidência e os pontos que o Designer deve validar antes de qualquer Builder.

## Recomendação do Planner
Usar Equipamentos como entrada única de cadastro e inventário de todos os tipos: trocar a ação por “Novo equipamento”, selecionar família antes de abrir/renderizar os campos e manter a lista com filtros e agrupamentos. Preservar as páginas por família como visões operacionais especializadas para prazos, histórico e serviços; elas devem direcionar ao cadastro central com a família pré-selecionada, em vez de manter formulários concorrentes. Para extintores, manter compatibilidade com `/api/extinguishers` até que a relação/migração com `/api/equipment` seja demonstrada e coberta; não fazer migração automática como parte de uma mudança de UI.

## Critérios de aceite para uma futura implementação
- Um CTA de cadastro acessível na carteira Equipamentos permite escolher todas as famílias suportadas e mostra campos comuns e específicos apropriados.
- Cadastros de cada família persistem no contrato previsto e reaparecem na carteira e na respectiva visão especializada, sem duplicação de registros.
- Páginas especializadas preservam seus fluxos de consulta, prazo, histórico e abertura de OS.
- O fluxo de extintores mantém dados existentes e compatibilidade; qualquer migração ou equivalência de IDs tem mapeamento, estratégia reversível e validação explícitos.
- Formulários preservam regras de validação, estados de erro/sucesso e acessibilidade dos modais compartilhados.

## Dúvidas e hipóteses
- Não há evidência suficiente nesta análise para afirmar que `/api/extinguishers` e `/api/equipment` compartilham a mesma entidade, dados ou IDs. Confirmar isso no desenho técnico e nos testes antes de unificar persistência.
- A recomendação preserva páginas especializadas como superfícies operacionais. Se a intenção do produto for removê-las completamente, isso altera navegação e funcionalidades de prazos/serviços e requer decisão de produto separada.
- Pesquisa externa não é necessária: a decisão observada depende da estrutura e dos contratos locais do repositório.
