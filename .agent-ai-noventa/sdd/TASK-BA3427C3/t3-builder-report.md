# T3 Builder report — API1/API3 authorization matrix

## Resultado
Entregue a primeira cobertura de matriz e defesa por teste. **Não foi confirmada vulnerabilidade de produção** e nenhum arquivo Java de produção foi alterado. A aplicação é single-prestadora e não liga usuários a clientes; acesso de USER à carteira inteira não constitui BOLA entre tenants no contrato atual. A matriz demonstra as permissões HTTP atuais e verifica associações/allowlists.

## Ownership / arquivos
- Adicionado `backend/src/test/java/com/example/icaro/demo/test/extinguisher/adapter/in/rest/ApiAuthorizationMatrixTests.java`.
- `AuthHttpSecurityTests.java` já existente foi revisado; não precisou ser modificado.
- Sem alterações em `SecurityConfiguration`, controllers, DTOs, aplicação, domínio, persistência ou frontend.

## Matriz observada

| Rotas | Sem token | USER | ADMIN |
|---|---:|---:|---:|
| `POST /api/auth/login`, `POST /api/auth/first-access/complete`, `POST /api/auth/password-reset/complete`, `POST /api/auth/password-reset-requests` | públicas (com validação/credencial própria) | públicas | públicas |
| GET/POST `/api/auth/password-reset-requests`, POST `.../{id}/token`, GET `/api/auth/first-access-accounts`, POST `.../{id}/token` | 401 | 403 | permitidas; resultado de negócio pode ser 2xx/4xx conforme registro/validação |
| `POST /api/customers` | 401 | 403 | permitida |
| Demais operações autenticadas: clientes (GET/PUT/PATCH/DELETE), extintores, equipamentos/grupos, OS, vendas e dashboard | 401 | autenticadas conforme regra atual | autenticadas conforme regra atual |

Essa matriz registra somente o comportamento atual e não declara que USER deve ou não deve ter uma permissão comercial além do que o produto já define. Qualquer mudança para ADMIN-only em operações existentes depende de regra aprovada.

## Verificações adicionadas
- Tentativas sem token em métodos protegidos dos controllers REST, incluindo operações de leitura e mutação.
- USER bloqueado nas rotas administrativas e `POST /api/customers`; ADMIN autorizado nessas rotas.
- Rotas operacionais seguem acessíveis a USER autenticado, sem reescrever a política atual.
- Usuário criado com tentativa de enviar `role=ADMIN` continua sem acesso à fila administrativa; atualização de cliente com propriedade extra `active=true` não reativa cliente inativo.
- Ordem de serviço e grupo que associam equipamento pertencente a outro cliente são rejeitados e não persistem parcialmente.
- Chave técnica `role` desconhecida é rejeitada nas sete famílias: hidrante, mangueira, válvula, detector, sensor, central e iluminação de emergência; as respostas verificadas não contêm stack trace Java.

## Validação observada
- Comando: `GRADLE_USER_HOME=<repo>/.gradle-validation .\gradlew.bat test --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.ApiAuthorizationMatrixTests --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.AuthHttpSecurityTests` em `backend/`.
- `compileJava`: passou/up-to-date.
- Build Vite executado por `buildFrontend`: passou (1612 módulos transformados).
- `compileTestJava`: passou na última execução após corrigir helpers do teste. Duas tentativas anteriores falharam em compilação do código de teste (método `andReturn` chamado no builder; import Jackson inexistente nesta configuração); ambos os problemas locais foram removidos.
- `:test`: começou, imprimiu `[error][attach] could not open (5) pipe ...` do worker Windows e não retornou resultado de testes. A execução foi interrompida após aguardar sem resultado. **Não afirmar que os testes passaram**; Fixer deve executar/inspecionar independentemente e registrar se consegue obter XML/resultados focados.

## Achados / pendências
- Não foi demonstrado BOLA por ID entre tenants nem escalação de role nos DTOs testados.
- Uma matriz completa endpoint × método é coberta em teste para chamadas anônimas e nas rotas ADMIN; o teste também amostra USER nos endpoints comerciais para comprovar que continuam autenticados sem bloqueio novo.
- Revisão independente T4 necessária antes de concluir.
