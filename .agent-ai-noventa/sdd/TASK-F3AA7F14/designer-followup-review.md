# Designer follow-up — segurança pendente

Data: 2026-12-26  
Execução: `TASK-F3AA7F14` — continuação do backlog de segurança

## Resultado

**Aprovado para retomada com escopo estreito.** Os controles de API6 e a validação de DTOs já existem no código atual. O que falta nesses recortes é uma execução HTTP/contexto com resultado observável, não uma nova implementação presumida. Para API1/API3, os testes e as associações de domínio existentes não confirmam uma vulnerabilidade de produção; falta encerrar independentemente a revisão dos testes da matriz, sem introduzir autorização por objeto entre prestadoras ou usuários sem regra de negócio definida.

Nenhum finding observado nesta revisão justifica reabrir JWT/reset ou P2 já aprovados. Não há decisão de produto necessária para retomar os testes de código atuais. CORS, CSP, TLS, backup, firewall e gestão de secrets continuam condicionados à topologia de implantação.

## 1. API1/API3 — autorização de objeto/propriedade (P0)

### Observado

- A aplicação segue single-prestadora; `Customer`, equipamentos, grupos e ordens não documentam ownership por usuário autenticado. Os endpoints de negócio permitem operações autenticadas a `USER` conforme o contrato existente. A ausência de `hasRole` para cada rota não é, por si só, evidência de BOLA.
- `ApiAuthorizationMatrixTests` cobre anonimato, divisão atual de rotas `ADMIN`/`USER`, associação cruzada de equipamento com cliente em ordem/grupo e tentativa de mass assignment em `role`, `active` e chaves de detalhes de equipamento.
- O relatório T5 corrige o fixture de cliente ativo. T6 confirmou a correção por inspeção, mas não recebeu XML/veredito porque o worker de testes Windows falhou no attach-pipe.

### Próxima entrega e aceite

- Retomar a revisão independente T6 sobre a correção T5 e obter uma execução real dos testes focados. Não editar produção se a matriz não mostrar falha concreta.
- Registrar uma tabela endpoint × método × `anonymous`/`USER`/`ADMIN`, comparando-a com `SecurityConfiguration` e os controllers, incluindo as rotas `/api/auth`, customer, extinguisher, equipment/group, service-order, sales e dashboard.
- Critérios: todas as rotas são cobertas por uma expectativa explícita; rotas protegidas rejeitam anônimo; endpoints `ADMIN` rejeitam `USER`; operações de `USER` respeitam o contrato existente; associações cliente/equipamento/grupo inválidas são rejeitadas sem persistência parcial; propriedades não expostas pelo DTO não alteram role/status/allowlist. Erros não incluem stack ou detalhes internos.
- Se o teste revelar um acesso indevido entre objetos dentro do modelo real de uma prestadora, abrir finding com endpoint, objeto, ator, impacto e teste reprodutível antes de propor a correção. Se o requisito for separar dados entre prestadoras ou limitar `USER` por cliente, pedir decisão de produto antes de alterar permissões.

**Ownership:** testes REST/API e análise de `SecurityConfiguration`; qualquer mudança de produção fica sob Builder separado depois de finding confirmado. Fixer não deve editar os mesmos arquivos do Builder.

## 2. API6 — rate limiting de login/reset (P1)

### Observado

- `AuthenticationRateLimitFilter`, `LocalRequestRateLimiter` e `RateLimitSettings` estão integrados. O filtro cobre apenas `POST /api/auth/login` e `POST /api/auth/password-reset-requests`, usa `getRemoteAddr()`, mantém limites locais bounded e responde `429` com `Retry-After` e `Cache-Control: no-store`.
- Defaults registrados no SDD: login 10 por 60s; reset 5 por 600s. A exclusão de `X-Forwarded-For` é intencional sem proxy confiável definido.
- Relatórios antigos registram unit tests verdes, mas o teste MockMvc HTTP e `contextLoads` não produziram resultados. T3/T4/T7/T8 continuam sem aprovação final.

### Próxima entrega e aceite

- Não criar um segundo limiter nem mudar defaults/produção. T8 deve revalidar o fixture T7 e a inicialização do contexto; T4 deve concluir a revisão independente de T3.
- Critérios: XML atual para `RateLimitSettingsTest`, `LocalRequestRateLimiterTest`, `AuthenticationRateLimitIntegrationTest` e `DemoTestApplicationTests`; teste HTTP prova 429/`Retry-After`, privacidade da resposta genérica de reset, limite independente por `remoteAddr` e que header encaminhado do cliente não muda a chave.
- Registrar como limitação que um limiter por IP de conexão pode agrupar usuários atrás de proxy/NAT. Não confiar em headers forwarded ou inventar configuração de proxy; avaliar limiter distribuído só se a implantação multi-instância for confirmada.

**Ownership:** T4/T8 atuam apenas como Fixers/revisores; nova mudança de produção só se os testes demonstrarem bug, em entrega separada.

## 3. API4 — validação e respostas de erro (P1)

### Observado

- `ApiDtos` já aplica `@Valid` aninhado a `ServiceOrderRequest.items`, limites aprovados (500 itens, 500 IDs de grupo, 32 chaves de detalhes) e `@Digits(integer=17, fraction=2)` alinhado a `DECIMAL(19,2)`.
- `ApiDtosValidationTest` tem quatro testes e relatórios da origem registram esses testes unitários passando. `ApiInputValidationSecurityTests` prova que item aninhado inválido retorna 400 sem chamar o use case, mas não tem resultado XML observável por causa do worker.
- `ApiExceptionHandler` retorna mensagens curtas para validação/body inválido e conflitos conhecidos. Nenhum vazamento de exceção inesperada foi demonstrado; ausência de um handler global não comprova vazamento.

### Próxima entrega e aceite

- O Fixer T4 deve retomar teste HTTP de nested validation e de exceção inesperada. Manter `ApiExceptionHandler` inalterado se o comportamento real já for genérico e não expuser dados.
- Critérios: execução com resultado observável de `ApiDtosValidationTest` e `ApiInputValidationSecurityTests`; request aninhado inválido retorna 400 antes do use case; payload inválido não inclui stack, SQL, secret ou conteúdo sensível; erros 4xx existentes preservam contratos válidos.
- Não adicionar limite geral de body, modificar regras de negócio ou apertar bounds sem evidência do payload/medida de implantação.

**Ownership:** `ApiDtos.java`, `ApiExceptionHandler.java` e testes específicos são trilhas separadas. Builder só edita handler se um vazamento for reproduzido; Fixer valida por testes e inspeção independente.

## Execução e bloqueios

- As execuções reportadas em SDD ocorreram antes desta revisão; não rodei testes nesta etapa.
- Se o worker Windows voltar a falhar, tentar uma execução isolada com JDK 21 e Gradle serializado; se não houver XML/resumo de término, manter as tasks em `blocked` sem converter compilação em aprovação de teste. Uma execução CI/Linux pode fornecer evidência se já estiver configurada; não inventar novo ambiente ou credenciais.
- CORS/CSP/TLS/headers emitidos por edge e controles operacionais ficam bloqueados até existir descrição da origem, proxy/servidor, ambientes e responsabilidade operacional. Não são liberados para implementação com uma allowlist presumida.

## Fontes

- OWASP API Security Top 10 2023, API1/API3 e checagem por operação/objeto: https://api-security.owasp.org/editions/2023/en/0x11-t10/ e https://api-security.owasp.org/editions/2023/en/0xa1-broken-object-level-authorization/
- OWASP Input Validation Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html
- OWASP Error Handling Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Error_Handling_Cheat_Sheet
