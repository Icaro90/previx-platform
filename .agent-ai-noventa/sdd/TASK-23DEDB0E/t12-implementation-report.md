# T12 — Implementação backend de alarmes e iluminação

## Escopo implementado

- Alarmes (detector, sensor e painel) usam adaptadores da porta `EquipmentFamilyExtensionPort`, com uma ficha técnica relacional 1:1 e validação por campos permitidos.
- Iluminação de emergência usa ficha própria com tipo, área, alimentação, dados de bateria, fabricante/modelo/série e autonomia observada informada pelo técnico.
- Migração aditiva reservada: `V4__fire_alarm_and_emergency_lighting_details.sql`. A V3 pertence à família hidrantes/mangueiras/válvulas; V1/V2 permanecem do núcleo.
- Não há periodicidade legal padrão, checklist fechado, cálculo de conformidade ou upload de anexos.

## Validação

- `cd backend; .\gradlew.bat test --no-daemon --console=plain --tests "*FireAlarmEquipmentExtensionAdapterTest" --tests "*EmergencyLightingEquipmentExtensionAdapterTest"` — BUILD SUCCESSFUL; 4 testes, 0 falhas.
- O comando também executou `compileJava`, `compileTestJava` e o build Vite do frontend com sucesso.
- O primeiro início encontrou lock concorrente do cache Gradle enquanto V3 era validada; após a liberação, a execução passou. Nenhum arquivo temporário foi criado fora dos diretórios normais de build.
