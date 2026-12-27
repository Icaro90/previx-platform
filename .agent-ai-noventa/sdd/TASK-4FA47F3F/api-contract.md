# Contrato API — carteira de vencimentos

## Consulta

`GET /api/due-portfolio`

Parâmetros opcionais:

- `customerId`: filtro de cliente (ADMIN); usuário de empresa continua limitado ao cliente do token.
- `family`: enum `EquipmentFamily`.
- `status`: `ALL`, `OVERDUE`, `DUE_SOON` ou `FUTURE`. Sem parâmetro, retorna atrasados e vencimentos nos próximos 30 dias.
- `page`: índice baseado em zero, padrão `0`.
- `size`: entre 1 e 100, padrão `50`.

Resposta contém `items`, `page`, `size`, `totalElements` e `totalPages`. Cada item expõe `equipmentId`, `customerId`, `customerName`, `family`, `displayLabel`, `location`, `activityType`, `dueDate`, `status`, `outcome` e `origin`.

`status` é derivado da data explícita: `OVERDUE` antes de hoje, `DUE_SOON` até hoje + 30 dias inclusive e `FUTURE` após essa janela. Isso descreve a distância da data, não aprovação técnica nem conformidade normativa. Resultado pode ser nulo para as datas legadas de extintor.

Fontes: extintores usam `nextInspectionDate`/`nextRechargeDate`; demais famílias usam `nextDate` da última conclusão de OS por equipamento e atividade. A última conclusão prevalece mesmo se `nextDate` for nulo, bloqueando a volta de uma data histórica. O endpoint não grava nem altera dados.
