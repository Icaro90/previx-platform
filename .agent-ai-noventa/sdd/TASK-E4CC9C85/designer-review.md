# Revisão independente do Designer — TASK-E4CC9C85

## Resultado do checkpoint
**Mudanças necessárias no SDD antes de encerrar a revisão do Planner; nenhuma decisão humana é necessária.** A direção geral é proporcional: manter a arquitetura hexagonal, mover fronteiras transacionais para operações de aplicação de forma incremental, separar gradualmente o contrato abrangente e automatizar limites de dependência. Os achados estão adequadamente apresentados como riscos/oportunidades, sem alegar falhas de runtime ou impacto de desempenho.

## Avaliação dos achados

### A1 — Dependência Spring em `DuePortfolioApplicationService`
A evidência sustenta o achado e a classificação P3. O contexto do projeto exige independência de framework para o domínio, não para toda a camada de aplicação; portanto, o relatório corretamente evita chamar isso de violação inequívoca. A decisão mais segura é padronizar o registro e composição dos serviços, mas deixar explícito que não é necessário remover `@Service` por si só se a equipe aceitar Spring na aplicação. Não bloqueia outras melhorias.

### A2 — Transações declaradas em controllers REST
A evidência demonstra que os adaptadores REST delimitam transações. A recomendação de mover essas fronteiras para operações de aplicação é válida, porém a migração precisa preservar a atomicidade de operações compostas. Caso concreto: `ExtinguisherApiController.createCustomer` chama `useCases.createCustomer` e depois `accountAccess.provisionForCustomer` dentro de uma única transação no controller. Migrar transações de forma ingênua para os dois serviços pode alterar a atomicidade ou o rollback desse fluxo. O relatório deve registrar esse caso e exigir teste de integração para a semântica atual antes/depois; considerar um caso de uso de aplicação que orquestre as duas operações sob a transação pretendida. A evidência atual não mostra se `AccountAccessApplicationService` ou adaptadores de saída têm suas próprias transações.

### A3 — Contrato abrangente `MvpUseCases`
A interface e implementação agrupam operações de domínios distintos. Separação incremental por casos de uso/área é razoável e reduz o acoplamento do contrato. A revisão não encontrou evidência para transformar o tamanho de 546 linhas em defeito funcional; mantenha o item como melhoria de manutenção e evite decomposição ampla sem fluxo que a justifique.

### Verificação arquitetural
Uma regra ArchUnit focada em proibir imports de Spring/JPA/REST no domínio e dependências de `adapter` pela aplicação parece o ponto de partida mais direto para as regras locais. Spring Modulith pode servir se os limites de módulos forem formalizados, mas a sua verificação de módulos pode exigir uma organização que o pacote atual ainda não declara. A recomendação deve manter essa escolha condicionada ao desenho dos módulos e evitar adicionar a dependência antes de validar o encaixe.

## Ajustes solicitados ao Planner
1. Acrescentar no A2 o fluxo composto de criação de cliente + provisionamento de conta como risco de compatibilidade/atomicidade; pedir teste de integração que documente o comportamento transacional atual antes da migração.
2. Manter A1 como decisão de consistência opcional (P3), não como requisito de desacoplamento de toda a camada de aplicação.
3. Descrever a regra ArchUnit como primeiro passo provável e Spring Modulith como alternativa condicionada a limites de módulos explícitos.

## Decisão humana e pesquisa
Nenhuma decisão do usuário é necessária para completar esta análise. Não fiz nova pesquisa externa: o checkpoint compara as recomendações com estrutura e requisitos locais; as referências Spring já citadas pelo Planner apoiam mecanismos, não uma adoção obrigatória. Não executei testes nem alterei código de produto.
