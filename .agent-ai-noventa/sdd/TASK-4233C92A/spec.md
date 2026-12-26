# Análise de produto — próximas features Brasa

## Objetivo
Recomendar oportunidades para o MVP Brasa, focado na operação da empresa que vende, inspeciona, mantém e recarrega extintores. Esta execução é discovery e planejamento: nenhuma feature foi implementada.

## Evidência observada no repositório
- Backend `MvpApplicationService` suporta clientes, equipamento individual por OS, OS aberta/concluída, tipo amplo de serviço, técnico, data, observação e resultado. Ao concluir, atualiza datas informadas e o histórico.
- `Extinguisher` registra serial, tipo, capacidade, fabricante, cliente/local, status e últimas/próximas datas de inspeção/recarga. `ServiceOrder` não tem níveis técnicos, checklist, medições, anexos, selo, etapas de coleta/oficina/entrega, nem vários equipamentos.
- O painel já mostra vencimentos próximos/atrasados e ordens abertas; a lista de OS permite busca/filtro básico.
- Vendas são simples (tipo, quantidade, preço e data), sem orçamento, estoque, contas/nota ou cobrança.
- Frontend está organizado em `frontend/src/themes/{dashboard,customers,extinguishers,service-orders,sales,auth}` e `shared`; backend mantém a arquitetura hexagonal. As próximas features devem preservar esses limites.
- Autenticação está implementada; apenas ADMIN cria clientes/contas. Não há evidência de necessidade de portal do cliente ou de multiempresa nesta instalação.

## Oportunidades priorizadas

### P1 — OS de ponta a ponta e lote de equipamentos
**Dor/benefício:** hoje a OS é criada para um único extintor e vai de OPEN para COMPLETED. A prestadora precisa distinguir recebimento/coleta, execução em oficina ou campo, pronto e entregue; incluir vários itens na mesma visita/lote reduz duplicação e dá visibilidade do prazo prometido e de cada equipamento.
**Evidência:** modelo atual `ServiceOrder` contém um `Extinguisher` e dois estados funcionais; referências públicas Zenix, Fragasoft e Gestão Extintores apresentam fases de recebimento, serviço, pronto/entrega e OS com vários equipamentos/lote.
**Tamanho:** grande (L). **Dependências:** decidir se OS representa visita, lote ou serviço por extintor; manter eventos individuais por equipamento/histórico e permitir OS de campo e de oficina. UX para transições e datas prometidas. É a fundação do fluxo operacional.

### P1 — Registro técnico estruturado, rastreabilidade e comprovante
**Dor/benefício:** o campo atual de resultado livre não captura o que foi avaliado, executado ou aplicado; localizar depois a evidência e responder a cliente/fiscalização tende a exigir papel/planilha. Registrar dados técnicos por extintor/serviço, responsável, resultado, selo/código, peças e documento/fotos melhora trilha e reuso do histórico; PDF exportável pode ser fase seguinte.
**Evidência oficial:** o Portal IQ lista Portaria Inmetro 58/2022 consolidada com Portarias 314/2025 e 409/2026, informa aplicação compulsória ao serviço no escopo e aponta planilhas padronizadas do Anexo A para resultados de ensaios/medições de manutenção de 2º e 3º níveis. FAQ Inmetro lista frequências distintas por situação (incluindo ressalvas CO₂ e antecipação de nível 3). Isso justifica registrar dados por nível/tipo, mas não define por si só o formulário do Brasa.
**Padrões de mercado:** Zenix divulga checklist/fotos, técnico, peças, selo, histórico/QR e laudos; gesttAI divulga RTM/relatórios; Gestão Extintores divulga histórico, selos e relatórios.
**Tamanho:** grande (L). **Dependências:** consultar regulamento consolidado atual e, se detalhar checklist, obter acesso autorizado ao texto normativo aplicável e validação de especialista; definir dados obrigatórios, anexos/armazenamento, trilha de edição e geração/entrega de PDF. Separar os critérios por versão e contexto; não fazer promessa de certificação/conformidade automática.

### P1 — Agenda e carteira de vencimentos com follow-up comercial
**Dor/benefício:** o dashboard aponta prazos, mas não converte uma oportunidade em contato, orçamento e OS acompanháveis. Uma fila por vencido/a vencer, próxima ação e resultado do contato ajuda a prestadora a recuperar serviços e não perder renovação.
**Evidência:** o dashboard e datas já existem. Produtos do setor Zenix, Fragasoft e Gestão Extintores destacam agenda, lista de recargas, prioridades e avisos ao cliente.
**Tamanho:** médio (M). **Dependências:** janelas configuráveis e regra de criação de follow-up; canal inicial pode ser manual (telefone/WhatsApp externo), sem integração até confirmação de necessidade. Datas não devem virar prazos regulatórios universais: o FAQ Inmetro descreve exceções e regras diferentes por condição/modelo.

### P2 — Estoque operacional e consumo vinculado à OS
**Dor/benefício:** Brasa registra venda e serviço mas não sabe saldo de agente, peças ou selos/códigos, nem custo usado em OS. Movimentações ligadas à OS reduzem falta de material e melhoram custo/margem.
**Evidência:** estoque técnico, consumo de peças e controles de selo aparecem como recursos públicos em Zenix, gesttAI e Gestão Extintores. Inmetro descreve selos com QR/código alfanumérico e revisões recentes; modelo atual não tem esses objetos.
**Tamanho:** grande (L). **Dependências:** primeiro escolher catálogo/unidades, lote, perdas/ajustes, permissão e fonte dos dados de selo. Não pressupor que numeração sequencial seja exigida: FAQ atual do Inmetro diz que selo INMPAM usa elementos de segurança, QR e código alfanumérico e que aquela numeração já não é exigida.

### P2 — Orçamentos e contratos recorrentes
**Dor/benefício:** venda atual não representa proposta pendente ou manutenção recorrente, então não mede conversão/renovação. Cotação aprovada poderia virar OS sem redigitação e gerar lista de renovação.
**Evidência:** gesttAI, Zenix e Gestão Extintores divulgam orçamento, contrato/renovação e follow-up.
**Tamanho:** médio (M). **Dependências:** definir serviços/preços, validade da proposta, aprovação (link ou registro manual), recorrência e limites em cliente inativo. Integrações de e-mail/WhatsApp e nota fiscal são decisões posteriores.

### P3 — Importação/exportação e acessibilidade móvel
**Dor/benefício:** reduzir custo inicial de migrar planilhas e facilitar coleta em campo. Mercado divulga importação de clientes/equipamentos e uso móvel.
**Evidência:** Zenix e gesttAI mencionam importação; Gestão Extintores mostra uso por técnico em campo. O projeto tem aplicação React web e não possui fluxo de importação identificado.
**Tamanho:** médio (M). **Dependências:** modelo/planilha de origem, validação, duplicatas, preview e relatório de erros; acesso móvel depende de estabilizar OS e registros técnicos.

## Distinção regulatória e de produto
Referência oficial consultada: Portal IQ reporta Portaria Inmetro 58/2022 consolidada e alterada por 314/2025 e 409/2026 como vigente; o escopo inclui serviços de inspeção/manutenção e os resultados dos ensaios/medições de manutenção de níveis 2/3 devem ser anotados em planilhas padronizadas (Anexo A, segundo o resumo público). O FAQ atual do Inmetro registra intervalos que variam por caso e exceções de CO₂. Estas fontes são evidência para dar suporte a registros e configuração responsável, não uma especificação suficiente para declarar o produto conforme. Não foi consultado o texto integral ABNT NBR 12962/12274; não afirmar detalhes dessas normas.

Recursos como rastreabilidade interna por extintor/OS, fotos, agenda, cobrança, estoque, QR de consulta e assinatura são oportunidades de produto observadas em soluções comerciais; não são apresentados aqui como obrigação legal. O controle externo e a validade oficial do selo devem continuar referenciados no fluxo oficial do Inmetro, sem alegar integração automática inexistente.

## Limites e questões abertas
- Escopo continua centrado na prestadora; não presumir portal para cliente, multiempresa, faturamento fiscal, WhatsApp automático ou roteirização integrada.
- Antes de automação técnica: confirmar quais serviços e perfis o MVP pretende cobrir (campo, oficina, níveis 1/2/3, terceirização), e quem responde pelos dados técnicos.
- Para a primeira entrega recomenda-se validar com o usuário se o principal gargalo é fluxo da OS, evidência técnica/regulatória ou prospecção de vencimentos. Esse desempate muda o fatiamento do primeiro roadmap release.

## Referências consultadas (acesso em 2026-12-26)
- Portal IQ/MDIC, RTQ/RAC consolidado: https://portaliq.mdic.gov.br/requisitos/inspecao-tecnica-e-manutencao-de-extintores-de-incendio-portaria-58-2022?layout=relatorio_item
- Inmetro, prazo para recarga/manutenção: https://www.gov.br/inmetro/pt-br/acesso-a-informacao/perguntas-frequentes/avaliacao-da-conformidade/extintores-de-incendio/qual-o-prazo-para-recarga-e-manutencao-de-extintor-de-incendio
- Inmetro, rastreabilidade de selos INMPAM: https://www.gov.br/inmetro/pt-br/acesso-a-informacao/perguntas-frequentes/avaliacao-da-conformidade/selo-de-avaliacao-da-conformidade-inmpam-portaria-no-314-2025/como-o-inmetro-realizara-o-controle-de-rastreabilidade-dos-selos-emitidos-pela-cmb
- Inmetro, registro de prestadoras ativas e escopo de tipos: https://www.gov.br/inmetro/pt-br/acesso-a-informacao/perguntas-frequentes/avaliacao-da-conformidade/inspecao-tecnica-e-manutencao-em-extintores-de-incendio/como-obter-a-lista-das-empresas-de-manutencao-de-extintor-de-incendio-registradas
- Zenix, padrões de OS, rastreabilidade, agenda, documentos, estoque e vendas: https://gestaozenix.com.br/
- Fragasoft EXTINTORES, lote/estágios, lacre, avisos e certificados: https://extintores.fragasoft.com.br/
- Gestão Extintores, oficina/OS, selo e fluxo do vencimento à cobrança: https://gestaoextintores.app/
- gesttAI, módulos para extintores, RTM, estoque e agenda: https://gesttai.com.br/segmentos/extintores/
