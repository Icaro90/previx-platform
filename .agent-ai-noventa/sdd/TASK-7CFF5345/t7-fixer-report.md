# T7 — Revalidação independente (PASS)

## Revalidação da correção

O T4 havia falhado porque registros localizados por chave `DEMO-*` podiam ser reutilizados sem validar ownership/categoria. T6 agora valida:

- documento de cliente DEMO esperado;
- `customer_id` e `family` do equipamento;
- ID/equipamento e `customer_id` do extintor;
- `customer_id` e `type` da OS;
- unicidade das chaves naturais, interrompendo em caso de duplicata.

A carga lança erro de colisão antes de anexar registros incompatíveis. Os testes adicionados exercitam cliente DEMO alterado e chave de equipamento pertencente a outro cliente/família.

## Comandos executados pelo Fixer

- `backend\\gradlew.bat test --tests com.example.icaro.demo.test.extinguisher.adapter.out.persistence.TestDataSeedRunnerTest` — **BUILD SUCCESSFUL**, 4 testes. Cobertura de enums/estados, datas, relacionamentos, idempotência, guard e colisões.
- `backend\\gradlew.bat bootRun --args="--spring.profiles.active=testdata"` — reinício independente contra `backend/data/previx-testdata.mv.db` existente; Spring Boot iniciou com perfil `testdata`, banco H2 dedicado e contexto completo. Processo encerrado após validação.
- H2 Shell, após o reinício: 20 clientes, 120 equipamentos, 36 OS, 84 itens, 40 vendas, 20 grupos e 426 eventos de workflow. Contagens preservadas, sem duplicação.
- Consultas independentes: itens onde OS e equipamento pertencem a clientes diferentes = **0**; extintores e equipamentos com `customer_id` divergente = **0**.
- Verificação textual dos arquivos alterados: sem marcadores de conflito e sem whitespace final. O banco padrão `backend/data/extintores` não foi aberto nem modificado.

## Resultado

**PASS — T6 aprovado. T3 pode ser marcada completed.** O perfil segue opt-in, usa um arquivo persistente dedicado, e não contém contas/senhas nem evidência órfã. Os 9 testes de autenticação já falhos na suíte ampla permanecem como risco preexistente documentado em T3; os testes específicos da seed passaram.

## Limites restantes

O defeito preexistente `token_hash`/`code_hash` no banco padrão não foi alterado. Isolamento autenticado por contas tenant e upload/listagem de evidências seguem fora da seed e requerem provisionamento/storage próprios.
