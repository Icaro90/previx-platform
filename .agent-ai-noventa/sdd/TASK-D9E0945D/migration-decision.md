# Designer — decisão de migração inicial H2/Flyway

**Execução:** `TASK-D9E0945D` · **Checkpoint:** T7 / correção T7 · **Data:** 2026-12-26  
**Owner:** Designer

## Decisão

Usar Flyway como único gerenciador de schema. Spring Boot integra Flyway ao startup; sua documentação recomenda não misturar Flyway com geração de schema por Hibernate ou inicialização `schema.sql`. H2 é suportado para banco em memória e em arquivo.

1. Remover `spring.jpa.hibernate.ddl-auto=update`; usar `validate` depois de Flyway.
2. Adicionar o starter Flyway compatível com o Spring Boot deste projeto (deixar o BOM do Boot administrar versões/dependências). Manter migrações SQL versionadas em `src/main/resources/db/migration`.
3. Dividir a primeira instalação em uma migração inicial que materializa o schema legado atual (V1) e a migração aditiva do modelo comum (V2). Em banco novo, Flyway roda V1 e V2. Em banco existente sem histórico Flyway, configurar baseline na versão 1 somente após confirmar que o schema contém as tabelas-identidade esperadas deste app; então rodar V2. Não marcar um schema vazio como baseline.
4. Tornar V2 segura para repetição parcial/compatível com tabelas aditivas que Hibernate possa ter criado durante desenvolvimento: criação condicional, backfill com condição anti-duplicação e checagem das referências legadas. Não apagar nem reescrever tabelas/linhas legadas nesta entrega.
5. Antes de `flyway.migrate()`, para banco H2 em arquivo com schema legado e sem histórico Flyway, criar backup transacional com o comando SQL H2 `BACKUP TO '<arquivo-único>.zip'`. Derivar destino de diretório de backup configurável, criar o diretório, usar nome único e confirmar que o arquivo foi produzido e não está vazio. Abort startup antes de qualquer migração se o backup falhar. Não copiar o arquivo `.mv.db` enquanto estiver aberto. Banco novo e bancos já gerenciados por Flyway não precisam deste backup inicial.
6. Após V2, validar contagens de equipamentos e itens de OS contra as fontes legadas, ausência de referências órfãs e preservação dos IDs; abortar startup ao detectar divergência. Depois de Flyway, Hibernate `validate` confirma alinhamento de entidades e schema.

## Baseline e segurança de dados

`baseline-on-migrate` não deve ser aplicado cegamente a qualquer schema não vazio. A estratégia deve detectar tabelas do app (incluindo `extinguishers`, `service_orders` e as tabelas de clientes/usuários), recusar schema desconhecido/incompleto com erro claro, e só então estabelecer baseline version 1. Para banco novo, V1 cria o conjunto completo do schema legado sem dados de usuário; V2 adiciona equipamentos e itens de OS. O arquivo de backup é mantido e sua localização registrada em log antes das migrações. Não remover backups automaticamente.

Se bancos históricos reais contiverem versões de schema incompatíveis com V1, não habilitar `ddl-auto=update` como fallback: adicionar migrações de compatibilidade explícitas e fixture de teste para cada formato legado conhecido, mantendo startup fail-fast enquanto desconhecido.

## Testes/aceite antes de liberar T7

- Banco H2 novo: V1 + V2 executam, aplicação inicia com Hibernate `validate`, nenhuma linha legada fictícia é exigida.
- Banco H2 legado: baseline 1, backup não vazio existe antes da primeira alteração; V2 preserva todos os IDs, clientes, extintores e OS/histórico; contagens e vínculos conferem.
- Segunda inicialização: Flyway não reaplica migrações nem cria cópia duplicada; backup inicial não sobrescreve arquivo existente.
- Falha forçada de backup ou de validação pós-migração impede startup com mensagem clara, sem limpar legado.
- H2 de teste/`mem:` não tenta gravar backup de arquivo.
- Teste REST/domínio confirma que `activityType` de um caractere é rejeitado com erro 400 e valores de 2 a 40 caracteres válidos são aceitos.

## Fundamentação técnica e fontes consultadas

- Spring Boot recomenda um mecanismo único de inicialização de schema e oferece integração Flyway no startup; H2 em arquivo está no suporte do starter: [Spring Boot — Database Initialization](https://docs.spring.io/spring-boot/how-to/data-initialization.html) (acessado em 2026-12-26).
- Flyway documenta suporte a H2 e execução de scripts SQL H2: [Flyway — H2](https://documentation.red-gate.com/flyway/reference/database-driver-reference/h2) (acessado em 2026-12-26).
- H2 documenta `BACKUP TO` como backup transacional consistente enquanto a base está em uso, diferente de copiar arquivos abertos: [H2 — BACKUP command](https://www.h2database.com/html/commands.html#backup) e [H2 — Tutorial](https://www.h2database.com/html/tutorial.html) (acessados em 2026-12-26).

## Resposta ao Builder/Planner

A proposta V1/V2 é aprovada **com os controles acima**. Ajustar o baseline proposto de forma que não classifique schema desconhecido como legado válido; o backup deve ocorrer antes de `flyway.migrate()` e falhar de modo fechado. T7 pode prosseguir com a validação `activityType` já corrigida e implementar migrações/bootstrap. Builder deve informar quais tabelas/versões reais foram modeladas em V1. Fixer T8 deve validar os caminhos de banco novo, banco legado, falha e segunda inicialização antes de aprovar.
