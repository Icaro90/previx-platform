# Especificação — Alarmas de incêndio e iluminação de emergência para Previx

## Objetivo
Registrar itens e serviços de duas famílias para prestadoras: sistemas de detecção/alarme (detectores, sensores, acionadores, avisadores e centrais) e iluminação de emergência (luminárias, blocos autônomos, fontes/baterias e sistemas). Permitir histórico rastreável de teste, inspeção, estado funcional e manutenção.

## Requisitos de produto
- Cadastrar item ligado a cliente e localização; atributos comuns de identificação/fabricante/modelo/série/status e campos específicos por família devem ser definidos no contrato compartilhado de equipamentos.
- Alarmes: reconhecer ao menos papel/tipo do componente, área/setor/loop/endereço quando aplicável, estado e data/resultado/notas de teste ou manutenção. Não presumir que toda instalação use endereçamento/loop.
- Iluminação: distinguir tipo de solução (bloco autônomo, circuito/fonte centralizada/outro), local e estado funcional. Para baterias, guardar tecnologia/tipo, instalação/vida indicada pelo fabricante quando conhecida e resultado/data do ensaio; permitir registrar substituição como evento.
- Histórico de serviço imutável/aditivo por item, com tipo de atividade, data, executor/técnico opcional, achado/resultado, recomendação e próxima data opcional. Cada item testado deve receber seu próprio resultado/evento, inclusive em visita que trate muitos itens.
- Datas/cadências são configuráveis e com fonte/escopo/versão registráveis. Nesta entrega não há calendário legal padrão nem selo de conformidade automática.
- Listagem por família, cliente, localização, status e atividade vencida/próxima quando houver uma data configurada.
- Preservar entidades, histórico e comportamento de extintores.

## Não funcionais e arquitetura
- Backend Java/Spring em arquitetura hexagonal, domínio independente do framework/JPA, DTOs REST e persistência em adaptadores.
- Frontend React por tema de negócio e módulos compartilhados em `frontend/src/shared`.
- Entrega desses dois subsistemas não pode modificar o contrato em uso de OS/Extinguisher nem adicionar FK à entidade de extintor; aguarda contrato aditivo da feature base de equipamentos e OS em lote.

## Evidência do sistema atual
Inspeção local em 2026-12-26: domínio atual fica no pacote `...extinguisher`; `MvpUseCases.ServiceOrderInput` exige `extinguisherId`, e `ServiceOrderJpaEntity` contém relacionamento singular a `ExtinguisherJpaEntity`. `ApiDtos.ServiceOrderRequest` também exige `extinguisherId`; a UI existente expõe apenas telas de extintores e ordens. Portanto os Builders desta feature aguardam a especificação/contrato compartilhado.

## Referências regulatórias e limites
- [CBMGO NT-19 — Sistemas de Detecção e Alarme](https://normas.bombeiros.go.gov.br/nt-19/) e [listagem oficial de normas](https://www.bombeiros.go.gov.br/legislacao-aplicavel): fonte estadual e aplicável ao rito do estado de Goiás. Lista componentes e referências de projeto, mas não autoriza definir um checklist universal de prestadora.
- [CBMGO NT-18 — Iluminação de Emergência](https://normas.bombeiros.go.gov.br/nt-18/): fonte estadual de Goiás para o sistema; usa NBR 10898 como referência complementar. Os valores nela previstos não devem ser reutilizados como regra nacional.
- [CBMERJ — Notas Técnicas](https://www.cbmerj.rj.gov.br/notas-tecnicas/): lista NT 2-07 de alarme e NT 2-06 de iluminação, com atos/edições estaduais; demonstra que é necessário conferir o documento vigente por jurisdição.
- [CBMMG — Normas técnicas](https://bombeiros.mg.gov.br/normastecnicas.html): lista IT 13 de iluminação e referências complementares/alterações próprias de MG.
- [Guia de gestão patrimonial da Fundação Biblioteca Nacional](https://www.gov.br/bn/pt-br/acesso-a-informacao-2/institucional/portarias/portarias-fbn-2023/portaria-fbn-no-088-de-09-de-novembro-de-2023-manual-de-gestao-patrimonial-de-bens-imoveis-fbn.pdf) é contexto institucional e não é autoridade para estabelecer uma frequência nacional de manutenção.

Fontes consultadas em 2026-12-26. Normas ABNT integrais podem ser licenciadas/protegidas e não foram verificadas diretamente. Quando um preset/regra de compliance for necessário, primeiro perguntar UF/escopo do cliente e validar edição vigente com fonte autorizada/profissional competente. Até lá, permitir registrar resultados e prazos definidos por contrato, fabricante ou usuário, indicando origem.

## Aceite
1. Designer aprova/adapta arquitetura, eventos e integração com o contrato comum de equipamentos/OS.
2. Nenhum Builder é liberado para arquivos compartilhados de modelo, serviço ou OS antes desse contrato.
3. Implementação preserva dados e fluxo atual de extintores.
4. Cada evento distingue observação do estado/resultados e data recomendada; referências/regras configuradas têm proveniência e não se apresentam como validação legal universal.
