# Designer review — Alarmas de incêndio e iluminação de emergência

**Execution:** `TASK-23DEDB0E` · **Checkpoint:** `T3` (a CLI também gerou o checkpoint automático `T2`; Planner notificado da duplicidade) · **Data:** 2026-12-26

## Resultado

**Ajustes necessários; Builders permanecem bloqueados pelo contrato compartilhado.** O escopo por família faz sentido, mas os módulos não podem introduzir uma segunda identidade de equipamento ou contornar o vínculo singular da ordem atual. O contrato da execução `TASK-7FBE3B95` precisa ser aprovado e expor extensões das famílias antes de liberar os Builders `T4` e `T6`.

## Arquitetura e contrato

- Usar o identificador de equipamento comum como raiz de cada item e manter registros de família em módulo próprio ou extensão formalmente definida pelo Designer comum. Não decidir entre subtipo JPA e tabela de extensão por conta própria; isso pertence ao contrato base.
- Incluir agrupamento opcional (sistema/setor/circuito ou relação pai-filho) além de `customerId`, localização, tipo, status e fabricante/modelo/série. Centrais, detectores, sensores, acionadores e avisadores podem integrar um sistema; luminárias/blocos podem depender de uma fonte ou circuito. O vínculo é opcional para itens autônomos; cada componente continua individualmente endereçável e recebe seu próprio resultado de serviço.
- Evento por item deve incluir `equipmentId`, tipo de atividade, data/hora da observação, executor opcional, resultado/estado observado, achados, recomendação e próxima data opcional. Preservar eventos anteriores. Se uma OS atingir vários componentes, criar um resultado por equipamento; não guardar apenas um “resultado geral” da visita.
- Alarmes: campo de tipo/função do componente; área/setor e identificadores de circuito/loop/endereço como opcionais. Evento deve capturar estímulo ou ponto verificado, resposta esperada e observada e ocorrência/falha de sinalização, sem fixar um checklist universal.
- Iluminação: tipo de solução (autônoma, centralizada ou outro), estado da alimentação/transferência ao modo emergência e retorno, bateria como componente/dados de bateria (tecnologia, fabricante/código, instalação e vida informada, quando disponíveis), duração observada de ensaio, falha/achado e substituição. Medição de autonomia/iluminância deve ser dado observado opcional; critério de aprovação depende de escopo/referência configurada.
- Não declarar dispositivo “conforme” por ausência de defeito. Estado operacional e resultado de atividade são fatos observados e devem ficar separados de obrigação/regra externa.
- Calendário: próximo prazo opcional; se configurado, manter origem (fabricante/manual, contrato, regra interna ou referência jurisdicional), órgão/UF, código/edição/data e limite/escopo conforme forem conhecidos. Não aplicar preset genérico nacional.
- UX: telas por tema de negócio com lista filtrável por cliente/local/sistema/status/data e detalhe com linha do tempo. Formulário oferece os campos específicos após escolher família/tipo. Em operação em lote, exigir uma disposição/resultado separado por componente e permitir registrar não testado, indisponível ou falha sem converter tudo em sucesso.

## Pesquisa regulatória

Consultadas em 2026-12-26. As publicações abaixo demonstram escopo estadual e necessidade de vigência por UF, mas não justificam calendário universal de manutenção para os clientes da prestadora. Não foi consultado o inteiro teor autorizado das normas ABNT citadas e não se deve reproduzir requisitos proprietários como checklist de produto.

- [CBMGO NT-19 — Sistemas de Detecção e Alarme](https://normas.bombeiros.go.gov.br/nt-19/) e [catálogo oficial do CBMGO](https://www.bombeiros.go.gov.br/legislacao-aplicavel): referência estadual de Goiás; sustenta a organização do cadastro por componentes do sistema (central/painel, detectores, acionadores, avisadores), sem generalizar exigências para outras UFs.
- [CBMGO NT-18 — Iluminação de Emergência](https://normas.bombeiros.go.gov.br/nt-18/): Goiás adota referência complementar de iluminação; suporta distinguir sistema e forma de alimentação, sem usar seus critérios como regra nacional.
- [CBMERJ — Notas Técnicas](https://www.cbmerj.rj.gov.br/notas-tecnicas/): catálogo oficial lista NT 2-07 (alarme) e NT 2-06 (iluminação). Deve-se confirmar documento/ato vigente para cliente do RJ na etapa de presets.
- [CBMMG — Normas técnicas](https://bombeiros.mg.gov.br/normastecnicas.html): catálogo lista IT 13 de iluminação, referência e emendas específicas de MG.
- [Fundação Biblioteca Nacional — Manual de Gestão Patrimonial](https://www.gov.br/bn/pt-br/acesso-a-informacao-2/institucional/portarias/portarias-fbn-2023/portaria-fbn-no-088-de-09-de-novembro-de-2023-manual-de-gestao-patrimonial-de-bens-imoveis-fbn.pdf): fonte administrativa institucional, adequada como exemplo de registro patrimonial, não como norma geral de periodicidade.

## Ação com Planner responsável

Registrei pelo Noventa uma pergunta direta em `TASK-7FBE3B95`: incluir agrupamento opcional de sistemas/pais e indicar o contrato de extensão para campos específicos. Aguardar resposta/contrato do Designer comum. Nenhuma mudança de produto foi feita.

## Mensagem para Builders

`T4` e `T6` não estão liberados. A revisão deste desenho não supera a dependência de `TASK-7FBE3B95`; seguir apenas depois da publicação do contrato comum, com ownership de arquivos de família delimitado e um endpoint/porta comum que aceite equipamento não extintor.
