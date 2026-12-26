# Segurança da aplicação — autorização API (P0)

## Escopo
Mapear autorização HTTP por endpoint/método e role, confirmar riscos BOLA/property-level no modelo single-prestadora e adicionar proteção/testes onde houver falha demonstrável. Preservar contrato de login/JWT, dados existentes e permissões de operação que já fazem parte do produto. Não introduzir multi-tenant nem restringir ações do usuário sem regra aprovada.

## Política observada no código (baseline, a validar por testes)
- `SecurityConfiguration` é stateless; `/api/**` requer bearer JWT. Login, conclusão de primeiro acesso/reset e pedido público de reset são permitidos sem autenticação.
- ADMIN explícito para GET/POST de fila de reset/primeiro acesso e `POST /api/customers`.
- O restante das rotas autenticadas não tem distinção por role na `SecurityConfiguration`; existem ADMIN e USER. A UI mostra gestão de acessos apenas a ADMIN.
- Não há tenant ou vínculo de usuário por cliente: a prestadora opera a carteira completa. Acesso de USER a todos os clientes pode ser comportamento intencional; não chamar isso de BOLA entre tenants.
- Os controllers recebem records dedicados (DTO allowlist). `EquipmentRequest.details` é mapa, mas extensões de família usam tipos que validam chaves permitidas. Confirmar por teste, inclusive rejeição de campos desconhecidos.
- `MvpApplicationService` valida vínculo entre cliente e equipamento ao abrir OS e ao montar grupos. Confirmar testes HTTP negativos e resposta sem dados sensíveis.

## Findings atuais
1. Observado: autorização por role está concentrada em poucos matchers explícitos; a cobertura existente testa ADMIN em `POST /api/customers` e endpoints administrativos de reset, mas não oferece matriz de todas as rotas por papel.
2. Observado: não há isolamento multi-tenant ou ownership por usuário; portanto IDOR entre prestadoras não é aplicável ao produto descrito. IDs continuam sujeitos a validação de associação entre cliente/equipamento.
3. Observado: há DTOs por endpoint e validação de chaves nas extensões de equipamento; validar a allowlist por testes HTTP/integration antes de concluir.
4. Hipótese a testar: retornos de erro para IDs e vínculos inválidos podem revelar existência de registros; conferir status/body sem exigir uniformidade 403/404 se não houver vazamento de dados.

## Critérios de aceite
- Registrar tabela endpoint × método × role × resultado, incluindo ausência de token, USER e ADMIN para auth, clientes, extintores/equipamentos, OS, vendas, dashboard e usuários/reset.
- ADMIN autorizado nas operações administrativas que já existem; USER continua negado onde a regra atual diz ADMIN; operações comerciais autenticadas mantêm o contrato existente salvo evidência de bug e decisão aprovada.
- Verificar chamadas com associações cruzadas cliente/equipamento/grupo/OS: rejeição segura e sem persistência parcial; testar read/update por IDs válidos e inexistentes.
- Confirmar via testes que DTOs recusam ou ignoram campos de privilégio/ownership não declarados e que cada família rejeita keys de detalhes fora da allowlist.
- Testes HTTP de não autenticado, USER e ADMIN para recursos principais; erros não retornam stack, SQL, segredo ou registros de outro cliente da associação pedida.
- Preservar payload/status de login JWT. Toda alteração de produção precisa de evidência reproduzível e teste regressivo.

## Limite de produto
Se testes mostrarem que a política desejada deve ser ADMIN-only para editar/desativar/excluir clientes, equipamentos, ordens ou vendas, pausar essa alteração e pedir decisão do usuário. A decisão anterior restringiu criação de clientes ao ADMIN, mas não definiu todas as demais mutações.

## Ownership do Builder
- Preferência: testes em `backend/src/test/java/.../adapter/in/rest/`; tocar `SecurityConfiguration.java`, controllers ou application service somente se teste comprovar uma falha cuja correção preserve a política acima.
- Sem escrita em frontend, domínio/persistência ou scripts nesta trilha.
- Fixer independente deve revisar matriz, contratos HTTP, testes, impacto de permissões e qualquer código tocado.
