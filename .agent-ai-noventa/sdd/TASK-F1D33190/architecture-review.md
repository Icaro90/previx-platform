# Checkpoint de arquitetura — dados de demonstração locais

## Resultado

**Sem revisão arquitetural adicional necessária para a proposta local.** “Toda vez que compilar” deve ser implementado como carga idempotente na inicialização local que sucede ao build (`bootRun`): compilação Java/React não tem contexto de aplicação nem conexão com datasource.

## Evidência

- `TestDataSeedRunner` já implementa `ApplicationRunner`, usa prefixo `DEMO-T7CFF5345` e verifica chaves antes de inserir; é idempotente.
- Está restrito a `@Profile("testdata")`.
- `application-testdata.properties` usa `backend/data/previx-testdata`, separado de `backend/data/extintores`.
- `TestDataProfileGuardConfiguration` recusa executar Hibernate `update` se a URL não for uma das URLs demonstrativas permitidas.

## Decisão de design

O `bootRun` local deve selecionar `testdata` por padrão somente se nenhum perfil explícito foi informado. Perfil explicitamente escolhido pelo usuário prevalece. Não ativar seed no `compileJava`, `build` que empacota o jar nem em ambientes de produção. Isso garante dados no caminho local usual sem misturar ficção ao banco operacional.

## Validação esperada pelo Builder/Fixer

- `bootRun` padrão seleciona `testdata`, inicia e mostra registros DEMO.
- Reiniciar não duplica os registros.
- Perfil explicitamente informado continua sendo respeitado.
- Banco `extintores` não recebe registros DEMO.
- O seed não roda em execução empacotada/produção.

## Liberação

Arquitetura aprovada para a alteração pontual de configuração do `bootRun`; T3 pode ser liberada após o Planner registrar este checkpoint. Não é necessária alteração do schema ou do runner existente.
