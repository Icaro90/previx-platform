# Relatório — Arquitetura hexagonal do backend

## Resultado
Revisão estática do backend na base atual. A estrutura já separa domínio, aplicação, portas e adaptadores, mas há duas dependências de camada que merecem correção gradual: Spring aparece na aplicação e transações REST são declaradas na borda HTTP. Também há um ponto amplo de entrada que dificulta garantir contratos por caso de uso.

## Achados priorizados

### A1 — Um serviço de aplicação usa anotações do Spring — prioridade P3, confiança alta
**Evidência:** `backend/src/main/java/com/example/icaro/demo/test/extinguisher/application/DuePortfolioApplicationService.java:20-24` importa `Autowired` e `Service`, anota o serviço com `@Service` e usa Spring DI. A camada de aplicação, portanto, não é independente de framework em todos os casos, embora o projeto descreva portas e adaptadores.

**Risco:** isso reduz a independência desse serviço do container Spring e deixa inconsistente o modo de composição em relação ao `MvpApplicationService`, que é criado por `UseCaseConfiguration`. O contexto do projeto exige domínio independente de Spring/JPA; não afirma que toda a aplicação precise ser livre de Spring, portanto este achado é oportunidade de consistência, não violação inequívoca de requisito.

**Recomendação:** decidir um padrão explícito para registrar serviços de aplicação. Para uniformidade com `MvpApplicationService`, considerar composição via configuração Java e injeção por construtor; manter `@Service` também é aceitável se o projeto assumir essa dependência para a aplicação. Registrar a escolha e aplicar de modo consistente.

### A2 — A fronteira REST define parte da semântica transacional — prioridade P2, confiança alta
**Evidência:** `adapter/in/rest/ExtinguisherApiController.java:41-45` executa `useCases.createCustomer(...)` e `accountAccess.provisionForCustomer(...)` na mesma transação declarada no endpoint. `EquipmentApiController.java:57-86` e outros endpoints REST também declaram `@Transactional` para mutações.

**Risco:** a unidade transacional fica associada à chamada REST e não ao caso de uso. Um segundo adaptador de entrada não herdaria automaticamente a mesma fronteira; testes de aplicação também dependem do contexto externo para reproduzi-la. A leitura do código não demonstra uma falha atual.

**Recomendação:** mover a orquestração de criação de cliente e provisionamento de conta para um caso de uso que preserve atomicidade entre as duas gravações. Não remover a transação do controller até que essa orquestração transacional esteja implementada e coberta por teste de integração. Repetir análise caso a caso nos demais fluxos antes de migrar seus limites.

### A3 — Uma porta de entrada agrega contratos de várias áreas — prioridade P2, confiança alta
**Evidência:** `application/port/in/MvpUseCases.java:12-31` agrupa operações de clientes, extintores, ordens, equipamentos, grupos, vendas e dashboard. `application/MvpApplicationService.java:32-46,60-394` implementa esse contrato e coordena múltiplos stores/ports; a classe tem 546 linhas.

**Risco:** mudanças e dependências de áreas diferentes convergem em um contrato e serviço, aumentando o acoplamento entre consumidores e tornando o limite do caso de uso menos explícito. Isso é uma observação estrutural, não evidência de baixa performance.

**Recomendação:** considerar dividir a porta por operações de aplicação (por exemplo, clientes, equipamentos, ordens e vendas/dashboard) ao tocar nesses fluxos. Preservar os adaptadores existentes através de migração incremental, evitando uma reescrita ampla.

## Proposta de verificação arquitetural
Adicionar uma regra de teste de arquitetura para impedir que `domain` importe Spring/JPA/REST e que `application` dependa dos pacotes `adapter` ou de APIs Spring. A verificação pode ser feita com ArchUnit, ou avaliando Spring Modulith `ApplicationModules.verify()` se o arranjo de pacotes conseguir expressar os módulos de negócio. Spring Modulith também identifica ciclos e dependências para pacotes internos; sua adoção como framework de módulos não é requisito desta análise.

## Referências consultadas
- Spring Modulith, verificação estrutural de módulos: https://docs.spring.io/spring-modulith/reference/verification.html — consultada em 2026-12-27. Apoia a recomendação de automatizar ciclos e dependências entre módulos.
- Spring Framework, transações declarativas: https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html — consultada em 2026-12-27. Referência para delimitar transação declarativa; a decisão de mover a fronteira decorre da arquitetura definida no próprio projeto.

## Limitações e validação
- Inspeção estática de fontes e estrutura; não foram executados testes nem medidos efeitos de runtime.
- Não foi encontrada evidência suficiente para afirmar problemas de integridade atualmente causados pelos limites transacionais.
- Designer confirmou a necessidade de preservar atomicidade no provisionamento de conta ao mover a fronteira transacional. Nenhuma alteração em código de produto foi realizada.
