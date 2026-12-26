# Specification

## Solicitação original
Adicionar validação e máscara no frontend para telefone, e-mail e CNPJ dos clientes e demais campos pertinentes. Inventariar campos existentes, definir normalização/armazenamento canônico versus string formatada, responsabilidades frontend/backend e cobertura de testes; não inventar regras de produto.

## Requisitos confirmados

- Escopo inicial: campos de contato e identificação de clientes, os únicos encontrados no domínio atual: `Customer.document` (CNPJ), `phone` (telefone) e `email`.
- Frontend oferece máscara de edição e formatação para leitura; backend valida e normaliza também requisições diretas à API.
- Brasil/pt-BR; telefone brasileiro com DDD e número local de 8 ou 9 dígitos.
- Telefone e CNPJ serão armazenados em forma canônica sem máscara; e-mail será trimado e normalizado para minúsculas. O Designer detalha contrato e limites.
- CNPJ deve aceitar o formato nacional atual, incluindo o formato alfanumérico para novos registros; não tratar CNPJ como somente dígitos.
- Campos continuam opcionais como no modelo atual; validar formato apenas quando preenchidos. Não criar novas regras de unicidade ou obrigatoriedade.

## Dúvidas e hipóteses

- Aplicar a validação oficial de dígitos verificadores de CNPJ alfanumérico; não criar algoritmo próprio. Receita Federal informa geração do primeiro CNPJ alfanumérico em 31/07/2026; sistemas devem aceitar letras e números. Referência: https://www.gov.br/fazenda/pt-br/assuntos/noticias/2026/julho/receita-federal-gera-o-primeiro-cnpj-em-formato-alfanumerico.
- Telefone internacional fica fora do MVP após confirmação de Brasil como contexto.
