# Revisão do Fixer

## Achados e correções

1. **Data local podia avançar um dia.** `today()` usava `toISOString()`, que converte o relógio local para UTC antes de preencher campos de venda/conclusão. Em fusos negativos, valores perto da meia-noite podiam avançar de data. Corrigido para gerar `YYYY-MM-DD` com os componentes locais do calendário.
2. **H2 com AUTO_SERVER falhava na configuração atual.** A suíte repetida após iniciar a aplicação revelou `AUTO_SERVER=TRUE` incompatível com o modo de lock usado pelo H2 2.5.252. Removi essa opção do datasource de execução única e configurei `backend/src/test/resources/application.properties` para usar H2 em memória nos testes.

## Revisão do contrato (estática)

| Área | Evidência revisada | Resultado |
|---|---|---|
| Clientes | Controller e UI expõem GET/POST `/api/customers`; DTOs usam os campos do contrato | Compatível |
| Extintores | GET/POST `/api/extinguishers`, filtro `customerId`, histórico GET; DTOs correspondem aos formulários | Compatível |
| Ordens | GET/POST `/api/service-orders`, POST `/{id}/complete`; payload e nomes batem com os formulários | Compatível |
| Vendas | GET/POST `/api/sales`; UI envia cliente, tipo, quantidade, valor, data e observações | Compatível |
| Dashboard | GET `/api/dashboard`; UI lê as contagens e listas documentadas | Compatível |

Essa revisão confirma mapeamento no código, não execução HTTP. O processo Spring mostrou startup e mapeamento do `static/index.html`, mas a chamada local de smoke test não conseguiu conectar ao listener no ambiente; rotas individuais não foram confirmadas por HTTP.

## Validação

- `npm run build` após a correção de data local: concluído (Vite).
- `compileJava` e `processResources` concluídos com sucesso, conforme resultado de build observado pelo coordenador.
- Suíte Gradle: **não confirmada após a correção H2**. A execução posterior à mudança terminou sem exit code e não atualizou `backend/build/test-results/test`; o XML disponível é antigo (25/12/2026 23:46), mostra 1 teste com falha e corresponde à configuração anterior com `AUTO_SERVER=TRUE`. A tentativa local ficou impedida pelo lock da cache compartilhada; não há processo Gradle ativo. Portanto, não classifico a suíte como aprovada nem atribuo a falha antiga ao código atual.
- Nenhuma nova suíte de testes foi adicionada.

## Comunicação e recomendação

- O protocolo foi revisado: ele permite contato direto e exige registrar dúvidas, divergências e achados com o dono responsável no log Noventa. Registrei ao `builder` a atualização sobre as correções, evidências de build e a suíte Gradle ainda não confirmada (mensagem `ec24ae13-b581-4cc4-8ce2-8f355e070a8b`). Não houve resposta registrada até esta revisão.
- Recomendação: manter T2 e T3 em `review` e T5 em aberto até uma execução Gradle com cache isolada produzir resultado final. A revisão estática e o build frontend não cobrem execução HTTP; o smoke local segue limitado por falha de conexão loopback.
