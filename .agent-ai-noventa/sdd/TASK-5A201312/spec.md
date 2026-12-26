# Especificação do MVP

## Solicitação

MVP de gestão de extintores para empresas que comercializam, inspecionam, realizam manutenção e recarga. O usuário confirmou frontend e backend. O produto é centrado na prestadora de serviços, não nos estabelecimentos que possuem os equipamentos.

## Usuários e objetivo

Equipe comercial e operacional de uma empresa prestadora precisa cadastrar clientes e equipamentos, organizar serviços, consultar histórico, registrar vendas e acompanhar vencimentos.

## Requisitos

- Interface web em português, servida pelo Spring Boot, e API REST JSON same-origin.
- Cadastro de clientes empresariais e contatos.
- Cadastro e consulta de extintores vinculados a clientes, com identificação, localização e datas de serviço.
- Ordens de inspeção, manutenção e recarga com responsável, agenda, observações, resultado e conclusão.
- Histórico de serviços por equipamento.
- Registro simples de vendas de extintores.
- Dashboard de ordens abertas e equipamentos com serviço atrasado ou próximo.
- Persistência local H2 em arquivo para o MVP.

## Critérios de aceite

- Equipe acessa o painel sem dependência de serviço externo.
- Clientes e extintores cadastrados aparecem em listas e permanecem salvos após reinício.
- Operador abre e conclui uma OS e consulta o evento no histórico do equipamento.
- Operador registra e consulta venda básica.
- Dashboard exibe ordens abertas e vencimentos próximos/atrasados.
- Erros e estados vazios são apresentados na interface.

## Hipóteses e limites

- Uma empresa prestadora por instalação neste MVP; autenticação, multiempresa e portal de cliente ficam fora.
- Venda básica registra cliente, tipo de extintor, quantidade, valor unitário, data e observações; sem emissão fiscal ou estoque avançado.
- Não inferir checklists ou prazos de ABNT/INMETRO. Esses critérios precisam ser fornecidos antes de automatizar conformidade.
- Payloads e rotas estão definidos em `api-contract.md`.
