# Relatório — Revisão de produto e UX do Previx

**Execução:** TASK-B80BEC39  
**Base observada:** `main`, commit `133f083` (27/12/2026)  
**Acesso às fontes externas:** 27/12/2026  
**Tipo:** revisão estática de produto/UX; sem alterações no sistema.

## Síntese executiva

O Previx já tem um núcleo coerente para operação contra incêndio: carteira de clientes e ativos, prazos, criação de OS, escolha de caminho de campo/oficina por item, transições com responsável, resultado técnico, evidências e histórico. O maior ganho provável não é adicionar imediatamente mais módulos; é tornar essas partes um percurso operacional mais legível e fechar o elo “prazo → ação → OS → resultado → próxima data/histórico”.

Há três oportunidades prioritárias: (1) dar ao usuário uma fila acionável de vencimentos por família e cliente, com ligação visível à ação seguinte; (2) reduzir a carga de acompanhamento de uma OS que hoje é mostrada numa tabela larga com vários conceitos por item; (3) esclarecer a fronteira entre “Extintores” e “Equipamentos” para que uma pessoa saiba onde cadastrar, acompanhar prazo e ver histórico. São recomendações para validar, não mudanças aprovadas.

## Inventário de páginas e jornadas

| Área | Evidência no frontend | Papel no percurso | Questão UX a avaliar |
|---|---|---|---|
| Login e acesso | `frontend/src/themes/auth/Login.jsx`; `InvitationAdmin.jsx`; `app/App.jsx` | Entrar, primeiro acesso, solicitar reset e operar fila ADMIN | Fluxo é manual: administrador entrega tokens fora do sistema. Confirmar se orientação e estado pendente bastam para equipe real. |
| Visão geral | `themes/dashboard/Dashboard.jsx` | Resumo, vencimentos próximos, ordens recentes e atalhos | A métrica de vencimento usa extintores; a carteira geral inclui outras famílias. A ação “Ver extintores” também encaminha somente para esse módulo. Validar recorte e rótulos. |
| Clientes | `themes/customers/Customers.jsx`, `CustomerModal.jsx` | Carteira e edição/status do cliente | Lista concentra contatos/endereço/status; verificar se localização por unidade e descoberta dos ativos/OS do cliente são frequentes. |
| Extintores | `themes/extinguishers/Extinguishers.jsx`, `ExtinguisherModal.jsx`, `HistoryModal.jsx` | Cadastro especializado, datas de inspeção/recarga e histórico | Sobreposição percebida com a página genérica “Equipamentos”; manter especialização, mas explicitar a relação. |
| Equipamentos e famílias | `themes/equipment/Equipment.jsx`, `themes/hydrants/HydrantFamilyPanel.jsx`, `themes/fire-alarms/FireAlarms.jsx`, `themes/emergency-lighting/EmergencyLighting.jsx` | Carteira mult família, grupos, cadastro/serviços | Navegação distribui famílias em destinos próprios e também agrega ativos em Equipamentos; conferir se o usuário entende hierarquia e onde executar tarefa comum. |
| Vencimentos | `themes/due-portfolio/DuePortfolio.jsx` | Consulta por família, cliente e situação; mostra atividade, resultado, origem e data | É o melhor candidato para ser fila de trabalho central; confirmar se filtros, ordenação e ação a partir da linha levam ao próximo passo sem troca de contexto. |
| Ordens de serviço | `themes/service-orders/ServiceOrders.jsx`, `OrderModal.jsx` | Criar OS, escolher itens, serviço e campo/oficina; seguir progresso | Criação pergunta caminho operacional para cada equipamento; a tabela apresenta resumo e controles por item. Verificar esforço com ordens de vários itens e em celular. |
| Transição, conclusão e evidências | `WorkflowTransitionModal.jsx`, `CompleteOrderModal.jsx`, `ServiceOrderEvidencePanel.jsx` | Registrar etapa, responsável, resultado, próximas datas e arquivos | Já há registros úteis e estados como falhou/não testado/indisponível. Avaliar ordem dos passos, campos obrigatórios e como a evidência se relaciona com cada item/resultado. |
| Vendas | `themes/sales/Sales.jsx`, `SaleModal.jsx` | Registrar venda e consultar histórico | Página trata vendas como registro simples; validar se é adequada ao objetivo atual e se deve se conectar a cadastro de equipamento/cliente sem duplicação. |
| Administração | `themes/auth/InvitationAdmin.jsx` | Convites e resets manuais, restritos ao admin | Explorar clareza de fila, expiração e transferência segura dos tokens com operadores. |

## Jornadas ponta a ponta mapeadas

1. **Entrada na operação:** login → visão geral → abrir OS ou cadastro rápido. A aplicação busca clientes, extintores, equipamentos, OS e vendas na entrada do workspace (`App.jsx`).
2. **Ativo vencendo:** painel/dashboard (extintores) ou carteira de vencimentos mult família → escolher família/cliente/status → localizar data registrada → potencialmente criar OS. A ligação acionável dessa linha com a OS é ponto a validar.
3. **Novo serviço:** dashboard/OS → escolher cliente → selecionar equipamentos → definir atividade e caminho campo/oficina por item → responsável/notas → criar OS.
4. **Execução e passagem:** abrir OS → transitar etapa operacional (responsável quando exigido) → registrar conclusão técnica por item, resultado e datas → anexar/consultar evidência → histórico do equipamento. O modelo por item é rico; o risco UX é dispersar o trabalho entre controles e modais.
5. **Comercial:** dashboard/atalho ou página Vendas → escolher cliente e registrar venda. Ainda não foi observada uma ligação de venda para ativo ou serviço em OS.
6. **Acesso de equipe:** ADMIN gera convite/reset → compartilha token externamente → usuário define senha ou retorna ao login. Não presumir que automação de e-mail/implantação esteja pronta.

## Achados priorizados

### P1 — Transformar vencimento em trabalho acionável de ponta a ponta
**Evidência:** `Dashboard.jsx` agrega vencidos/próximos e lista 8 datas; botão “Ver extintores” leva para o cadastro especializado. `DuePortfolio.jsx` cobre 9 famílias e filtros de vencido, até 30 dias e futuro, mas esta página não aparece no cartão principal de vencimentos nem nas quick actions do dashboard.  
**Impacto esperado:** alto; aproxima descoberta de oportunidade/risco da próxima ação da equipe e torna famílias não extintoras visíveis no mesmo modelo mental.  
**Confiança:** alta na diferença estrutural; média no impacto sem observação de usuários.  
**Recomendação:** testar dashboard com carteira total por família e estados vazios; em uma linha de vencimento oferecer navegação ao ativo/cliente e uma ação contextual de planejar OS, preservando confirmação e regras existentes. Não automatizar OS ou datas por inferência.  
**Critério futuro:** pessoas completam “encontrar vencido e iniciar atendimento para ele” sem procurar em módulos; medir tempo, erros de seleção e proporção de vencimentos com próximo passo definido.

### P1 — Tornar o progresso de OS compreensível sem exigir leitura de tabela larga
**Evidência:** `ServiceOrders.jsx` dispõe busca, filtro por status/progresso e tabela com ordem/cliente, agendamento/técnico, status, resumo operacional e equipamentos/serviços; cada item exibe etapa, histórico e ações de transição/conclusão. `OrderModal.jsx` configura atividade e campo/oficina item a item.  
**Impacto esperado:** alto em operação de oficina/campo e ordens com vários itens; baixa a chance de perder a próxima ação num resumo denso.  
**Confiança:** média (estrutura confirmada, uso real desconhecido).  
**Recomendação:** avaliar uma visualização de fila por etapa (ex.: recebida, em execução, pronta/entregue) ou cartões/resumo expandível por OS, mantendo tabela como alternativa para consulta. Tornar visível um “próximo passo” por item. Prototipar antes de comprometer arquitetura, pois o fluxo técnico tem múltiplas variantes.  
**Critério futuro:** técnico/operador identifica OS atrasada ou sem próxima ação e executa a transição correta, em desktop e celular, com menos busca/expansão.

### P1 — Alinhar “Extintores” e “Equipamentos” na navegação e nos conceitos
**Evidência:** ambos são itens de primeiro nível em `App.jsx`. Extintores têm tela específica e duas datas; Equipamentos representa famílias como extintores, hidrantes, mangueiras, válvulas, alarmes e iluminação, incluindo grupos e histórico. Dashboard e cadastro de OS também têm atalhos específicos para extintores enquanto OS é alimentada por ativos gerais.  
**Impacto esperado:** médio/alto; pessoa pode não saber onde cadastrar ou consultar um extintor, e o mesmo ativo pode parecer pertencer a duas telas.  
**Confiança:** média; duplicidade funcional real precisa ser comparada com os dados e tarefas típicas.  
**Recomendação:** antes de fundir telas, estabelecer um glossário e testar árvore de navegação/tarefas: “ativos/ equipamentos” como carteira geral com filtros por família, e “Extintores” como atalho especializado pode ser opção; também pode ser justificável manter ambos se o uso e os dados especializados forem diferentes. O Designer deve revisar a consequência sobre fluxo/arquitetura.

### P2 — Agrupar funções por intenção operacional, não ampliar o menu sem sinal de prioridade
**Evidência:** menu possui visão geral, clientes, extintores, equipamentos, três destinos de família, OS, vencimentos e vendas; ADMIN vê ainda Usuários. Isso são dez itens de operação antes de administração (`App.jsx`).  
**Impacto esperado:** médio; menus longos podem aumentar tempo de descoberta, especialmente em telas pequenas. Não foi verificado visualmente que o menu quebra após as alterações responsivas já incorporadas.  
**Confiança:** média.  
**Recomendação:** testar agrupamentos de navegação por tarefas: carteira (clientes/ativos), operação (vencimentos/OS) e comercial (vendas), mantendo itens acessíveis em mobile. Não retirar capacidade nem adicionar submenus sem teste de descoberta.

### P2 — Preservar o bom modelo de histórico e clarificar evidência por item
**Evidência:** conclusão por item solicita resultado técnico e observações; transição coleta responsável pela passagem e nota; painel de evidências permite anexar/descrever/baixar arquivos. `CompleteOrderModal.jsx` inclui aprovado/falhou/não testado/indisponível e datas.  
**Impacto esperado:** alto para rastreabilidade técnica; há boa base já implementada.  
**Confiança:** alta sobre existência dos campos, média sobre aderência à execução.  
**Recomendação:** preservar separação entre estado de passagem operacional, resultado técnico e arquivo. No próximo estudo, observar se técnico sabe em que nível está anexando arquivo (OS ou item), e explicitar esse vínculo; não mudar sem confirmar regra de negócio/documental.

### P2 — Deixar a jornada de acesso manual explícita e com confirmação de operação
**Evidência:** `Login.jsx` comunica que token é entregue pelo administrador fora do sistema. `InvitationAdmin.jsx` apresenta token de uso único apenas no momento de geração e fila para reset/primeiro acesso.  
**Impacto esperado:** médio: confusão e suporte se o novo usuário espera e-mail.  
**Confiança:** alta na experiência codificada; frequência desconhecida.  
**Recomendação:** testar mensagem e estado da tarefa admin (gerado/copiar/entregue/expira) e informar o canal de repasse esperado sem revelar token novamente. Integração de e-mail não é recomendada automaticamente, pois depende de infraestrutura ainda não estabelecida.

## Referências e comparação competitiva

Comparação de páginas oficiais públicas, acessadas em **27/12/2026**. “Anunciado” quer dizer texto do fornecedor, não capacidade testada. Dados de demo não são registros reais.

| Referência | Padrão divulgado/observável na página | Relevância para Previx | Limite da evidência |
|---|---|---|---|
| [gesttAI — Extintores e Segurança](https://gesttai.com.br/segmentos/extintores/) | Posiciona orçamento → OS → memorial/RTM e integra atividades a módulos comerciais/administrativos. | Inspiração para reduzir redigitação e conectar operação a serviço comercial, só se isso for objetivo. | Página de segmento/marketing; integração e cobertura do fluxo não foram verificadas dentro do app. |
| [ExtintorWeb](https://extintorweb.com.br/site/) | Publica fluxo orçamento → pedido → retirada/OS → oficina, cita busca por código de barras, lotes/selos e emissão fiscal/financeiro. | Lote e procura rápida de ativos são sinais fortes de jornada de oficina especializada. | A página lista módulos e descreve benefícios; não foi testado app nem throughput alegado. |
| [Gestão Extintores](https://gestaoextintores.app/) | Apresenta painel com vencidos, vencendo, prioridade por cliente e OS abertas; diz ter telas reais com dados de demonstração e uso em computador/celular. | Resume prioridades de carteira numa página; pode orientar avaliação do dashboard. | Site promocional; imagem e demo não provam comportamento real/adequação em produção. |
| [Zenix](https://gestaozenix.com.br/) | Demonstra uma simulação de extintor identificado, OS, selo, ficha, peça e laudo; descreve sequência manutenção até oficina/entrega/caixa e QR. | Boa referência narrativa para “uma OS acompanha o item”; UI pública contém simulação e dados ilustrativos explicitados. | A experiência pública é demonstração/simulação comercial, não valida o produto real. |
| [TriGestor](https://trigestor.com.br/solucoes/extintores/) | Anuncia vencimentos, agenda, histórico por item, insumos por OS e laudos; alerta WhatsApp aparece como “em breve”. | Reforça histórico individual + agenda como conceitos combinados. | Claims de página; o próprio site sinaliza WhatsApp como futuro. |
| [Fragasoft EXTINTORES](https://extintores.fragasoft.com.br/) | Mostra quadro de quatro etapas de lote, informa aviso WhatsApp preparado quando lote fica pronto, acesso em celular e computador; apresenta vídeo/demo com dados de exemplo. | Inspiração para separar fila de oficina por etapa e notificação como ação confirmável. | O texto é promocional e a transmissão automática não é feita: a página diz que abre WhatsApp com mensagem para conferir e enviar. |
| [Produttivo — manutenção de extintores](https://www.produttivo.com.br/blog/manutencao-de-extintores/) | Referência adjacente que liga OS/checklists/relatórios a funcionalidades gerais de manutenção, agenda, indicadores e satisfação. | Sugere considerar checklist configurável e planejamento recorrente quando houver evidência de necessidade. | Conteúdo/marketing de plataforma genérica; não prova que essas funcionalidades sejam adequadas para Previx ou específicas da conformidade de extintores. |

**Padrões que se repetem nas páginas:** tratar vencimentos e retorno do cliente como uma fila prioritária; manter identidade/histórico por equipamento; representar explicitamente etapas da oficina; aproveitar a mesma OS ao longo da passagem e documentação; usar celular para o técnico. Esses pontos combinam com partes já existentes do Previx. O espaço de melhoria é coerência e ação entre telas, não a cópia visual/funcional de um fornecedor.

## O que manter

- Modelo de OS com escolhas por item e caminho operacional de campo/oficina; não simplificar removendo situações reais distintas.
- Distinção entre andamento operacional e resultado técnico do equipamento.
- Histórico por equipamento, resultado explícito, datas registradas e evidência documental.
- Carteira mult família e filtros próprios para vencimentos; isso amplia o escopo além de extintores.
- ADMIN separado para ações administrativas, enquanto acessos de operação permanecem simples.
- Itens do menu e tabelas como baseline até a avaliação em dispositivos/tarefas comprovar fricção; a análise de código não prova quebra visual.

## Decisões e hipóteses para o usuário

1. **Escopo do indicador principal de vencimento:** o dashboard deve priorizar somente extintores (hoje o dado do dashboard é extintor) ou refletir o portfólio contra incêndio inteiro? Recomendação: convergir para o portfólio total se a carteira mult família fizer parte da operação diária; exibir claramente denominadores/famílias para não misturar métricas.
2. **Navegação de ativos:** prefere manter um módulo especializado “Extintores” ao lado da carteira geral “Equipamentos”, ou quer explorar uma carteira única com filtro/atalho de extintores? Não escolher sem entender diferença real de cadastro/relatório.
3. **Trabalho com OS:** a principal unidade de acompanhamento é lote/ordem na oficina ou item de equipamento em campo? O Previx atual permite ordens com múltiplos itens/caminhos. Essa resposta determina se uma fila visual por etapa é prioritária.
4. **Objetivo comercial:** vendas registradas devem continuar como controle simples ou a próxima fase deve conectar orçamento/venda, ativo e OS? Recomendação: manter o escopo simples até validação de solicitação comercial e infraestrutura fiscal/financeira.
5. **Acesso de equipe:** o repasse manual de token é suficiente para a fase atual? O relatório não recomenda habilitar e-mail/infra antes da decisão e prontidão operacional.

Não há bloqueio imediato da análise por essas decisões: são escolhas para fase de protótipo/priorização. Antes de desenvolver uma mudança que afete navegação ou fluxo, registrar a resposta do usuário no Noventa.

## Próximo passo sugerido

Com o checkpoint Designer concluído, validar no Previx com 4 tarefas observáveis — localizar vencimento e iniciar atendimento, abrir OS de vários itens, transitar campo/oficina e concluir item com evidência, localizar histórico do equipamento — em desktop e celular. Usar achados do teste para decidir wireframes; não transformar automaticamente todas as recomendações em backlog aprovado.

## Checkpoint Designer concluído

O Designer revisou o relatório, plano e componentes citados e registrou **sem revisão de design aprofundada necessária para encerrar a análise**, sem pesquisa adicional ou decisão humana bloqueante. Ressalvas para implementação: atalho de vencimento pode pré-selecionar dados inequívocos, mas não inferir resultado/datas; não fundir Extintores e Equipamentos sem verificar identidade, histórico e contratos; preservar diferenças por item/campo/oficina; confirmar com produto o recorte do dashboard. Evidência: [`designer-checkpoint.md`](./designer-checkpoint.md), resposta Noventa `28a491c8-8feb-4fa6-9e7c-8edfd94a70b3`.

## Fontes no repositório

- `frontend/src/app/App.jsx` — menu, carregamento de dados, controle da sessão e composição das rotas internas.
- `frontend/src/themes/dashboard/Dashboard.jsx` — cartões, próximos vencimentos e ações rápidas.
- `frontend/src/themes/due-portfolio/DuePortfolio.jsx` — consulta multi família e filtros.
- `frontend/src/themes/service-orders/ServiceOrders.jsx`, `OrderModal.jsx`, `WorkflowTransitionModal.jsx`, `CompleteOrderModal.jsx`, `ServiceOrderEvidencePanel.jsx` — ciclo e registros da OS.
- `frontend/src/themes/auth/Login.jsx`, `InvitationAdmin.jsx` — entrada, tokens e reset manual.
- `frontend/src/themes/customers/Customers.jsx`, `extinguishers/Extinguishers.jsx`, `equipment/Equipment.jsx`, `sales/Sales.jsx` — páginas de carteira e comercial.
