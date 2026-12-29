# Designer review — Migração faseada

## Resultado do checkpoint

**Alterações e decisões necessárias antes de qualquer implementação.** O trabalho atual é planejamento; não foram alterados código, APIs ou banco. A decisão confirmada pelo usuário foi permitir que a empresa selecione cada grupo de dados.

**Decisão de tenant confirmada depois do checkpoint:** o usuário escolheu criar uma entidade própria para a prestadora assinante e manter `Customer` como carteira atendida (Noventa `TASK-1C557D36`/`T3`). A recomendação de distinguir tenant de cliente foi aceita. O próximo Designer deverá detalhar a mudança arquitetural e de dados antes de qualquer Builder; esta escolha não inicia implementação.

## Fluxo recomendado

1. Mostrar o catálogo de grupos separadamente, com dependências visíveis antes da seleção. Se ordens de serviço ou evidências dependerem de clientes/equipamentos, explicar isso e pedir confirmação explícita; não adicionar grupos silenciosamente.
2. Antes de importar, permitir mapear colunas e relacionar registros existentes, com uma prévia por grupo. A prévia deve distinguir pronto para importar, precisa de mapeamento, duplicado e inválido.
3. Exibir progresso e resultado por grupo/lote, com opção de retomar depois. Uma falha em um grupo não deve ocultar o resultado dos outros grupos já processados.
4. Mostrar o prazo de migração sem presumir bloqueio, eliminação de dados ou perda de acesso após a data. O efeito do prazo permanece decisão de produto.
5. Fazer piloto com dono e usuário administrativo de baixa maturidade digital; validar linguagem, entendimento de dependências e tempo para concluir a primeira etapa.

## Evidência local e risco arquitetural

- `TenantScopePort` fornece `username`, `admin` e `customerId`; o adapter resolve o escopo de usuário a partir da conta autenticada e retorna `customerId = null` para ADMIN.
- `UserAccountJpaEntity` associa a conta a `CustomerJpaEntity`; o modelo encontrado não representa explicitamente uma empresa prestadora/assinatura como tenant separado. `Customer` também aparece como cliente da operação de serviços.
- Endpoints atuais recebem `customerId` em alguns contratos. A importação não pode confiar em IDs do arquivo ou do navegador para decidir a empresa proprietária; cada vínculo deve ser validado no backend.

**Decisão registrada:** separar a empresa prestadora/assinante como tenant e manter `Customer` como cliente dela. Antes de desenhar contratos finais, o Designer da implementação deverá propor a transição de entidades, contas e dados existentes, sem reutilizar `customerId` de cliente como fronteira do tenant.

## Requisitos técnicos para a próxima etapa

- Resolver tenant/empresa autenticada no backend; validar que todos os registros de um lote pertencem ao mesmo tenant, inclusive relações entre clientes, equipamentos, OS e anexos.
- Definir lote e estado durável antes do processamento assíncrono ou retomável; estabelecer idempotência, fronteira transacional por grupo/lote e recuperação de falha parcial.
- Definir se arquivo original é mantido e por quanto tempo; aplicar limite de tamanho/linhas, parsing seguro, acesso restrito, auditoria e descarte explícito.
- Tratar fórmulas em relatórios exportados de erro, datas/encoding e correspondência de duplicados. Não usar correspondência aproximada silenciosa.
- Antes de incluir evidências, verificar configuração e suporte do armazenamento binário; não inferir que anexos podem ser reconstruídos a partir dos dados atuais.

## Questões que continuam abertas

- A escolha de grupos é confirmada, mas o catálogo, dependências e ordem segura de cada grupo precisam ser inventariados.
- O significado do prazo de migração, o formato (CSV/XLSX), limites, tratamento de duplicados, rollback e retenção de arquivos não foram decididos.
- A decisão de identidade do tenant está tomada; a transição arquitetural/material, contratos de API, persistência e alteração de isolamento ainda exigem revisão específica antes da implementação.

## Pesquisa externa

Não foi necessária para este checkpoint: as questões são sobre o modelo e o contrato existentes no repositório. Não há afirmação de conformidade normativa.
