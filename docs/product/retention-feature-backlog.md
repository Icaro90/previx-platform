# Backlog de oportunidades para retenção

Este documento acompanha oito oportunidades de produto, suas hipóteses e o estado atual de implementação. Os itens com PR aberto já têm implementação e revisão concluídas, mas ainda aguardam integração à `main`.

## Contexto confirmado

- **Objetivo de negócio:** aumentar a quantidade de clientes assinantes, com foco especial em retenção.
- **Público-alvo:** prestadoras pequenas e médias; empresas com pouca maturidade digital são desejáveis, embora empresas mais maduras também sejam atendidas.
- **Barreiras percebidas:** preço, falta de tempo e dificuldade com tecnologia.
- **Processo atual observado pelo usuário:** planilhas, papel e WhatsApp.
- **Pessoas que usariam o sistema:** donos, administrativo e técnicos. O dono costuma ter dúvidas.
- **Primeiro valor esperado:** enxergar claramente as demandas do dia, da semana e do mês.
- **Migração:** começar com dados novos/necessários e oferecer um prazo e um caminho para migrar os dados históricos.

## Contexto do produto a validar na retomada

O repositório tem Dashboard, telas próprias para Ordens de serviço e Vencimentos e um fluxo de OS com suporte a layout responsivo. As oportunidades abaixo devem reutilizar e conectar o que já existe quando fizer sentido. Antes de cada feature, conferir o estado atual e identificar lacunas; o registro não afirma que as propostas já estão implementadas.

## Ordem recomendada para descoberta

| Ordem | Item | Motivo |
|---|---|---|
| 1 | Rotina hoje, semana e mês | É o primeiro valor explicitamente escolhido pelo usuário e dá uma âncora diária para os demais recursos. |
| 2 | Implantação e migração faseadas | Reduz o esforço inicial que hoje pode impedir empresas com pouco tempo e pouca familiaridade com tecnologia. |
| 3 | Lembretes de demandas próximas | Ajuda a trazer o usuário de volta para agir sobre trabalho existente. |
| 4 | Resumo do dono | Responde às dúvidas do dono sem exigir que ele navegue por todas as telas. |
| 5 | Histórico e comprovantes | Torna visível o valor acumulado no Previx e facilita consultas posteriores. |
| 6 | Orientação no fluxo | Reduz a necessidade de treinamento e ajuda os usuários menos experientes. |
| 7 | Serviços recorrentes e renovação | Pode transformar controles em planejamento e contato comercial; validar regras e disposição de uso. |
| 8 | Operação de campo sem conexão estável | Pode ajudar técnicos em locais sem sinal; validar frequência e custo técnico antes de investir em offline. |

## Acompanhamento das features

`Status da feature` acompanha entrega de produto: só passa a **Concluída** depois de implementada e validada. `Planejamento` acompanha o trabalho preparatório e não significa que a feature foi entregue.

| Item | Status da feature | Planejamento |
|---|---|---|
| 1. Rotina hoje, semana e mês | Implementada; PR #55 aberto | Concluído; janela móvel de 7 e 30 dias confirmada |
| 2. Implantação guiada e migração faseada | Em implementação: base tenant/backfill; importação pendente | Concluído; seleção por grupo e decisão de tenant registradas. Formato, catálogo e conflito ainda aguardam definição |
| 3. Lembretes de demandas próximas | Pendente de implementação | Não iniciado |
| 4. Resumo do dono | Implementada; PR #56 aberto | Concluído; revisão independente aprovada |
| 5. Histórico e comprovantes por cliente/equipamento | Pendente de implementação | Não iniciado |
| 6. Orientação curta no fluxo | Pendente de implementação | Não iniciado |
| 7. Serviços recorrentes e renovação | Pendente de implementação | Não iniciado |
| 8. Operação de campo com conexão instável | Pendente de implementação | Não iniciado |

Essa ordem é uma recomendação inicial baseada na conversa, não uma decisão de roadmap. Ela deve ser revista com clientes e dados de uso.

## Oportunidades

### 1. Rotina hoje, semana e mês

- **Problema:** demandas ficam distribuídas entre controles e telas, dificultando entender rapidamente o que exige atenção.
- **Proposta:** uma visão de rotina por horizonte (hoje, semana e mês) que reúna vencimentos, ordens de serviço e pendências, com prazo, responsável, cliente/equipamento e ação direta para resolver ou agendar.
- **Hipótese de valor/retenção:** se cada pessoa encontrar sua próxima ação com pouco esforço, a equipe usará o Previx para coordenar a rotina com frequência e dependerá menos de listas paralelas.
- **Recorte inicial:** integrar dados já disponíveis no Dashboard, Vencimentos e OS; filtros simples por período e responsável; estado vazio que oriente o primeiro passo.
- **Como provar:** observar empresas concluindo tarefas reais; medir retorno semanal das contas, ações concluídas na rotina e tempo até localizar a próxima demanda. Baseline ainda precisa ser definido.
- **Dependências e questões:** definir fonte de verdade, regras de ordenação/urgência, permissões por função e se a visão principal deve variar por papel. Validar o que é “pendência” e a granularidade de mês.

### 2. Implantação guiada e migração faseada

- **Problema:** cadastrar todo o histórico antes de começar pode exigir tempo e habilidade que empresas pequenas não têm.
- **Proposta:** implantação em etapas: entrada rápida com dados novos, ativos e demandas próximas; depois, importação do histórico por planilha, com mapeamento de colunas, prévia, validação, identificação de duplicados, progresso e prazo combinado para a migração.
- **Hipótese de valor/retenção:** obter valor antes de concluir uma migração completa deve aumentar a ativação e reduzir abandono no começo.
- **Recorte inicial:** roteiro curto de configuração e importação assistida de CSV/XLSX para os dados prioritários; permitir retomar etapa histórica depois. Confirmar formato e janela de migração com clientes.
- **Como provar:** medir tempo até primeiro valor, conclusão da configuração, erros/duplicados por importação e uso continuado após 30/60/90 dias.
- **Dependências e questões:** definir entidades/campos importáveis, regras para conflitos, validação e desfazer importação, limites de arquivo, proteção de dados e como o prazo de migração aparece para empresa e suporte. Decisão confirmada: criar entidade própria da prestadora assinante e manter Clientes como carteira atendida; antes de implementar, planejar a transição de `customerId`, contas e dados existentes para esse tenant. O catálogo de grupos, formato, prazo e tratamento de erros continuam pendentes. Integração com sistemas externos não está assumida.

### 3. Lembretes de demandas próximas

- **Problema:** mesmo com demandas registradas, a equipe pode não retornar ao sistema no momento certo para agir.
- **Proposta:** lembretes configuráveis para demandas próximas ou atrasadas, inicialmente dentro do produto; avaliar e-mail/WhatsApp somente depois de validar adesão, custo e consentimento.
- **Hipótese de valor/retenção:** avisos úteis podem recuperar usuários que deixaram uma tarefa pendente e evitar que o sistema seja lembrado apenas quando surge um problema.
- **Recorte inicial:** notificações internas para prazos relevantes, com frequência controlada, responsável e link para a demanda.
- **Como provar:** medir taxa de abertura/ação, demandas concluídas após aviso, desativação dos alertas e retorno semanal de usuários notificados.
- **Dependências e questões:** acordar o que conta como “próximo”, frequência e destinatários; evitar duplicidade entre alertas e rotina #1. WhatsApp é hipótese, não requisito fechado.

### 4. Resumo do dono

- **Problema:** o dono tende a ter dúvidas e pode não saber se a operação está sob controle sem revisar cada tela.
- **Proposta:** resumo curto com itens resolvidos, atrasados e decisões que dependem do dono, destacando exceções e próximas ações.
- **Hipótese de valor/retenção:** dar clareza sem exigir navegação extensa pode ajudar o dono a acompanhar e reconhecer valor recorrente.
- **Recorte inicial:** cartão ou seção no Dashboard, com contagens explicáveis e links para as listas de origem.
- **Como provar:** testar se donos conseguem responder rapidamente “o que precisa da minha atenção?”; medir visitas ao resumo e ações tomadas a partir dele.
- **Dependências e questões:** definir papéis e visibilidade, período do resumo, semântica de cada contagem e tratamento de dados incompletos. Evitar um indicador agregado opaco.

### 5. Histórico e comprovantes por cliente/equipamento

- **Problema:** comprovar o que foi feito pode exigir procurar mensagens, fotos e documentos em locais diferentes.
- **Proposta:** linha do tempo consolidada por cliente e equipamento com serviços, resultados, fotos/documentos e possibilidade de compartilhar um relatório apropriado.
- **Hipótese de valor/retenção:** o histórico acumulado torna o Previx útil para consultas e prestação de contas, fortalecendo o valor percebido ao longo do tempo.
- **Recorte inicial:** consulta cronológica a eventos e comprovantes já registrados, com exportação/compartilhamento básico e controle de acesso.
- **Como provar:** medir consultas e compartilhamentos, tempo para localizar evidência e relatos de uso em atendimento ao cliente.
- **Dependências e questões:** validar cobertura e qualidade dos registros, regras de acesso/privacidade, retenção de arquivos e formato do relatório. Confirmar limites da configuração atual de armazenamento de anexos.

### 6. Orientação curta no fluxo

- **Problema:** usuários com pouca familiaridade com tecnologia podem ficar inseguros sobre o que preencher ou qual passo seguir.
- **Proposta:** instruções curtas e exemplos contextuais em cadastro e conclusão de OS, com ajuda acessível sem sair do trabalho.
- **Hipótese de valor/retenção:** reduzir erros e dependência de treinamento pode tornar a adoção mais fácil para toda a equipe.
- **Recorte inicial:** identificar os dois ou três pontos de maior dúvida em observação e adicionar orientação contextual, exemplos e mensagens de erro acionáveis.
- **Como provar:** comparar sucesso de conclusão, erros e pedidos de ajuda antes/depois; testar com donos, administrativo e técnicos.
- **Dependências e questões:** conteúdo deve refletir regras de produto verificadas; não apresentar instrução regulatória como fato sem fonte e validação adequada.

### 7. Serviços recorrentes e renovação

- **Problema:** a próxima visita ou contato pode depender de controle manual e ser planejada tarde.
- **Proposta:** permitir programar recorrência e sugerir a próxima visita/contato a partir do serviço anterior, com uma lista de clientes que precisam de acompanhamento.
- **Hipótese de valor/retenção:** transformar histórico em planejamento pode apoiar o trabalho da prestadora e criar motivo para consultar o sistema regularmente.
- **Recorte inicial:** recorrência explícita e editável por cliente/equipamento/serviço, com revisão humana antes de criar a próxima OS.
- **Como provar:** medir recorrências aceitas/editadas, serviços gerados no prazo e clientes contatados a partir da lista.
- **Dependências e questões:** separar esta programação de lembretes avulsos (#3); definir regras e exceções por serviço. Não inventar periodicidade normativa ou técnica.

### 8. Operação de campo com conexão instável

- **Problema:** técnicos podem ter dificuldade de consultar ou registrar informações em locais com sinal fraco.
- **Proposta:** aprimorar a experiência móvel para consultar dados do trabalho e registrar andamento; considerar armazenamento local e sincronização offline se a necessidade for confirmada.
- **Hipótese de valor/retenção:** reduzir interrupções no campo pode melhorar a adoção pela equipe técnica e a qualidade dos registros.
- **Recorte inicial:** mapear tarefas de campo e conectividade; corrigir primeiro os gargalos móveis observados. Offline completo fica fora até validação.
- **Como provar:** testar com técnicos nos locais reais; medir falhas de registro, tempo de execução e uso em dispositivo móvel.
- **Dependências e questões:** confirmar frequência de falta de sinal, dados que precisam ficar disponíveis, resolução de conflitos, segurança do armazenamento local e custo de sincronização. O repositório já tem fluxo responsivo de OS; avaliar esse fluxo antes de propor duplicação.

## Métricas de resultado do backlog

O objetivo final é retenção. Para conectar cada iniciativa a esse resultado, estabelecer baseline e coortes antes/depois; acompanhar retenção em 30/60/90 dias, retorno semanal por empresa, tempo até primeiro valor, conclusão de tarefas e uso por papel. Esses indicadores são sugestões para validar, não telemetria cuja existência foi confirmada.

## Referências externas consultadas

- [2025 Field Service Emerging Technologies Report, p. 15](https://truecontext.com/wp-content/uploads/2025/07/2025-Field-Service-Emerging-Technologies-Report.pdf#page=15) — pesquisa setorial externa sobre capacidades móveis em operações de serviço. Serve como contexto geral, não como evidência de que a mesma prioridade ou impacto se aplicará ao Previx.
- [2023 Global Software Buying Trends Report, p. 24](https://static1.squarespace.com/static/641eae7c7e53cd6014362a73/t/64b6706b0225977950550040/2023-global-software-buying-trends-report.pdf#page=24) — contexto externo sobre relacionamento pós-compra e acompanhamento de resultados em software SMB; não prova causalidade de retenção para o Previx.

## Próxima retomada

Os itens #1 e #4 têm implementação revisada em PRs abertos. A base tenant/backfill do item #2 está em implementação; concluir a importação após definir formato, catálogo e tratamento de conflitos. Os demais itens permanecem pendentes.
