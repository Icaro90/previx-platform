# Especificação — Dados de demonstração locais

## Solicitação

Garantir que a instalação local tenha dados de demonstração após cada compilação/inicialização para que as telas não apareçam vazias.

## Evidências do repositório

- `TestDataSeedRunner` já insere registros fictícios em clientes, equipamentos, ordens de serviço e vendas. As chaves e notas levam o prefixo `DEMO-T7CFF5345`; o runner verifica registros existentes e é idempotente.
- O runner usa `@Profile("testdata")` e executa como `ApplicationRunner`, portanto só roda na inicialização da aplicação, depois que o Spring conecta ao banco.
- `application-testdata.properties` aponta para `backend/data/previx-testdata`, separado do banco padrão `backend/data/extintores`; Flyway está desligado e `ddl-auto=update` fica restrito ao banco demonstrativo.
- Compilar não inicia uma aplicação nem fornece conexão ao banco. A interpretação implementável de “a cada compilação” é executar a seed em cada inicialização de desenvolvimento (`bootRun`) após o build.

## Requisitos confirmados

1. O fluxo local de desenvolvimento deve apresentar registros fictícios de demonstração ao abrir a aplicação.
2. Executar o fluxo repetidamente não deve duplicar registros de demonstração.
3. Identificar os dados fictícios por marcadores `DEMO`.
4. Manter a seed isolada dos dados normais/operacionais; não popular automaticamente uma base de produção.
5. O build continua compilando; a carga de banco ocorre em runtime, na inicialização da aplicação.

## Interpretação proposta

Ativar a configuração de demonstração automaticamente no fluxo local de `bootRun` quando nenhum perfil foi informado; continuar permitindo perfil explícito e manter `java -jar`/ambientes não locais fora da seed. O banco demonstrativo permanece separado (`previx-testdata`).

## Decisão/risco a revisar

O requisito “toda vez que o sistema for compilado” pode significar seed na base padrão existente, mas isso mistura dados fictícios com dados operacionais. A recomendação é tratar a intenção como “toda inicialização local via `bootRun`”, mantendo o banco isolado de demonstração. O Designer deve validar esta interpretação e a forma de ativar o perfil sem alterar a experiência de produção.

## Critérios de aceitação

- Comando local documentado/usual de build e execução inicia a aplicação com o perfil de demonstração e com registros visíveis nas telas principais.
- Reiniciar o app mantém os dados e não duplica clientes, equipamentos, OS ou vendas.
- A execução sem perfil local/demo continua sem inserir dados fictícios na base padrão.
- Health check e verificação de contagens/identificadores DEMO confirmam a inicialização.
