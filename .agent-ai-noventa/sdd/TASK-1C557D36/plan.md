# Plan — Migração faseada

## Estado

Planejamento do produto e checkpoint do Designer concluídos. A feature permanece **Pendente de implementação**. Esta execução não autoriza implementação.

## Estratégia

1. Fazer inventário do produto atual e dos dados/grupos candidatáveis, sem assumir importação prévia.
2. Preservar o caminho de adoção rápida com dados novos/necessários e permitir etapas de histórico com progresso e prazo visível.
3. A empresa escolhe cada grupo de dados. Exibir dependências e explicar quando um grupo selecionado exige outro; não ocultar ou resolver relações por inferência silenciosa.
4. Tratar importação como operação confiável e repetível: validação antes da gravação, resultado por linha/lote, idempotência, retomada, controle de duplicados e recuperação explícita.
5. Derivar e validar escopo/autorização no backend com usuário autenticado; não confiar em IDs de empresa/cliente contidos no arquivo.
6. Prototipar o fluxo com usuários de baixa maturidade digital e medir ativação, esforço e retenção em coortes após baseline.

## Inventário observado

- Nenhum fluxo/API de importação foi encontrado nos diretórios examinados (`frontend/src`, `backend/src/main`).
- O domínio contém clientes, equipamento genérico e detalhes de extintor/hidrantes/alarmes/iluminação, ordens de serviço com itens e eventos, vendas e evidências técnicas.
- Frontend possui formulários de clientes/equipamentos e fluxos por tipo; backend expõe CRUD REST atual. Um importador deve reutilizar validações de domínio e evitar contornar regras via escrita direta em tabelas.
- `TenantScopePort` expõe `username`, `admin` e `customerId`; `auth_users.customer_id` tem vínculo único. Equipamentos/OS se relacionam a customer. O Designer precisa validar como a empresa da prestadora, a carteira de clientes e o escopo autenticado se relacionam antes de qualquer contrato.

## Sequência proposta para uma eventual implementação

1. Discovery/Designer: resolver catálogo de grupos, significado de empresa/tenant, vínculos, dados obrigatórios e UX de progresso/prazo.
2. Contrato da fase inicial e modelo de lote: entrada/preview, IDs estáveis/normalização, erros e auditoria; decisão sobre persistência ou descarte do arquivo de origem.
3. Builder backend e frontend com arquivos separados por porta/adaptadores/tema; integrar por lote e dependências aprovadas.
4. Fixer independente para isolamento de tenant, autorização, parsing seguro, idempotência, falhas parciais/rollback e validação do contrato.
5. Rollout controlado com empresas piloto, observando baseline e métricas de retenção.

## Métricas candidatas

- Mediana entre criação da conta/início do setup e primeiro valor.
- Percentual que inicia e completa o grupo prioritário; tempo por grupo.
- Erros, duplicados, retomadas e necessidade de suporte por lote.
- Retorno semanal por empresa e retenção por coortes 30/60/90 dias, comparados a baseline definido antes do rollout.

## Checkpoints e limites

- Designer obrigatório nesta etapa pelo impacto em UX, importação de dados, segurança e isolamento.
- Não iniciar Builder/Fixer enquanto o usuário pediu apenas planejamento. Depois de autorizada implementação, detalhar tarefas de implementação e chamar Fixer independente; migração é área de dados/safety material.
- Não definir prazo numérico, formato CSV/XLSX, tamanho do arquivo, importação atômica/parcial, merge de conflitos ou eliminação automática sem evidência e aprovação de produto.
- No momento, a decisão sobre seleção por grupo está registrada. Não há outras decisões bloqueando a etapa Planner; as demais questões devem permanecer explicitamente como dependências/decisões futuras.
- Designer identifica uma decisão arquitetural/produto necessária antes da implementação: entidade/identidade da prestadora assinante como tenant, distinta ou não da entidade `Customer`.
- Designer recomenda seleção explícita com dependências visíveis, prévia por grupo, estado/progresso recuperável e prazo sem efeito automático até decisão de produto.

## Decisão registrada depois do checkpoint

- O usuário escolheu criar uma entidade própria para a prestadora assinante e manter `Customer` como carteira atendida (Noventa `TASK-1C557D36`/`T3`).
- Antes de qualquer Builder, Designer deve detalhar a transição do modelo atual de `customerId`/contas para tenant de prestadora, incluindo dados existentes, autorização e relações entre clientes, equipamentos, OS e evidências.
- A feature continua **Pendente de implementação**. Catálogo e dependências dos grupos, formatos, prazo, limites, rollback/idempotência e estratégia de transição seguem em aberto.
