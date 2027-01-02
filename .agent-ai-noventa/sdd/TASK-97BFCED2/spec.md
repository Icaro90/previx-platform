# Specification — Consistência de botões

## Problema

O sistema mistura CTAs de cadastro laranja com botões de rótulo e aparência diferentes, textos de modal que repetem o recurso (por exemplo, “Salvar equipamento”) e um botão Sair sem a cor pedida. Estilos globais e CSS específico de tema podem alterar ou sobrescrever variantes.

## Objetivo

Auditar todas as telas e aplicar um padrão previsível aos botões primários, sem alterar o que as ações fazem. A cor laranja identifica a ação primária; ações de apoio preservam hierarquia neutra.

## Requisitos confirmados

1. Toda entrada principal de criar/cadastrar em página, cabeçalho ou estado vazio usa o padrão de CTA primária: ícone `+`, rótulo curto `Novo`, preenchimento laranja e mesmo tamanho/estados do componente compartilhado.
2. Em modais de formulário para criar, editar ou salvar resultado, a ação primária usa `Salvar`; enquanto processa, usa `Salvando…`. O texto não repete equipamento/cliente/venda/ordem.
3. O botão global `Sair` usa a cor laranja da marca, mantendo rótulo `Sair` e comportamento atual.
4. Cancelar, filtros, links, navegação, ordenação, histórico, ações por linha e demais controles secundários ficam neutros/contornados/textuais de acordo com sua função; não recebem o tratamento laranja de CTA primária.
5. Confirmações de uma ação não-formulário mantêm verbo explícito e contextual (por exemplo, `Desabilitar`, `Confirmar etapa`, `Imprimir`); não devem ser rotuladas `Salvar` se isso tornar o resultado ambíguo. Ações destrutivas mantêm affordance destrutiva.
6. Aplicar o padrão em todas as telas, modais, estados vazios, ações de toolbar e breakpoints desktop/mobile. Corrigir regras locais que sobrescrevam a variante compartilhada.
7. Não alterar rotas, permissões, payloads, validação, disponibilidade ou resultado das ações.
8. As três ações rápidas de criação do Dashboard seguem uma apresentação unificada com acento laranja e ícone `+`; manter nomes curtos que distinguem destino (`Novo cliente`, `Novo extintor`, `Nova venda`) porque ali coexistem três recursos. Preservar o layout em cards e seus handlers.

## Critérios de aceite

- Cada CTA de criar/cadastrar em página e estado vazio tem ícone `+`, rótulo `Novo` e estilo primário laranja, sem nome do recurso duplicado.
- Cada submit de modal que salva formulário tem rótulo `Salvar` e estado ocupado `Salvando…`; foco, `disabled` e feedback permanecem corretos.
- `Sair` é laranja e mantém o mesmo logout, localização e acessibilidade.
- `Cancelar`, filtros, links, ações de linha, ordenação, paginação, importação, imprimir/fechar e controles de workflow não passam a parecer CTAs de criação; contrastes/variantes e estados seguem o padrão compartilhado.
- As regras funcionam em login, navegação, páginas de clientes, dashboard, equipamentos por família/extintores, carteira de vencimentos, OS, vendas, importação, modais e estados vazios em desktop e viewport estreita.
- Exceções de CSS por tema não conseguem trocar a variante primária/secundária em hover, foco, active e disabled; o foco visível continua perceptível.
- Botões desabilitados não recebem estados de hover que pareçam interativos.
- Revisão confirma que nenhum handler, rota, role, payload ou texto de resultado não relacionado foi alterado.

## Mapa de telas/arquivos para auditoria

- **Base:** `frontend/src/shared/ui/Primitives.jsx`, `frontend/src/shared/ui/styles.css`, `frontend/src/shared/ui/TableControls.jsx`, `frontend/src/app/App.jsx` (logout e navegação).
- **Autenticação e dashboard:** `frontend/src/themes/auth/Login.jsx`, `frontend/src/themes/dashboard/Dashboard.jsx`.
- **Clientes e equipamentos:** `frontend/src/themes/customers/Customers.jsx`, `CustomerModal.jsx`; `frontend/src/themes/equipment/EquipmentCreateModal.jsx`; `frontend/src/themes/extinguishers/Extinguishers.jsx`, `ExtinguisherModal.jsx`; `frontend/src/themes/fire-safety/FamilyEquipmentPage.jsx`; `frontend/src/themes/hydrants/HydrantFamilyPanel.jsx`.
- **Vencimentos e comercial:** `frontend/src/themes/due-portfolio/DuePortfolio.jsx`, `frontend/src/themes/sales/Sales.jsx`, `SaleModal.jsx`.
- **OS e utilidades:** `frontend/src/themes/service-orders/ServiceOrders.jsx`, `OrderModal.jsx`, `CompleteOrderModal.jsx`, `WorkflowTransitionModal.jsx`, `OrderReceipt.jsx`, `ServiceOrderEvidencePanel.jsx`; `frontend/src/themes/imports/ImportData.jsx`.
- Examinar CSS dos temas por seletores `.button`, `button`, variantes, `logout-button`, `row-action` e `subtle-link`; evitar tratar indiscriminadamente elementos de filtro/linha como primários.

## Pesquisa que sustenta a hierarquia

- GOV.UK orienta uma ação primária clara, com secundárias menos prominentes; texto deve explicar resultado e ações destrutivas precisam de indicação textual/confirmatória: https://design-system.service.gov.uk/components/button/ (acesso em 2027-01-02).
- NICE recomenda rótulos claros e níveis distintos para ação primária e secundária: https://design-system.nice.org.uk/foundations/buttons/ (acesso em 2027-01-02).
- Material Design descreve texto de botão como descrição da ação e admite ícone como reforço: https://github.com/material-components/material-web/blob/main/docs/components/button.md (acesso em 2027-01-02).

## Dúvidas e hipóteses

- Nenhuma decisão humana material pendente. Interpretação acordada: laranja para primários de cadastro/formulário e botão Sair; variantes secundárias neutras para Cancelar, filtros, links e ações de linha. Submit de transições/desabilitação conserva rótulo explícito pela ação executada.
