# Specification — Migração faseada

## Objetivo

Planejar uma entrada guiada e uma migração progressiva para que prestadoras pequenas e médias obtenham valor no Previx sem precisar cadastrar todo o histórico antes de começar. A feature visa reduzir esforço de implantação e apoiar retenção; não há garantia de impacto até ser validada.

**Status da feature:** Parcialmente implementada; T14 aguarda revalidação independente de Fixer (T15).
**Status do planejamento:** Planner e checkpoints de Designer concluídos. T10 implementou a fundação tenant-scoped/backfill e T12/T14 adicionaram cobertura USER cross-provider dentro dos limites em `designer-architecture.md`; catálogo e fluxos de importação continuam pendentes.

## Contexto confirmado pelo usuário

- Público pretendido: prestadoras pequenas e médias, idealmente com baixa maturidade digital, sem excluir empresas mais maduras.
- Barreiras percebidas: preço, falta de tempo e dificuldade com tecnologia.
- Hoje, empresas podem usar planilhas, papel e WhatsApp.
- O valor inicial deve chegar cedo; o usuário considera importante trabalhar primeiro com dados novos e definir prazo/caminho para migração do histórico.
- Decisão humana registrada no Noventa após confirmação operacional: a empresa deve poder selecionar cada grupo de dados.

## Evidência observada no repositório antes de T10

- Não foram encontrados fluxos ou rotas de importação existentes nos diretórios `frontend/src` e `backend/src/main`.
- Há CRUD REST para clientes e equipamentos, com campos específicos por família de equipamento; ordens de serviço, vendas e evidências também são entidades persistidas.
- O contexto autenticado é exposto pela porta `TenantScopePort` como usuário, papel de admin e `customerId`. A conta JPA se associa a um `CustomerJpaEntity`; equipamentos e ordens também se relacionam a clientes.
- A API de equipamentos aceita `customerId` como parâmetro/campo; qualquer fluxo de importação deverá resolver escopo e autorização no backend, não confiar no valor enviado pelo arquivo ou pelo cliente web.

Esses fatos descrevem a estrutura encontrada antes da implementação. A fronteira de tenant foi decidida pelo usuário e revalidada pelo Designer; contratos de importação continuam sem aprovação.

## Requisitos para planejamento

1. Um caminho de início rápido deve permitir usar o sistema com dados novos/prioritários antes de migrar todo o histórico.
2. A empresa deve poder selecionar grupos de dados para migração; a seleção por grupo foi confirmada, e o catálogo/dependências de cada grupo ainda precisam ser inventariados.
3. O fluxo proposto deve prever orientação de configuração, prévia, validação, relatório de erros por linha, detecção de duplicados, progresso e retomada.
4. O caminho histórico deve ter prazo/etapa visíveis, mas a duração e o que acontece ao fim desse prazo ainda não foram definidos.
5. Operações repetidas/reiniciadas precisam ter comportamento seguro, com idempotência, prevenção de registros duplicados e possibilidade clara de recuperação/desfazimento a avaliar.
6. A importação deve manter isolamento por empresa e as regras atuais de autorização; o backend deve derivar o escopo autenticado e validar os vínculos de cada grupo.
7. CSV/XLSX são formatos candidatos, não requisito confirmado. O formato e os limites devem ser validados com clientes.
8. Não inventar regras regulatórias, periodicidade técnica ou transformação de dados que o usuário não aprovou.

## Grupos candidatos, sem decisão de escopo

- Clientes e contatos da carteira.
- Equipamentos e detalhes específicos por tipo.
- Datas/itens de vencimento associados aos equipamentos.
- Ordens de serviço e histórico de resultados.
- Evidências/anexos e vendas.

Dependências entre grupos devem ser explicadas para a empresa. Ex.: histórico de OS pode exigir clientes e equipamentos previamente mapeados. Não definir ainda quais grupos são obrigatórios ou opcionais.

## Decisão humana registrada no Noventa

**Pergunta:** quais grupos de dados devem estar disponíveis para migração?  
**Opções registradas:** (A) ativos e vencimentos primeiro, histórico depois; (B) incluir OS/evidências desde a etapa inicial; (C) deixar a empresa escolher cada grupo, validando as dependências.  
**Resposta confirmada:** C — deixar a empresa selecionar cada grupo de dados.  
**Execução/tarefa:** `TASK-1C557D36` / `T1`.  
**Implicação:** a interface precisa explicar dependências e permitir seleção/ordenação segura; o catálogo final de grupos continua pendente de inventário e revisão de design. Essa escolha não define formato, limites, prazo, tratamento de duplicados ou rollback.

## Decisão humana sobre a empresa assinante/tenant

**Pergunta:** como representar cada empresa assinante no modelo de tenant?  
**Resposta confirmada:** criar uma entidade própria para a prestadora assinante e manter `Customer` como carteira de clientes atendida.  
**Execução/tarefa:** `TASK-1C557D36` / `T3`.  
**Registro:** resposta do usuário registrada pelo Noventa após confirmação interativa `CONFIRM TASK-1C557D36 T3`.  
**Implicação:** futuras propostas de API, persistência e autorização devem derivar o tenant autenticado pela prestadora; `customerId` representa um cliente dessa carteira, não a fronteira da assinatura. Isso não autoriza implementação nem define a migração de dados existentes.

## Critérios de aceite futuros (a refinar após o gate)

- Uma empresa consegue começar a usar o Previx com um conjunto inicial de dados sem concluir a migração de todo o histórico.
- A empresa entende quais grupos selecionou, o que depende de outro grupo e qual parte está pendente.
- A prévia sinaliza erros e duplicados antes de gravar dados; a execução oferece resultado rastreável e retomável.
- Repetir uma etapa não cria registros duplicados nem mistura dados entre escopos.
- Falhas deixam claro o que foi importado, o que não foi e como recuperar ou corrigir.
- Há um prazo de migração histórico visível, cuja semântica (lembrete, suporte, encerramento ou outro efeito) será decidida antes da implementação.

## Métricas propostas

Definir baseline antes do rollout. Candidatas: tempo até primeiro valor; taxa de configuração iniciada/concluída; grupos importados com sucesso; erros e duplicados por lote; retomada após erro; retorno semanal por empresa; retenção por coorte em 30/60/90 dias. São métricas propostas, não telemetria já confirmada no produto.

## Riscos e perguntas em aberto

- Quais registros/grupos compõem o catálogo, e o que conta como “dado novo”, “ativo” e “histórico”? A seleção por grupo foi decidida, mas o catálogo ainda não.
- Como migrar e associar os dados existentes à nova entidade da prestadora/tenant sem misturar carteiras ou perder vínculos? A decisão de produto sobre a fronteira foi tomada; a estratégia de transição arquitetural e os contratos precisam ser desenhados antes de implementar.
- Como associar linhas importadas a clientes/equipamentos existentes sem matching silencioso? Recomendar prévia e resolução explícita de conflitos.
- Arquivo, tamanho/linhas, codificação, datas e formatos variáveis; retenção ou descarte de arquivo original.
- Atomicidade por lote versus importação parcial, rollback, idempotency key e recuperação de um lote parcialmente aplicado.
- Proteção de dados pessoais, fórmulas maliciosas em exportação de erros, parsing de arquivo e rate/size limits.
- O significado do prazo de migração e quem recebe lembretes/suporte após a data limite.
- A entidade própria da prestadora assinante não está explícita no modelo atual; planejar a transição de `customerId`, vínculos de conta e dados existentes antes de definir contratos ou iniciar implementação.

## Fora do escopo da implementação autorizada

Cadastro público, cobrança/assinatura, provisionamento self-service de novos tenants, acesso de superadmin global e importação de grupos sem dependências resolvidas ficam fora desta etapa. Formatos/limites finais, merge de duplicados, efeito do prazo e política de rollback não podem ser inventados. A fundação tenant-scoped/backfill de T10 está em review; a feature de migração continua parcial até os fluxos de migração serem especificados, implementados e revisados.
