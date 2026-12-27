# T4 — Revisão independente (FAIL)

## Comandos e evidências

- `backend\\gradlew.bat test --tests com.example.icaro.demo.test.extinguisher.adapter.out.persistence.TestDataSeedRunnerTest` — passou, 2 testes; verificou cobertura de enums, faixas de vencimento, relações OS/equipamento/cliente, reexecução sem crescimento e guarda de URL incorreta.
- Revisei `TestDataProfileGuardConfiguration`, `TestDataSeedRunner`, `application-testdata.properties`, teste focal e README. O perfil é opt-in, usa URL H2 dedicada, não desliga Flyway no perfil padrão e não contém credenciais. Seed não cria metadados de evidência órfãos.
- O relatório do Builder registra persistência após segundo boot com contagens estáveis (20 clientes, 120 equipamentos, 36 OS, 84 itens, 40 vendas, 20 grupos, 426 eventos) e zero divergências cross-customer. Esta revisão independentemente executou a suíte focal; não alterou o banco persistente de demonstração nem `backend/data/extintores`.

## Achado que bloqueia aprovação

A seed procura registros pela chave natural/prefixo DEMO e reutiliza o ID sem validar que o registro existente ainda pertence à fixture. Exemplos em `TestDataSeedRunner`:

- `equipment` por `display_label`, sem confirmar `customer_id` e `family`;
- `extinguishers` por `serial_number`, sem confirmar `id == equipmentId` e `customer_id`;
- `service_orders` por `notes` + cliente, sem confirmar `type`;
- `customers` por `company_name`, sem confirmar o identificador/documento DEMO esperado.

Uma colisão ou edição de uma chave marcada pode anexar silenciosamente itens de uma fixture a outro tenant/equipamento ou fazer a ordem reutilizada divergir da fixture. A seed deve validar os campos de ownership/família/tipo antes de reutilizar; se a linha com marcador existir e divergir, interromper com mensagem explícita sem atualizar nem criar vínculos. Adicionar teste de colisão cross-customer/família para demonstrar fail-closed.

## Resultado

**FAIL — T3 permanece em review.** A correção foi encaminhada diretamente ao Builder. Após a correção, reexecutar a suíte focal, validar o cenário de colisão e registrar revalidação independente antes de aprovar.
