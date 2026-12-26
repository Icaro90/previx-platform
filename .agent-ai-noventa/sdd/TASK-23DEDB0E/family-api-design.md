# Designer — APIs e extensões para equipamentos contra incêndio

## Escopo
Fecha a lacuna de CRUD e persistência técnica apontada pelos módulos isolados de hidrantes/mangueiras/válvulas e alarme/iluminação. Base comum D9 continua dona de navegação/app, DTO comum, ServiceOrder, `EquipmentRegistry`, agrupamentos e timeline. Este desenho limita cada família aos seus DTOs de extensão e validação; nenhum Builder de família altera contratos compartilhados.

## Contrato sugerido
- Cadastro comum: `POST /api/equipment` recebe `customerId`, `family`, `displayLabel`, `locationDescription?` e `details` validados pela família. `PUT /api/equipment/{id}` atualiza campos comuns/extensão, com `family` imutável após persistir. `GET /api/equipment/{id}` retorna envelope comum mais objeto `details` tipado pelo código `family`.
- Reutilizar `GET /api/equipment` e `GET/POST /api/equipment-groups`/`PUT .../members` do D9. O backend delega dados `details` a uma porta `EquipmentFamilyExtensionStore` ou serviços de família próprios; domínio comum não importa Spring/JPA. A persistência da extensão é 1:1 ao `EquipmentId`.
- Mutação de família em item existente é proibida; apagar/zerar uma extensão por trocar seletor pode perder dados. UI mantém a família desabilitada em edição.
- Testes e inspeções continuam como `ServiceOrderItem` do D9: `activityType`, `outcome` (`APPROVED`, `FAILED`, `NOT_TESTED`, `UNAVAILABLE`), `completedAt`, `result`, `nextDate?`. Medições/observações específicas são objeto de extensão do evento daquele item, e nunca alteram a ficha técnica original do ativo sem ação de manutenção explícita.
- Campo de próxima data é informado pelo operador e opcional. Não calcular periodicidade nem declarar conformidade; configuração futura precisa guardar UF/órgão/referência/edição/escopo.

## DTOs de família (primeiro recorte; todos opcionais quando não aplicáveis)
- **Hidrante/mangotinho:** identificação de sistema/ponto e tipo, número do ponto, descrição/local, abrigo/condições e componentes presentes (mangueira/esguicho/válvulas como notas ou vínculos a EquipmentId quando cadastrados individualmente). Distinguir sistema/ponto por `EquipmentGroup`/membro, sem hierarquia implícita. Resultado de serviço registra itens checados e achados em campos observados, não checklist normativo fechado.
- **Mangueira:** identificador/serial, fabricante/modelo, tipo, diâmetro, comprimento, fabricação, união/acoplamentos e estado observável. Evento pode guardar tipo de teste, valor/medição informada, resultado e data; não gerar frequência regulatória.
- **Válvula:** tipo/categoria, fabricante/modelo, identificação/local e estado operacional. Eventos aceitam atuação, estanqueidade, pressão e peça substituída somente quando o técnico registrar; sem campos obrigatórios universais.
- **Alarme:** família já tipa detector/sensor/painel, `componentType` opcional, sistema/grupo, área, circuito/loop/endereço, fabricante/modelo/serial. Evento guarda teste realizado, resultado/achados.
- **Iluminação:** tipo/solução, área, fonte de alimentação, tecnologia/data de instalação da bateria e tempo observado de autonomia quando medido. Evento guarda teste funcional, resultado/achados e manutenção/troca de bateria. Não transformar autonomia em aprovado automático sem regra do contrato/fonte validada.

Use `details` como contrato JSON discriminado por `family` na borda REST, com DTOs/records tipados na aplicação por família (nunca persistir JSON aberto como única fonte de dados consultáveis). Validar enum e formatos na fronteira; manter todos os campos técnicos específicos opcionais nesta fase, pois escopo de serviço varia.

## Evidências/anexos
Não incluir upload/armazenamento binário de foto/PDF nesta etapa. Repositório atual não tem infraestrutura de storage, nem decisão de retenção, acesso, tamanho, backup ou remoção. O evento aceita texto de achados/resultados e data; Builder não deve fingir que `evidenceFiles: File[]` foi salvo. Remover input de anexo da UI ou deixá-lo fora do fluxo. Em etapa posterior, desenhar `Evidence`/metadata, armazenamento, autorização e retenção antes de upload.

## Ownership sem colisão
- Core D9 permanece dono de `frontend/src/app/App.jsx`, navegação, `frontend/src/shared/**`, `themes/equipment`, `themes/service-orders`, módulos base de domínio/aplicação/porta `EquipmentRegistry`, grupos, event/order e migrações comuns.
- Builder de hidrante/mangueira/válvula: somente `frontend/src/themes/hydrants/**` ou nome definitivo acordado e backend em `.../equipment/hydrants|hoses|valves/**`; portas comuns são somente leitura/importação. Um único módulo família pode cobrir as três categorias, com tabelas/DTOs discriminados por item. Seu Fixer fica isolado.
- Builder de alarme/iluminação: frontend `themes/fire-alarms/**`, `themes/emergency-lighting/**`; backend módulos próprios `equipment/firealarm/**`, `equipment/emergencylighting/**`. Sem modificar D9, `App.jsx`, `shared`, ServiceOrder comum ou migração V1/V2; Fixer próprio por tarefa Builder.
- Core é dono da integração de `App.jsx`/rotas que importam módulos de família; isso acontece em tarefa própria somente depois de APIs/backend existirem. Cada Builder UI pode entregar componentes isolados, mas não declarar feature completa antes de integração e Fixer de integração.

## Gate para implementação
Designer aprova este limite. Backend de família espera porta compartilhada e T3/T4 do D9 passar; UI pode avançar isolada contra este DTO, sem anexos. Depois de cada UI/back-end, Fixer independente. Chamadas de criação/edição devem preservar `EquipmentId`, dados da extensão e histórico. Checagens/build focados são permitidos; nunca testar migração no H2 real do usuário.
