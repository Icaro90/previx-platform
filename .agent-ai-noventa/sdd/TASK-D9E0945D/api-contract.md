# Contrato API — Equipment e itens de OS Previx

**Owner:** Planner; contrato consolidado a partir da arquitetura do Designer e dos DTOs legados. Builders confirmam detalhes com mensagem Noventa antes de alterar a aplicação.

## Regras de compatibilidade
- `EquipmentId` é identidade canônica. Família e `customerId` fazem parte da resposta; localização inicial é `locationDescription` opcional; IDs de série/ponto permanecem campos de família.
- `EquipmentFamily`: `EXTINGUISHER`, `HYDRANT`, `FIRE_HOSE`, `VALVE`, `FIRE_ALARM_DETECTOR`, `FIRE_ALARM_SENSOR`, `FIRE_ALARM_PANEL`, `EMERGENCY_LIGHT`.
- `EquipmentStatus`: `ACTIVE`, `IN_SERVICE`, `RETIRED`.
- `EquipmentGroup` é opcional, identificado por cliente e `kind`; equipamento isolado é válido. Um ativo pode pertencer a grupos de dimensões diferentes, sem hierarquia.
- Famílias técnicas ficam em extensão própria; este contrato comum não cria checklist nem prazo regulatório padrão.
- Criar OS exige cliente ativo e todos os equipamentos vinculados ao mesmo cliente, conforme a proteção atual. Regras de ativo inativo/retirado ficam fora deste corte se não tiverem semântica previamente compatível.

## Equipamentos e grupos
- `GET /api/equipment?customerId=&family=&status=` retorna itens `{id,customerId,customerName,family,locationDescription,status,displayLabel}`; quando a consulta puder incluir dados de extensão, eles ficam no objeto `details` discriminado por `family`.
- `GET /api/equipment/{id}` retorna o DTO comum mais `details` tipado pela família. A UI deve buscar o detalhe por ID e preservar o objeto aninhado para edições; campos de extensão não são achatados no contrato.
- `POST /api/equipment` recebe `{customerId,family,displayLabel,locationDescription?,details}` e cria um registro comum em status `ACTIVE`, delegando `details` ao adaptador registrado para a família. Sem adaptador, a operação falha antes de salvar o item.
- `PUT /api/equipment/{id}` recebe os mesmos campos e atualiza dados comuns e extensão; `family` é imutável após cadastro. Sem adaptador de extensão, a operação falha.
- A porta de saída `EquipmentFamilyExtensionPort` define `family()`, `findDetails(EquipmentId)` e `saveDetails(EquipmentId, details)`. O núcleo encaminha um mapa JSON, mas não salva JSON aberto como fonte dos dados técnicos; cada adaptador valida e persiste campos estruturados próprios.
- O cadastro legado de extintores em `POST/PUT /api/extinguishers` e seus DTOs permanecem compatíveis. Migrações de extensões são propriedade dos módulos de família.
- `GET /api/equipment-groups?customerId=` retorna `{id,customerId,name,kind,equipmentIds}`.
- `POST /api/equipment-groups` aceita `{customerId,name,kind,equipmentIds?}`; `kind` é string/código extensível.
- `PUT /api/equipment-groups/{id}/members` aceita `{equipmentIds}`. As validações asseguram mesmo cliente e no máximo um vínculo por dimensão/tipo de grupo.

## Ordem de serviço
- `POST /api/service-orders` aceita `{customerId,items:[{equipmentId,activityType}],scheduledDate,technician,notes}`.
- Durante transição aceita também o legado `{ customerId, extinguisherId, type }`, normalizado internamente para exatamente um `ServiceOrderItem`.
- `activityType` é um código string maiúsculo/extensível com limite de 40 caracteres; o tipo legado permanece `INSPECTION`, `MAINTENANCE` ou `RECHARGE`.
- Leitura de OS retorna `{id,customerId,customerName,status,scheduledDate,technician,notes,items:[{id,equipmentId,family,displayLabel,activityType,status,result,outcome,completedAt,nextDate}]}`. `extinguisherId`, `type` e `result` legados continuam disponíveis quando existir exatamente um item extintor, sem se tornarem outra fonte de verdade.
- `/api/service-orders/{id}/complete` continua completando a OS legada com um item; seu `result`, data e campos de próximas datas mapeiam para o item/extensão correspondentes.
- Uma OS multi-item tem conclusão por item: `POST /api/service-orders/{orderId}/items/{itemId}/complete`. O payload usa `completedAt`, `result` (texto de observação/achados), `outcome` (enum separado do estado do item, com `APPROVED`, `FAILED`, `NOT_TESTED`, `UNAVAILABLE`) e campos opcionais das extensões da família. Resultado `NOT_TESTED` não equivale a aprovado.
- Para extintores, a conclusão do item mantém os campos legados opcionais `nextInspectionDate` e `nextRechargeDate` na extensão de extintor. `null` não apaga o valor previamente persistido (mesma semântica atual). Para futuras famílias, uma `nextDate` genérica é opcional e não é um calendário automático.
- Identificador do item e equipamento precisam pertencer à OS e ao cliente. Dados/data de conclusão são persistidos por item; completar um item não completa outros.

## Status de revisão
Rotas e DTOs confirmados pelo Builder backend na mensagem `7ecdf6ae-a5cf-493f-a6f0-0781a02587ad`; outcome/compatibilidade antes definidos na mensagem Planner `0220fdb8-1a20-4f2e-8976-1aac5d345539`. Caso os DTOs reais ou validações revelem conflito, Builders pausam a alteração afetada, avisam um ao outro e pedem Planner/Designer review antes de divergir.

### Revisão de extensões — D9 T13
- Esta revisão substitui a observação anterior que vedava um `POST /api/equipment` genérico. O Designer aprovou posteriormente a rota compartilhada com `details` discriminado por `family`, registrada em `.agent-ai-noventa/sdd/TASK-23DEDB0E/family-api-design.md`.
- O núcleo fornece dispatch e porta; esquemas/persistência de detalhes ficam isolados nos adaptadores de família. Nenhuma frequência nem checklist legal é inferida.
