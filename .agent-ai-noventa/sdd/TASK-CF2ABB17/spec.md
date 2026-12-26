# Segurança da aplicação — validação e erros seguros

## Escopo
Confirmar e corrigir entrada REST insuficientemente validada, coleções/maps sem limite e erros que possam revelar dados internos. Preservar payloads válidos e contratos. Sem alterações de regras de negócio; não tocar JWT, CORS, security headers ou rate-limit nesta execução.

## Evidências preliminares
- Controllers aplicam `@Valid` ao body dos requests.
- `ApiDtos.ServiceOrderRequest.items` não declara `@Valid` no tipo de elemento nem `@Size`; `ServiceOrderItemRequest` tem constraints que podem não ser aplicadas em nested list sem cascade. Isso é finding de cobertura a reproduzir via Validator/HTTP antes de classificar.
- `EquipmentGroupRequest.equipmentIds` e `EquipmentGroupMembersRequest.equipmentIds` têm validação de elementos mas não tamanho máximo. `ServiceOrderRequest.items` e `EquipmentRequest.details` são coleções/maps sem limite explícito.
- `ApiExceptionHandler` faz mensagens genéricas para unreadable body/persistence, mas não há handler catch-all observado; resposta do framework para erro não esperado depende de configuração Boot/profile. Não afirmar vazamento sem response test.
- Request DTOs são records allowlist, porém campos de propriedade e quantidade precisam ser verificáveis. `details` usa schema typed por família e rejeita keys desconhecidas; manter este contrato.
- Não achei upload endpoint nem uso de JSON polymorphism nas rotas inspecionadas.

## Ameaças
Mass assignment/Bean Validation bypass em objetos aninhados; CPU/memory/DB work amplificado por coleções/maps/strings grandes; leaks de exception/SQL/stack/PII em HTTP errors.

## Acceptance criteria
1. Teste negativo reproduz que campo inválido de `ServiceOrderItemRequest` dentro de `ServiceOrderRequest.items` hoje chega ao controller? Se for reproduzido, corrigir cascade (`@Valid`) e rejeitar entrada inválida antes de executar use case.
2. Arrays/lists/maps têm limites positivos e razoáveis por request. Valores aceitos são preservados; input acima de bounds dá 400 controlado antes de DB/stream allocation grande. Designer revisa os valores; pedir produto somente se limite cortaria operação normal conhecida.
3. Nulidade/tamanho/formato em cada `ApiDtos` é coberto por testes HTTP e/ou Validator, inclusive nested fields, group members, details, decimal/date, deserialization enums.
4. Malformed, oversized, domain and unexpected exceptions do not return stack, class name, SQL, datasource credentials, JWT/reset tokens or excess PII; status/message contract existing for expected errors stays intact.
5. Não alterar security/authentication/controller business policy; schema de equipment family details remains allowlist. Sem catch-all que silencie defeitos sem logging seguro.
6. Fixer valida em independente: negativos e válidos, limite exato/mais um, nenhum side effect de payload rejeitado, HTTP response body privacy and tests with observable XML.

## Bound proposals (Designer to confirm)
- Propor máximo 500 `items` por OS e 1000 `equipmentIds` por grupo/replace; máximo 32 keys em `details`; manter atuais `@Size` fields. Request body geral precisa de bound se facilmente configurável sem limitar JSON permitido válido.
- Não devolver field values/received data em validation messages. Preferir nome de propriedade e mensagem de regra, sem PII.

## Ownership
- Builder: `ApiDtos.java`, `ApiExceptionHandler.java` e tests dedicated `ApiInputValidationSecurityTests.java`/extensão de `ApiDtosValidationTest.java`, só. Não tocar SecurityConfiguration/filter/JWT.
- Fixer independente e report próprio.
