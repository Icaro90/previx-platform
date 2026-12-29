# Specification — Migração faseada

## Objetivo

Planejar uma entrada guiada e uma migração progressiva para que prestadoras pequenas e médias obtenham valor no Previx sem precisar cadastrar todo o histórico antes de começar. A feature visa reduzir esforço de implantação e apoiar retenção; não há garantia de impacto até ser validada.

**Status da feature:** Fundação tenant-scoped/backfill implementada e revisada; fluxo de importação está especificado e aguarda confirmação operacional no Noventa antes de Builder.
**Status do planejamento:** As decisões de formato, grupos e conflitos foram respondidas no chat e incorporadas no SDD; Designer T17 concluiu o checkpoint técnico. T10/T12/T14 implementaram e corrigiram a fundação tenant-scoped/backfill; T15 aprovou isolamento cross-provider em clientes, equipamentos, OS, vendas e evidências.

## Contexto confirmado pelo usuário

- Público pretendido: prestadoras pequenas e médias, idealmente com baixa maturidade digital, sem excluir empresas mais maduras.
- Barreiras percebidas: preço, falta de tempo e dificuldade com tecnologia.
- Hoje, empresas podem usar planilhas, papel e WhatsApp.
- O valor inicial deve chegar cedo; o usuário considera importante trabalhar primeiro com dados novos e definir prazo/caminho para migração do histórico.
- Decisão humana registrada no Noventa após confirmação operacional: a empresa deve poder selecionar cada grupo de dados.
- Decisões adicionais respondidas diretamente pelo usuário nesta conversa: aceitar Excel (`.xlsx`) e CSV; grupos selecionáveis de clientes, equipamentos, ordens de serviço e vendas; gerar prévia e relatório por linha e não sobrescrever automaticamente registros existentes.

## Evidência observada no repositório antes de T10

- Não foram encontrados fluxos ou rotas de importação existentes nos diretórios `frontend/src` e `backend/src/main`.
- Há CRUD REST para clientes e equipamentos, com campos específicos por família de equipamento; ordens de serviço, vendas e evidências também são entidades persistidas.
- O contexto autenticado é exposto pela porta `TenantScopePort` como usuário, papel de admin e `customerId`. A conta JPA se associa a um `CustomerJpaEntity`; equipamentos e ordens também se relacionam a clientes.
- A API de equipamentos aceita `customerId` como parâmetro/campo; qualquer fluxo de importação deverá resolver escopo e autorização no backend, não confiar no valor enviado pelo arquivo ou pelo cliente web.

Esses fatos descrevem a estrutura encontrada antes da implementação. A fronteira de tenant foi decidida pelo usuário e revalidada pelo Designer; contratos de importação continuam sem aprovação.

## Requisitos para planejamento

1. Um caminho de início rápido deve permitir usar o sistema com dados novos/prioritários antes de migrar todo o histórico.
2. A empresa deve selecionar entre clientes, equipamentos, ordens de serviço e vendas. Clientes são pré-requisito para importar equipamentos, OS ou vendas; dependências devem ser explicadas na prévia.
3. Aceitar `.xlsx` e `.csv`. Antes da gravação, mostrar prévia por grupo e validação de cabeçalhos/linhas; emitir relatório por linha para erros, duplicados e vínculos ambíguos.
4. O caminho histórico deve ter prazo/etapa visíveis, mas a duração e o que acontece ao fim desse prazo ainda não foram definidos.
5. Operações repetidas/reiniciadas precisam ter comportamento seguro, com idempotência, prevenção de registros duplicados e possibilidade clara de recuperação/desfazimento a avaliar.
6. A importação deve manter isolamento por empresa e as regras atuais de autorização; o backend deve derivar o escopo autenticado e validar os vínculos de cada grupo.
7. Excel (`.xlsx`) e CSV foram escolhidos como formatos iniciais. Limites de tamanho/linhas e política para persistir ou descartar o arquivo original continuam decisões técnicas para o Designer propor antes da implementação.
8. Não inventar regras regulatórias, periodicidade técnica ou transformação de dados que o usuário não aprovou.

## Catálogo inicial decidido

- Clientes e contatos da carteira.
- Equipamentos e detalhes específicos por tipo (vencimentos fazem parte dos dados do equipamento; não são grupo separado nesta importação inicial).
- Ordens de serviço e histórico de resultados.
- Vendas.

Evidências/anexos não fazem parte do catálogo inicial. Equipamentos, OS e vendas dependem de clientes existentes/importados no mesmo tenant. OS que referenciam equipamentos dependem do equipamento correspondente. A prévia deve explicar esses vínculos e rejeitar ambiguidades até resolução explícita.

## Decisão humana registrada no Noventa

**Pergunta:** quais grupos de dados devem estar disponíveis para migração?  
**Opções registradas:** (A) ativos e vencimentos primeiro, histórico depois; (B) incluir OS/evidências desde a etapa inicial; (C) deixar a empresa escolher cada grupo, validando as dependências.  
**Resposta confirmada:** C — deixar a empresa selecionar cada grupo de dados.  
**Execução/tarefa:** `TASK-1C557D36` / `T1`.  
**Implicação:** a interface precisa explicar dependências e permitir seleção/ordenação segura; o catálogo final de grupos continua pendente de inventário e revisão de design. Essa escolha não define formato, limites, prazo, tratamento de duplicados ou rollback.

## Decisões adicionais de produto (respostas diretas no chat)

- **Formato inicial:** Excel (`.xlsx`) e CSV.
- **Grupos selecionáveis:** clientes, equipamentos, ordens de serviço e vendas; evidências ficam fora do catálogo inicial.
- **Duplicados e vínculos ambíguos:** mostrar prévia e relatório por linha; não sobrescrever registros automaticamente.
- **Dependências propostas para checkpoint do Designer:** equipamento, OS e venda dependem de cliente; OS que referenciam equipamento dependem desse equipamento. Vínculos ambíguos devem ser resolvidos explicitamente.
- **Registro operacional:** essas respostas foram dadas diretamente pelo usuário nesta conversa; não alegar confirmação interativa registrada pelo CLI Noventa para elas.

## Decisão humana sobre a empresa assinante/tenant

**Pergunta:** como representar cada empresa assinante no modelo de tenant?  
**Resposta confirmada:** criar uma entidade própria para a prestadora assinante e manter `Customer` como carteira de clientes atendida.  
**Execução/tarefa:** `TASK-1C557D36` / `T3`.  
**Registro:** resposta do usuário registrada pelo Noventa após confirmação interativa `CONFIRM TASK-1C557D36 T3`.  
**Implicação:** futuras propostas de API, persistência e autorização devem derivar o tenant autenticado pela prestadora; `customerId` representa um cliente dessa carteira, não a fronteira da assinatura. Isso não autoriza implementação nem define a migração de dados existentes.

## Critérios de aceite da importação (submeter ao gate do Designer)

- Uma empresa consegue começar a usar o Previx com um conjunto inicial de dados sem concluir a migração de todo o histórico.
- A empresa pode enviar CSV ou `.xlsx` e selecionar os quatro grupos confirmados.
- A empresa entende dependências entre clientes, equipamentos, OS e vendas e escolhe como resolver vínculos ausentes ou ambíguos.
- A prévia sinaliza erros, possíveis duplicados e conflitos antes de gravar; nenhum registro existente é sobrescrito automaticamente.
- A execução informa resultado por linha/grupo e respeita o tenant autenticado.
- Repetir uma etapa não cria registros duplicados nem mistura dados entre escopos.
- Falhas deixam claro o que foi importado, o que não foi e como recuperar ou corrigir.
- Há um prazo de migração histórico visível, cuja semântica (lembrete, suporte, encerramento ou outro efeito) será decidida antes da implementação.

## Métricas propostas

Definir baseline antes do rollout. Candidatas: tempo até primeiro valor; taxa de configuração iniciada/concluída; grupos importados com sucesso; erros e duplicados por lote; retomada após erro; retorno semanal por empresa; retenção por coorte em 30/60/90 dias. São métricas propostas, não telemetria já confirmada no produto.

## Riscos e perguntas em aberto

- Mapeamento de cabeçalhos/campos por grupo e versão de template para CSV/XLSX.
- Limites de tamanho/linhas, codificação, datas e tratamento de fórmulas em planilhas; retenção ou descarte do arquivo original.
- Política técnica de idempotência, lote parcial/atômico, retomada e rollback.
- Como representar vínculos ausentes e ambíguos sem correspondência silenciosa.
- Atomicidade por lote versus importação parcial, rollback, idempotency key e recuperação de um lote parcialmente aplicado.
- Proteção de dados pessoais, fórmulas maliciosas em exportação de erros, parsing de arquivo e rate/size limits.
- O significado do prazo de migração e quem recebe lembretes/suporte após a data limite.
- O prazo histórico e qualquer efeito após a data limite seguem fora da implementação da importação.

## Fora do escopo da implementação autorizada

Cadastro público, cobrança/assinatura, provisionamento self-service de novos tenants, acesso de superadmin global, importação de evidências e sobrescrita automática ficam fora desta etapa. A fundação tenant-scoped/backfill foi aprovada pelo Fixer T15 e o checkpoint de importação pelo Designer T17. O Builder permanece bloqueado até a confirmação operacional das três respostas do chat no Noventa.
