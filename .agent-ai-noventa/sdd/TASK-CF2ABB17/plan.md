# Plano — segurança de DTOs e erros

## Requisitos/gate
Reusar backlog aprovado em TASK-F3AA7F14 para mass-assignment/error handling. Fazer narrow Designer review antes de Builder sobre bounds e correção de nested bean-validation. Rate-limit TASK-1EEA81E9 usa config/filter/security files; este ownership fica em `ApiDtos`, REST exception advice e dedicated tests, sem overlap.

## Sequência
1. Reproduzir com Bean Validation/MockMvc a falta de cascade de `ServiceOrderRequest.items` e unknown/out-of-bound values.
2. Definir com Designer limites para nested request lists/details. Não hardcode arbitrary limits sem documentar tradeoff; values devem preservar operações válidas.
3. Add cascade/size constraints and targeted tests; preserve API response shape for normal/expected errors. Add safe generic 500 only if code-level error proves response leak; no broad catch-all silently suppressing details/logging.
4. Inspect Spring Boot error response for unknown exception and status with test only (no exception details); validate current application properties and default behavior.
5. Fixer independently exercises boundary cases and reruns focused tests; if runner produces no results, leave evidence-blocked/no verdict.

## Ownership
Builder owns `ApiDtos.java`, `ApiExceptionHandler.java` and one dedicated test class/DTO test; no security filter/JWT files, no application/domain service or schema edits unless a proven gap forces new architecture review.

## Risks
Request body/collection limits can break valid batch imports; no import feature/inventory size documented. Error handler catch-all can hide debugging signals; sanitize only responses, ensure safe server-side diagnosis if needed. Keep validation messages away from submitted values.
