# Contrato inicial da API do MVP

API JSON same-origin em `/api`; datas como `YYYY-MM-DD`. IDs numéricos. A interface React em `frontend/src/themes/` usa estes campos.

## Clientes

- `GET /api/customers` → lista de `{ id, companyName, document, contactName, phone, email, address }`.
- `POST /api/customers` → cria cliente com os mesmos campos, exceto `id`.

## Extintores

- `GET /api/extinguishers` (opcional `?customerId=`) → lista de `{ id, serialNumber, equipmentType, capacityKg, manufacturer, customerId, customerName, location, status, lastInspectionDate, nextInspectionDate, nextRechargeDate }`.
- `POST /api/extinguishers` → cria com `serialNumber, equipmentType, capacityKg, manufacturer, customerId, location, nextInspectionDate, nextRechargeDate`.
- `GET /api/extinguishers/{id}/history` → serviços concluídos do equipamento em ordem decrescente de data.

## Ordens de serviço

- `GET /api/service-orders` → lista de `{ id, customerId, customerName, extinguisherId, extinguisherSerialNumber, type, status, scheduledDate, technician, notes, result, createdAt, completedAt }`.
- `POST /api/service-orders` → cria com `customerId, extinguisherId, type` (`INSPECTION`, `MAINTENANCE`, `RECHARGE`), `scheduledDate, technician, notes`.
- `POST /api/service-orders/{id}/complete` → recebe `result, completedAt, nextInspectionDate, nextRechargeDate`; conclui a OS e acrescenta o histórico.

## Vendas básicas

- `GET /api/sales` → lista de `{ id, customerId, customerName, equipmentType, quantity, unitPrice, saleDate, notes }`.
- `POST /api/sales` → cria com `customerId, equipmentType, quantity, unitPrice, saleDate, notes`.

## Dashboard

- `GET /api/dashboard` → `{ customerCount, extinguisherCount, openServiceOrders, overdueExtinguishers, dueSoonExtinguishers, upcomingDue, recentOrders }`.
- `upcomingDue`: lista de `{ id, serialNumber, customerName, dueDate, dueType }`.
- `recentOrders`: lista de OS com `{ id, customerName, extinguisherSerialNumber, type, status, createdAt }`.

Datas e regras de conclusão devem ser validadas no backend. Não inferir conformidade regulatória.
