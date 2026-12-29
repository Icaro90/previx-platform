# Revalidação arquitetural — tenant da prestadora

## Resultado

**O Builder pode começar** o fundamento de tenant e a migração somente com os limites abaixo. A escolha de produto já registrada é: empresa prestadora/assinante tem entidade própria; `Customer` continua sendo uma empresa da carteira atendida. A regra de isolamento também está confirmada no histórico do produto: nenhuma conta normal deve consultar dados de outra empresa assinante. Tanto `ADMIN` quanto `USER` precisam de escopo de tenant.

Esta revisão não autoriza um administrador global de aplicação a consultar carteiras de vários tenants. Provisionamento de uma prestadora/conta para novos assinantes pode ficar fora do fluxo de importação atual e ser controlado operacionalmente, desde que todo tenant usado para importar já esteja provisionado e vinculado a uma conta tenant-scoped.

## Evidência atual no backend

- `TenantScopePort.TenantScope` contém `username`, `admin` e `customerId`; não possui identificador da empresa prestadora.
- `CurrentTenantScopeAdapter` retorna `TenantScope.admin(username)` para `ROLE_ADMIN`, com `customerId=null`. Esse caminho é global hoje. `USER` resolve `customerId` consultando a conta persistida.
- `UserAccountJpaEntity` referencia `CustomerJpaEntity` por `customer_id`; a coluna é `UNIQUE`, então existe uma limitação atual de no máximo uma conta associada por Customer.
- `CustomerJpaEntity` mapeia `customers` e ainda não tem proprietário/tenant.
- O usuário `ADMIN` de bootstrap também pode ser emitido a partir de `APP_AUTH_USERNAME`/`APP_AUTH_PASSWORD` sem `account_id`, conforme `SecurityConfiguration`. Para tornar ADMIN tenant-scoped, o bootstrap precisa associar essa identidade a um tenant persistido (ou provisionar um `UserAccount` ligado a ele); não deixar o `customerId=null` atuar como bypass.
- Equipamentos, extintores e vendas referenciam Customer diretamente. OS referenciam Customer e/ou equipamento; evidências estão ligadas a item de OS; extensões por tipo se ligam a equipamento. Para esses dados, a fronteira de tenant pode ser derivada da carteira por relações com Customer.
- Convites e concessões de acesso são direcionados a Customer. Preservar o recorte do cliente no USER e validar que esse Customer pertence ao tenant associado à conta.

## Modelo recomendado

1. Criar uma entidade de domínio independente de framework para a prestadora (nome de domínio sugerido: `ServiceProvider`) com um identificador estável (`ProviderId`). Não reutilizar a entidade `Customer` como tenant. Os dados de perfil comercial obrigatórios devem ficar mínimos; cobrança, assinatura, cadastro público e onboarding comercial não fazem parte deste fluxo de importação.
2. Relacionar `Customer` a exatamente um `ServiceProvider`. Para autenticação, relacionar cada conta persistida ao `ProviderId`; um USER continua com recorte de Customer dentro daquele provider. A consistência `account.providerId == account.customer.providerId` deve ser validada na aplicação e protegida pelas constraints possíveis no banco.
3. Alterar `TenantScopePort` para carregar `ProviderId` não nulo para os atores da aplicação e `customerId` opcional. `admin` pode distinguir operações da prestadora, mas jamais significa escopo global. Para USER, resolver ambos os IDs no backend a partir da conta persistida. Nunca aceitar provider/tenant do JSON, CSV ou claims como fonte de autoridade.
4. Propagar `ProviderId` por portas da aplicação. Adaptadores JPA filtram Clientes por `provider_id`; equipamentos, OS, vendas e evidências são filtrados pelo provider do Customer relacionado. Leitura ou escrita por ID deve validar o mesmo tenant, inclusive atualizações, delete, evidências, convites e vendas. Não confiar só em filtros de UI.
5. Manter Spring/JPA nos adapters: domínio recebe `ProviderId`/`ServiceProvider`; aplicação define portas e casos de uso; REST deriva escopo autenticado; adapters JPA aplicam joins e constraints. Evitar colocar `SecurityContextHolder` no domínio ou na aplicação.

## Migração do esquema e compatibilidade

- Fazer uma migração Flyway aditiva: criar a tabela da prestadora, adicionar `provider_id` inicialmente anulável a `customers` (e a contas persistidas), inserir um tenant legado determinístico para o conteúdo da instalação atual e atribuir a ele os Customers existentes. Validar ausência de órfãos e então impor FK/NOT NULL onde aplicável e índices para filtros por tenant.
- Para contas USER, backfill do provider pelo Customer associado. Para ADMIN bootstrap sem `account_id`, criar ou vincular uma identidade tenant-scoped ao tenant legado antes de remover o bypass global; preservar segredo/username configurado enquanto se transforma a identidade em registro persistido. T3 autorizou escopo por tenant; não autorizou uma conta superadmin.
- Uma base preexistente representa uma instalação atual e deve virar um tenant inicial. Não inferir que Customer é prestadora nem juntar clientes de outras instalações sem uma associação explícita. Provisionar novos tenants fica fora deste feature enquanto não existir um fluxo de onboarding de assinante aprovado; importação requer um tenant já criado e autenticado.
- Não é necessário copiar `provider_id` para toda tabela filha se a cadeia de Customer for inequívoca; consulta por join reduz inconsistência. Se alguma tabela exigir denormalização por desempenho, usar FK/constraint composta ou validação equivalente para impedir que um item de tenant A aponte para Customer de tenant B.
- Não apagar/reescrever IDs de Customer, equipamento, ordem ou evidência nesta etapa. Manter username globalmente único para preservar o login atual, a menos que haja requisito explícito posterior para nomes iguais por tenant.

## Limites e pontos bloqueantes

- **Builder pode iniciar** fundação tenant-scoped, backfill da instalação existente e importação vinculada a um tenant provisionado. A proteção do tenant tem de estar completa antes de habilitar qualquer endpoint/worker de importação.
- Não implementar acesso global de `ADMIN`, cadastro/billing de novos tenants, convite cross-tenant, nem suporte a tenant escolhido pelo cliente sem autenticação.
- O catálogo de grupos e dependências deve ser explícito. A seleção por grupo está aprovada, mas OS/evidências dependem da carteira/equipamentos; não importar ligações irresolvíveis silenciosamente.
- Formato e template dos arquivos, limites, retenção de arquivo original, semântica do prazo, duplicidade/merge e política de rollback ainda precisam de decisão/validação própria. O Builder pode preparar portas/modelo de lote, mas não deve supor CSV/XLSX ou merge automático.
- Se a equipe quiser que um administrador da plataforma navegue várias prestadoras, isso exige decisão e autorização separadas; não deve entrar neste PR.

## Revisão independente necessária

Antes de concluir o Builder, Fixer deve testar em duas prestadoras distintas, com contas ADMIN e USER: isolamento de listagem, busca e detalhes; leituras e mutações por ID; OS/equipamento/evidência; convites e vendas; tentativa de enviar IDs de Customer de outro tenant; acesso de bootstrap/admin. Também validar backfill de dados preexistentes, tenant não nulo, migração reexecutável conforme Flyway, e rollback seguro sem misturar ou descartar dados.
