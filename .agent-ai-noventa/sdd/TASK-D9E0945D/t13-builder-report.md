# T13 Builder report — core extension dispatch

## Entrega
- Adicionada a porta de aplicação `EquipmentFamilyExtensionPort`, com `family`, leitura de detalhes por `EquipmentId` e gravação dos detalhes validados pela família.
- O REST passa a aceitar `POST /api/equipment` e `PUT /api/equipment/{id}` com `customerId`, `family`, `displayLabel`, `locationDescription` e `details` discriminado por família.
- GET e listagem incluem `details` aninhado retornado pela extensão instalada. Sem adaptador registrado, criação/edição falham antes de salvar o registro comum; leituras seguem com objeto vazio.
- A aplicação bloqueia mudança de família; criação exige cliente ativo e edição não permite reassociar equipamento para cliente inativo. Adaptadores de família mantêm validação e persistência estruturada próprias.
- O registro e os endpoints legados de extintores não foram alterados. Não foi criada migração: o núcleo não persiste JSON aberto e cada família é dona da tabela/migração de sua extensão.

## Artefatos
- Contrato consolidado em `api-contract.md`; revisão T13 substitui a observação anterior que vedava POST/PUT genérico e referencia o parecer posterior do Designer `TASK-23DEDB0E/family-api-design.md`.
- Testes adicionados para o roteamento REST, criação e dispatch de detalhes, e imutabilidade de família.

## Validação observada
- `cd backend; .\gradlew.bat --no-daemon -g ..\.gradle-validation test --max-workers=1 --tests com.example.icaro.demo.test.extinguisher.application.EquipmentFamilyExtensionTest --tests com.example.icaro.demo.test.extinguisher.adapter.in.rest.EquipmentApiContractTest` — BUILD SUCCESSFUL.
- O comando compilou main/test e rodou os dois testes de contrato; Gradle também executou `npm run build`, Vite concluiu com 1.612 módulos.
- Uma tentativa anterior de executar os testes junto com um teste Mockito ficou presa na anexação dinâmica do agente Java no ambiente Windows; o teste novo foi refeito com proxies JDK sem Mockito e a execução direcionada passou. Nenhum artefato temporário manual foi criado.

## Limite
- T13 entrega o seam central. Os módulos de hidrantes/mangueiras/válvulas e alarmes/iluminação ainda precisam registrar adaptadores e suas migrações em suas tarefas próprias antes de os cadastros dessas famílias funcionarem.
