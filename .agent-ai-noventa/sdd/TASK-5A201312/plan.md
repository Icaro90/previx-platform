# Plano do MVP full-stack

## Escopo priorizado

1. Cadastrar clientes empresariais e contatos.
2. Cadastrar extintores por cliente, com número de série, tipo, capacidade, localização e datas de inspeção/recarga.
3. Criar e concluir ordens de inspeção, manutenção e recarga, guardando técnico, observações, resultado e histórico do equipamento.
4. Exibir painel com volume de clientes/equipamentos, ordens abertas e vencimentos atrasados ou próximos.
5. Registrar vendas básicas de extintores para clientes, com tipo, quantidade, valor unitário e data.

## Hipóteses e limites

- MVP para uma empresa prestadora por instalação, sem login, multi-tenant ou portal de cliente.
- Interface em português, HTML/CSS/JavaScript servido pelo Spring; não adicionar segundo toolchain de frontend.
- H2 em arquivo local para persistir os dados de desenvolvimento.
- Não declarar conformidade ou calcular prazos legais/ABNT/INMETRO sem regras fornecidas pelo usuário.
- Sem emissão fiscal, estoque avançado, cobrança ou roteirização no MVP.

## Arquitetura e trabalho paralelo

- Backend hexagonal em `backend/src/main/java/.../extinguisher/`: domínio sem dependências de Spring/JPA; portas de entrada/saída; casos de uso na aplicação; adaptador REST inbound; adaptador JPA outbound.
- Frontend React em `frontend/src/themes/`, separado por tema (`dashboard`, `customers`, `extinguishers`, `service-orders`, `sales`) e com módulos comuns isolados.
- O frontend consome o contrato em `api-contract.md`.
- Integração do build/configuração e revisão ficam com o coordenador para evitar conflito.

## Critérios de aceite

- Iniciar aplicação e abrir painel sem serviço externo.
- Cadastrar clientes e extintores e visualizar dados persistidos após reinício.
- Abrir e concluir uma OS de serviço, mantendo o resultado no histórico do extintor.
- Registrar venda simples.
- Painel sinaliza ordens abertas e datas atrasadas/próximas.
- UI usa a API real e apresenta estados vazios e erros de validação.

## Perguntas adiadas

- Checklist oficial e regras de prazo regulatório.
- Multiempresa/SaaS, usuários e permissões.
- Estoque e fluxo de orçamento/faturamento.
