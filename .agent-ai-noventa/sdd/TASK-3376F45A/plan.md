# Plano — Identidade e arquitetura do backend

## Estratégia
Mudança estrutural e abrangente, executada sequencialmente por um Builder, seguida de revisão independente do Fixer. Primeiro o Designer fecha a arquitetura e confirma nomes/destinos; nenhum Builder pode iniciar antes desse checkpoint. Reduzir risco mantendo o diff mecânico e preservando comportamento/contratos.

## Escopo do Builder após checkpoint do Designer
1. Renomear todos os pacotes em `backend/src/main/java` e `backend/src/test/java` de `com.example.icaro.demo.test` para `com.previx.platform`, mover os arquivos ao caminho Java correspondente e atualizar imports, referências qualificadas em JPQL e classe principal para `PrevixPlatformApplication`.
2. Renomear `rootProject.name` e `spring.application.name` para `previx-platform`. Manter `group` Gradle e demais coordenadas sem alteração salvo decisão arquitetural fundamentada.
3. Reorganizar os tipos atualmente em `extinguisher.equipment` e `extinguisher.evidence` conforme arquitetura definida pelo Designer. Preservar limites de domínio/aplicação/entrada/saída e injeção Spring.
4. Atualizar testes/imports/documentação tocados pela estrutura. Não reescrever regras ou contratos.
5. Auditar package scanning, entidades, repositórios, configurações e migrações Flyway. Tratar V5/V6 no caminho `src/main/java/db/migration` de acordo com descoberta existente, sem alterar conteúdo nem identidade histórica das migrations.
6. Rodar `backend/gradlew.bat test` e `backend/gradlew.bat build`; relatar resultados reais e revisar diff por mudanças funcionais acidentais.

## Riscos e controles
- Namespace aparece em grande volume de fontes e em nomes qualificados dentro de queries JPQL; fazer busca global residual e compilar/testar.
- Movimentar configuração ou entidades pode quebrar component/entity/repository scanning; manter os componentes sob a raiz escaneada da classe principal e testar contexto/integrations.
- Java Flyway migrations fora do namespace precisam continuar no local/nome reconhecido pelo Flyway; comparar baseline/discovery e não alterar migrations existentes.
- Reorganização `equipment` precisa distinguir objetos de domínio de detalhes persistidos e adapters. Designer deverá registrar o mapa final antes da execução.
- `group` Gradle não é o mesmo que package Java. Não alterar coordenada do artefato sem confirmação arquitetural e compatibilidade avaliada.
- Alterar identificadores de package pode impactar consumidores internos que importam classes; por ser aplicação monolítica, procurar referências no repositório todo. Se houver API distribuída/consumidor externo encontrado, escalar antes de quebrar compatibilidade.

## Revisão
Fixer independente verifica critérios de aceite, pesquisa residual das identidades antigas, arquitetura das pastas, conteúdo do diff, migrations e comandos de teste/build. Builder permanece em `review` até aprovação do Fixer.
