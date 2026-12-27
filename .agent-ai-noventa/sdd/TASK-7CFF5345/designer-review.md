# Designer review — Massa de dados local para testes

## Decisão

**Design aprovado com os guardrails abaixo.** O perfil opt-in `testdata` com H2 file-based dedicado, Flyway desabilitado somente nesse perfil e `spring.jpa.hibernate.ddl-auto=update` é um caminho viável para iniciar uma base local nova sem tocar em `data/extintores`. Hibernate constrói o schema a partir dos mapeamentos atuais; assim o conflito existente `token_hash`/`code_hash` nas migrações não bloqueia esta base isolada. A configuração padrão e suas migrações permanecem intactas.

## Guardrails obrigatórios para o Builder

1. O perfil deve apontar para um nome de arquivo H2 distinto e fixo, por exemplo `./data/previx-testdata`, com diretório documentado. Não aceitar `data/extintores` como destino. Se o projeto permitir override de URL por ambiente/linha de comando, adicionar verificação no início que recuse inicializar com o perfil `testdata` quando a URL não for a base H2 de demonstração esperada.
2. Só o perfil `testdata` desabilita Flyway e seleciona `ddl-auto=update`. Não alterar `application.properties`, `SafeFlywayMigrationStrategy` nem as migrações de produção para contornar o schema.
3. A seed deve ser transacional e idempotente. Preferir uma tabela local de registro/chaves estáveis de fixture ou `INSERT ... WHERE NOT EXISTS` com marcadores naturais `DEMO-`. Evitar `MERGE` por IDs fixos: pode sobrescrever um registro local não relacionado se uma chave colidir. Não apagar registros em reexecuções.
4. Preservar geração de IDs do banco e resolver IDs de clientes, equipamentos e ordens usando as chaves estáveis da seed. Validar que o cliente da OS corresponde ao cliente do equipamento em todos os itens. Não preencher `service_order_items` sem OS/equipment existente.
5. Usar apenas dados fictícios, legíveis e claramente marcados como demonstração. Sem credenciais padrão, tokens, arquivos binários inventados ou linhas de evidência órfãs. Não inserir contas de tenant; anotar que testes de isolamento autenticado dependem de contas configuradas separadamente.
6. Cobrir todas as enums/estados enumerados na spec, inclusive itens ainda em aberto sem outcome e cada etapa de workflow. Datas de vencimento devem ser calculadas relativamente à data atual ou ser reequilibradas para que os grupos não sumam com o passar do tempo.
7. O perfil deve ser opt-in por comando explícito e a documentação deve dizer que a base `previx-testdata` persiste entre reinícios; remover essa base não deve fazer parte de um comando geral de startup/seed.

## Riscos e escopo

- `ddl-auto=update` é apropriado apenas porque o perfil usa um arquivo novo, dedicado e local. Não é uma correção do schema padrão nem uma recomendação de schema management para produção.
- Como as migrations não rodam nesse perfil, a inicialização e a cobertura precisam validar a criação das tabelas que os repositórios usam, além da inicialização da aplicação, seed repetida, contagens e integridade das relações.
- Uma coleção ampla não prova isolamento por autenticação. Login de tenants permanece validação manual separada, sem semear senhas compartilhadas.
- Upload/listagem de evidências permanece manual até haver armazenamento binário configurado; não gerar metadata que aponte para arquivos ausentes.
- O pedido de atualizar `main` deve ser atendido após revisão independente e PR: push da branch exclusiva, abrir PR para `main`, merge autorizado pelo usuário e então atualizar a `main` local sem descartar o estado Noventa já presente.

## Checkpoint

Designer conclui **sem ajustes de arquitetura adicionais**, condicionando a implementação aos guardrails acima. O Builder pode começar após o Planner registrar este checkpoint em `tasks.md` e liberar T3.
