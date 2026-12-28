# Fixer review — service-order priority queue

## Resultado inicial: FAIL

### Defeito encontrado
Na `ServiceOrders.jsx`, selecionar a aba `Concluídas` ajusta `queueGroup` para `COMPLETED`. Ao mudar depois o seletor de status para `Todos os status`, o handler limpa `filter`, mas não reseta `queueGroup`. A interface passa a indicar “Todos os status”, enquanto a fila continua filtrada em concluídas.

### Correções solicitadas
- Sincronizar a mudança do seletor de status vazio com o estado da fila, preservando comportamento coerente entre os dois filtros.
- Acrescentar ou ajustar validação do comportamento combinado, se houver teste apropriado.

### Validação independente
- `frontend: npm test` — PASS, 37/37.
- `frontend: npm run build` — PASS, Vite 7.3.8; 1626 módulos.
- `git diff --check` — PASS.


## Revalidação: PASS

O Builder extraiu `queueGroupForStatusFilter` e agora sincroniza o filtro de status vazio para `OPEN`; ao selecionar `COMPLETED`, o grupo volta para `COMPLETED`. O teste unitário cobre `COMPLETED`, `OPEN` e a opção vazia, resolvendo a inconsistência reportada.

### Validação independente após correção
- `frontend: npm test` — PASS, 38/38.
- `frontend: npm run build` — PASS, Vite 7.3.8; 1626 módulos.
- `git diff --check` — PASS.

Sem correções pendentes no escopo revisado.
