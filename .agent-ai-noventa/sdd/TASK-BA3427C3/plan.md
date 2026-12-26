# Plano — Segurança da aplicação: autorização API

## Evidência do Planner
- `SecurityConfiguration.java`: stateless JWT; `/api/**` authenticated; ADMIN matchers para endpoints de reset/primeiro acesso e `POST /api/customers`.
- `AuthHttpSecurityTests.java`: já prova algumas negativas USER vs ADMIN e acesso sem token ao dashboard; cobertura parcial.
- REST controllers: rotas CRUD de clientes, equipamentos, extintores, grupos, OS e vendas. Outros controllers expõem login/reset.
- `ApiDtos.java`: DTOs explícitos; `EquipmentRequest.details` é Map que vai para extension port.
- `MvpApplicationService`: verifica cliente/equipamento ao criar OS e membros do grupo; não há usuário ligado a cliente, pois o sistema é single-prestadora.
- Modelo atual não define BOLA entre tenants. Escopo de P0 é demonstrar política de roles, validade de associações/IDs e allowlists sem inventar autorização ADMIN-only para operações comerciais.

## Estratégia e gate
1. Reutilizar o Designer review aprovado em `.agent-ai-noventa/sdd/TASK-F3AA7F14/designer-review.md`; o parecer cobre escopo, prioridades e limite single-prestadora. Registrar essa referência como gate T2 nesta execução.
2. Builder escreve tabela de autorização com testes de HTTP para endpoints/roles e casos de associação/DTO; primeiro reproduzir o baseline. Só corrigir produção se houver falha confirmada contra regras existentes.
3. Pausar e reportar se a correção exigir nova política de negócio (por exemplo ADMIN-only em update/delete operacional); não escolher por conta própria.
4. Fixer independente confere teste/code diff e executa os testes direcionados e build/testes compatíveis com contexto Windows/Gradle existente.
5. Após aprovação, Planner registra findings e fecha T3/T4; em seguida inicia a próxima feature P1 JWT/reset.

## Ownership
- Builder T3: REST security/integration tests; produção apenas mediante finding comprovado, principalmente `SecurityConfiguration.java` e endpoint responsável. Não editar componentes de domínio, schema, frontend ou auth token format.
- Fixer T4: independente, sem editar código do Builder salvo correção explicitamente retornada.
- SDD relatório/matriz: Planner; review: Fixer.

## Riscos e limites
- Não supor que cada usuário tem seu próprio cliente. Uma tentativa de acesso a outro cliente é autorizada no modelo atual se o token é válido, salvo operação que exija ADMIN ou associação não válida.
- Informações de existência em 404/400 podem ser normais para API interna autenticada; verificar se resposta contém dados, sem exigir indistinguibilidade por padrão.
- Preservar perfil ADMIN/USER e contrato JWT existente. Nenhuma alteração de issuer, chave, claims ou duração nesta tarefa.
- Suites completas anteriores tiveram limitações de worker Windows; registrar comandos e resultados exatos, e não declarar teste verde se a execução não retornar resultado.
