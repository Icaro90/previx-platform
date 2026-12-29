# Plan — Migração faseada

## Estado

Planejamento inicial e gate técnico T17 concluídos. A fundação tenant-scoped/backfill foi implementada por T10 e aprovada após correções T12/T14 e revisão independente T15. As decisões de importação foram respondidas no chat e estão incorporadas na spec; Builder permanece bloqueado até confirmação operacional no Noventa.

## Estratégia

1. Importar CSV e Excel (`.xlsx`) para clientes, equipamentos, ordens de serviço e vendas, com seleção explícita dos grupos pela empresa.
2. Dependências propostas: equipamentos/OS/vendas exigem clientes; OS que referenciam equipamento exigem equipamento. Mostrar essas dependências na UI e não associar vínculos ambíguos silenciosamente.
3. Apresentar prévia e validação antes da gravação; gerar relatório por linha para inválidos, duplicados e vínculos sem resolução. Não sobrescrever dados existentes automaticamente.
4. Tratar importação como operação rastreável e tenant-scoped; Designer deve aprovar estratégia de lote, idempotência, retomada e recuperação antes dos Builders.
5. Derivar e validar escopo/autorização no backend com usuário autenticado; não confiar em IDs de empresa/cliente contidos no arquivo.
6. Prototipar o fluxo com usuários de baixa maturidade digital e medir ativação, esforço e retenção em coortes após baseline.

## Inventário observado

- Nenhum fluxo/API de importação foi encontrado nos diretórios examinados (`frontend/src`, `backend/src/main`).
- O domínio contém clientes, equipamento genérico e detalhes de extintor/hidrantes/alarmes/iluminação, ordens de serviço com itens e eventos, vendas e evidências técnicas.
- Frontend possui formulários de clientes/equipamentos e fluxos por tipo; backend expõe CRUD REST atual. Um importador deve reutilizar validações de domínio e evitar contornar regras via escrita direta em tabelas.
- `TenantScopePort` e persistência agora carregam `ProviderId`; ADMIN e USER são tenant-scoped. `Customer` permanece carteira e equipamentos/OS/vendas se relacionam a cliente; T15 confirmou isolamento cross-provider dos recursos existentes.

## Sequência da implementação de importação

1. Designer T17 revalida UX/contrato e propõe política segura para parsing, limite dos arquivos, lote parcial, idempotência, retomada/rollback e matching explícito; artefato `designer-import-flow.md`.
2. Builder backend implementa parser `.xlsx`/CSV, staging/preflight, validação por grupo e linha, importação no tenant autenticado, relações e relatório, reutilizando casos de uso/validações de domínio.
3. Builder frontend implementa seleção dos quatro grupos, mapeamento de arquivo/cabeçalhos, dependências visíveis, prévia, resolução de conflitos e resultado por linha, usando contrato aprovado pelo backend.
4. Fixer valida isolamento, parsing, autorização, ausência de overwrite automático, idempotência, falhas parciais/recuperação e testes por grupo.
5. Rollout controlado com empresas piloto, observando baseline e métricas de retenção.

## Métricas candidatas

- Mediana entre criação da conta/início do setup e primeiro valor.
- Percentual que inicia e completa o grupo prioritário; tempo por grupo.
- Erros, duplicados, retomadas e necessidade de suporte por lote.
- Retorno semanal por empresa e retenção por coortes 30/60/90 dias, comparados a baseline definido antes do rollout.

## Checkpoints e limites

- Designer T17 obrigatório antes de Builder por impacto em importação persistida, parsing e isolamento; checkpoint concluído.
- Usuário decidiu no chat: `.xlsx` e CSV; grupos clientes/equipamentos/OS/vendas; prévia e relatório por linha; sem overwrite automático. As respostas ainda aguardam confirmação operacional no Noventa.
- Não escolher prazo de migração nem inventar destino de vínculos ambíguos. Designer propôs defaults técnicos em `designer-import-flow.md`; nenhum novo bloqueio de produto foi encontrado.
- Builder permanece bloqueado até confirmação operacional Noventa exata das três respostas dadas no chat.
- Provisionamento self-service, billing, importação de evidências e acesso global ficam fora desta implementação.

## Decisões e revalidação arquitetural concluída

- O usuário escolheu criar uma entidade própria para a prestadora assinante e manter `Customer` como carteira atendida (Noventa `TASK-1C557D36`/`T3`).
- Decisão de isolamento já confirmada pelo usuário no histórico do produto: contas normais só veem o tenant próprio. ADMIN e USER serão tenant-scoped; não haverá bypass global ou superadmin de aplicação neste feature.
- Designer T4/T9 detalhou a transição do tenant em `designer-architecture.md` e `designer-revalidation-tenant-backfill.md`; T15 aprovou a fundação. O tenant legado foi atribuído aos registros e o ADMIN bootstrap está associado ao tenant.
- T10/T12/T14 implementaram e revisaram a fundação tenant/backfill; confira `builder-tenant-foundation-report.md`. A importação por grupos é a próxima etapa e seus critérios constam da spec atualizada.
