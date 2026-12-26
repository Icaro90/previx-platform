# Specification

## Solicitação original
Adicionar à Previx gestão para prestadoras de serviços de hidrantes, mangueiras de incêndio e válvulas, incluindo inventário, inspeções, ensaios aplicáveis, histórico, vencimentos e ordens de serviço; sem alterar registros atuais de extintores.

## Requisitos confirmados
- Foco é a empresa prestadora (carteira de clientes, execução em campo/oficina, comercial e histórico); não criar portal de autoatendimento para proprietário/estabelecimento.
- Cadastrar ativos individualmente e vinculá-los a cliente, estabelecimento/local e identificação/localização física, suportando pesquisa e filtros por família, estado e próximos vencimentos.
- Registrar inspeção/manutenção como evento imutável de histórico com data, responsável, resultado, notas, evidências anexas/fotos e próximas datas quando aplicável.
- Mangueira: registrar identificador individual, fabricante/modelo, tipo/diâmetro/comprimento, fabricação, uniões/estado, inspeções e ensaio hidrostático quando executado; guardar resultado/documento e próxima data como evidência, sem presumir automaticamente intervalo nacional.
- Hidrante/mangotinho: permitir cadastro de sistema/ponto e componentes relevantes (ex. local, número, abrigo, válvulas, mangueira, esguicho) e registro de inspeção/aceitação/manutenção/ensaio conforme escopo contratado. Não pretender substituir projeto, dimensionamento hidráulico nem laudo de conformidade.
- Válvula: identificar categoria/tipo, modelo/fabricante, localização e estado operacional; registrar inspeção, acionamento/estanqueidade/pressão se feito, intervenção, peça substituída e evidências.
- Reaproveitar OS e vínculos de cliente já existentes apenas mediante contrato compartilhado validado pelo Designer; preservar API, dados e comportamento de extintores.
- Cadências e checklists devem ser configuráveis, datados e associados a jurisdição/referência/versão; lançamento de regra deve guardar a fonte. Não chamar o sistema de certificação legal e não preencher um calendário regulatório nacional fictício.
- Busca, lista, criação/edição de cadastro, detalhe/histórico, inclusão em OS e alertas de vencimento compõem o fluxo de operação da prestadora.

## Fatos externos e limites
- Goiás NT-22/2025 descreve condições para dimensionamento, instalação, manutenção, aceitação e manuseio de sistemas de hidrantes/mangotinhos (fonte estadual; aplicabilidade é jurisdição-dependente): https://normas.bombeiros.go.gov.br/nt-22/ (consultado em 2026-12-26).
- CBMERJ publica NT 2-02:2019 de hidrantes/mangotinhos, atualizada pela Portaria CBMERJ 1317/2025: https://www.cbmerj.rj.gov.br/wp-content/uploads/2026/01/NT_2-02_alterada-pela-Portaria-1317_2025.pdf (consultado em 2026-12-26). A norma estadual pode informar configuração de referência, não requisito nacional.
- Inmetro informa que a Portaria 547/2022 trata da certificação de mangueiras novas e não inclui inspeção, manutenção ou teste hidrostático periódico: https://www.gov.br/inmetro/pt-br/acesso-a-informacao/perguntas-frequentes/avaliacao-da-conformidade/mangueiras-de-incendio/a-inspecao-manutencao-e-ou-teste-hidrostatico-periodico-de-mangueiras-de-incendio-fazem-parte-do-escopo-da-portaria-inmetro-ndeg-148-de-13-de-marco-de-2015 (consultado em 2026-12-26).
- Manual federal da Anvisa cita NBR 12779 e ciclos de 6 e 12 meses para mangueiras, mas é material antigo e contextual a estabelecimentos assistenciais; não serve para configurar uma regra de produto universal: https://www.gov.br/anvisa/pt-br/centraisdeconteudo/publicacoes/servicosdesaude/publicacoes/manual-seguranca-contra-incendio-em-estabelecimentos-assistenciais-de-saude.pdf (consultado em 2026-12-26).
- Referências ABNT são protegidas/licenciadas; não reproduzir checklists ou texto normativo. Consultar edição atual autorizada quando a implementação depender do teor específico.

## Decisões e dúvidas
- Hipótese de design pendente: cadastro parte de um ativo/equipamento comum, com extensões específicas por tipo; aguarda contrato comum do Planner principal.
- Pergunta de regra: qual estado/UF inicial deve alimentar referências configuráveis? Até resposta, cadências ficam sem default regulatório e o operador pode registrar datas conforme ordem/contrato.
- Pergunta técnica que o Designer precisa resolver: modelar hidrante como sistema com vários pontos/componentes, ponto de hidrante como unidade rastreável, ou suportar ambos com hierarquia; e como OS atual aceita múltiplos itens/ativos.
- Válvulas: tipos e ensaios não foram especificados. Ficha deve ser extensível e documentar procedimentos selecionáveis pela prestadora, não codificar uma lista normativa fechada.

## Critérios de aceite propostos
- Cada ativo tem cliente/local, identificação única editável, família, dados técnicos, status, anexos, datas e histórico; vínculo inválido/inexistente é rejeitado.
- Lista filtra tipo, status, cliente e período de vencimento; detalhe mostra eventos em ordem cronológica.
- Criar/editar ativos e registrar eventos não quebra endpoints, telas, testes ou dados de extintores existentes.
- Evento inclui método/tipo de trabalho, resultado, data, executor, observação e evidência, além de campo de data futura apenas quando informada pelo responsável.
- Operações de cadastro/histórico ficam vinculáveis a uma OS usando o contrato que o Designer aprovar.
- Frontend React mantém organização por tema; backend Java continua hexagonal e domínio não importa Spring/JPA.
- Testes cobrem validação, persistência, autorização e regressão. Build/testes são rodados pelo Fixer independente.
- UX deixa visível que uma data é definida pelo usuário/referência e qual fonte/versão dá suporte, sem claim genérico de conformidade.
