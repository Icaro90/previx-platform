# Designer review — Combinações válidas do workflow testdata

## Decisão

**Design aprovado com limites de reparo.** A incompatibilidade é coberta pela regra de domínio existente em `ServiceOrderItem.validateStage`; não deve alterar transições ou regras de produto. O Builder deve derivar o modo canônico da etapa ao criar fixtures e fazer reparo apenas no perfil `testdata`.

## Guardrails

- Tabela canônica: `FIELD` para `SCHEDULED`, `IN_PROGRESS`, `FIELD_COMPLETED`; `WORKSHOP` para `AWAITING_COLLECTION`, `COLLECTED`, `IN_WORKSHOP`, `READY_FOR_DELIVERY`, `DELIVERED`.
- No boot do perfil, reparar somente itens associados simultaneamente a uma OS identificada pelo marcador DEMO no campo notes e a equipamento com chave DEMO estável. Não usar faixa de IDs, cliente ou status como identificação suficiente.
- Atualizar apenas `execution_mode`; manter item ID, workflow_stage, outcome, datas, resultado, vínculo de cliente/equipamento e eventos de histórico. Nenhuma linha ambígua ou não DEMO deve mudar.
- O reparo deve ocorrer antes que o seed tente reconstruir ou que consultas de leitura materializem `ServiceOrderItem`; use atualização SQL/JDBC transacional para evitar que a hidratação de uma entidade inválida falhe primeiro. Repetição deve ser no-op após convergir.
- Não usar `MERGE` de IDs fixos nem recriar ordens/itens durante reparo. O banco de teste deve ser cópia descartável para validação; o arquivo persistente do usuário não pode ser usado por testes.

## Evidências exigidas antes de merge

1. Teste parametrizado das 16 combinações (8 etapas × 2 modos): exatamente oito pares canônicos aceitos e oito incompatíveis rejeitados. Preservar a validação de domínio atual.
2. Teste JDBC/integrado: preparar linhas DEMO válidas e inválidas e uma linha não DEMO; após duas inicializações/reparos, confirmar que as DEMO inválidas mudam somente execution_mode, IDs, etapa e histórico permanecem, contagem não muda, e a linha externa fica idêntica.
3. Sobre uma cópia H2 file-based temporária e isolada, iniciar com perfil `testdata`, validar todos os pares da seed e executar leitura autenticada `GET /api/service-orders`; deve retornar sem 500. Não usar `data/extintores` nem DB persistente do usuário.
4. Registrar explicitamente que o teste HTTP autentica como admin local de teste já configurado; não incluir credencial no código/log nem semear password.

## Riscos

- `ServiceOrderItemJpaEntity`/mapper constroem objetos de domínio durante leitura. Se reparo vier após JPA carregar os dados, startup ou GET pode falhar antes da correção; portanto executar antes de qualquer leitura de OS e manter a consulta de reparo em SQL simples.
- O marcador DEMO não pode depender apenas de uma nota livre; combinar marcador da OS com prefixo estável do equipamento reduz a chance de alterar registros do usuário.
- O startup com o perfil `testdata` não deve alcançar H2 padrão. Confirmar URL da base descartável nos testes.

## Checkpoint

Designer conclui **sem mudança de arquitetura/modelo**. T3 pode iniciar após o Planner registrar T2 e confirmar T1 concluída. Escopo restrito ao runner testdata, reparo opt-in e testes; sem alterações nas migrações ou regras de negócio.
