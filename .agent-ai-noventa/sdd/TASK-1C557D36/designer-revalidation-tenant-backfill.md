# Designer gate — tenant e backfill

## Resultado

**Builder pode iniciar** a fundação tenant-scoped e o backfill da instalação existente, sem provisionamento self-service de novas prestadoras. A tarefa depende de um tenant persistido e autenticado. Esta revalidação não inclui o fluxo de importação, os formatos de arquivo, billing, onboarding comercial ou política de duplicidade/rollback.

## Condições de arquitetura

- `ServiceProvider`/`ProviderId` identifica a prestadora assinante. `Customer` continua sendo item da carteira atendida.
- Toda conta ADMIN ou USER usada no produto resolve `ProviderId` no backend. ADMIN não significa acesso global; USER também mantém seu recorte por Customer.
- Dados preexistentes recebem um tenant legado determinístico, preservando IDs. O bootstrap ADMIN fica associado a esse tenant antes de remover qualquer bypass global.
- Leituras e mutações validam o tenant no backend, inclusive acesso por ID e relações com Customer, equipamentos, ordens, evidências, convites e vendas. IDs enviados pelo cliente não são autoridade de tenant.
- A mudança fica nas camadas existentes da arquitetura hexagonal: domínio framework-free, casos de uso/portas na aplicação, REST como entrada e JPA/Flyway nos adaptadores de saída.
- Para este escopo, tenant já precisa existir e estar associado a uma conta. O cadastro de novos tenants permanece fora deste trabalho; por isso não depende da resposta pendente sobre onboarding self-service.

## Evidência e dependências

- Revalidação baseada no inventário e limites de [`designer-architecture.md`](designer-architecture.md), aprovado em T4.
- A tarefa antiga T6 depende de T5, que foi cancelada como tarefa órfã; ela não pode ser reivindicada pela CLI. Uma tarefa Builder nova, T10, foi criada com dependência direta de T9 para manter o gate executável.
- T8 foi cancelada porque a chamada CLI no Windows dividiu o título/descrição em argumentos. T9 contém o gate válido e concluído.
- O escopo ainda requer Fixer independente, com teste de isolamento entre dois tenants, backfill, bootstrap e tentativas de leitura/mutação cross-tenant.

## Decisão

Prosseguir com T10 dentro desses limites. Provisionamento self-service exige decisão e desenho próprios antes de ser adicionado.
