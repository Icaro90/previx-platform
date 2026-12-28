# Especificação — Identidade e arquitetura do backend

## Solicitação original
Refatorar o backend: substituir a identidade técnica `demo-test`/`com.example.icaro.demo.test` pela identidade Previx Platform, renomear a classe principal e incorporar os pacotes `equipment` e `evidence` nos locais corretos da arquitetura hexagonal.

## Requisitos
- Migrar a base de pacotes Java da aplicação e testes para uma identidade do projeto sem `demo.test`; recomendação inicial: `com.previx.platform` e `PrevixPlatformApplication`.
- Renomear `rootProject.name` e `spring.application.name` de `demo-test` para `previx-platform`.
- Reorganizar `equipment` e `evidence` de forma que domínio não dependa de Spring/JPA, casos de uso/portas fiquem na aplicação e REST/JPA/configuração sejam adaptadores nas direções corretas.
- Manter comportamento, contratos REST, esquema/dados persistidos e resultados funcionais inalterados. Esta é uma refatoração estrutural.
- Atualizar todos os imports, referências qualificadas (incluindo JPQL), testes, documentação de execução e configuração necessários; remover caminhos/pacotes antigos sem deixar duplicatas.
- Preservar descoberta de componentes, entidades, repositórios, configurações, Flyway e cobertura de testes após a movimentação.

## Evidência observada no repositório
- Classe Spring principal: `backend/src/main/java/com/example/icaro/demo/test/DemoTestApplication.java`.
- Base principal e de testes: `com.example.icaro.demo.test`; namespace de negócio atual está sob `extinguisher`.
- `backend/settings.gradle`: `rootProject.name = 'demo-test'`.
- `backend/src/main/resources/application.properties`: `spring.application.name=demo-test`.
- `backend/build.gradle`: `group = 'com.example.icaro'` (coordenada Gradle independente do nome do pacote; sem decisão de alterá-la no escopo inicial).
- `equipment` mistura classes de detalhes de domínio, entidades JPA, repositórios e adapters dentro dos pacotes por família. `hydrants` já contém subpacote `adapter/out/persistence`, mas outros componentes de `firealarm` e `emergencylighting` estão na raiz da família.
- `evidence` já separa `domain`, `application/port` e entrada REST, mas usa `adapter/persistence` para classes JPA e ainda contém configuração em `adapter/config`.
- Migrações Flyway Java V5/V6 residem em `backend/src/main/java/db/migration`, fora da base de pacote da aplicação; devem ser verificadas e não movidas sem confirmar o mecanismo atual de descoberta.

## Limites
- Não mudar regra de negócio, contratos HTTP, nomes de tabelas/colunas, conteúdo ou ordenação de migrations, modelos de domínio ou persistência.
- Não renomear coordenadas `group`/`version`, banco local, schemas ou artefatos distribuídos sem necessidade comprovada e aprovação de arquitetura. Em particular, a grafia Java recomendada é `platform`; confirmar a consistência com o Designer, pois a solicitação escreveu `previx-plataform` e o repositório usa `previx-platform`.
- Sem mudanças no frontend.

## Critérios de aceite
1. Não há referências de código à base antiga `com.example.icaro.demo.test`, à classe `DemoTestApplication` nem às identidades `demo-test` em nomes do projeto/aplicação que fazem parte do escopo.
2. A aplicação inicia pela nova classe principal e Spring continua detectando controladores, configurações, entidades e repositórios relevantes.
3. Classes `equipment` e `evidence` são classificadas e organizadas segundo domínio, aplicação/portas e adaptadores de entrada/saída. Nenhum tipo de domínio importa Spring/JPA; entidades, repositórios e adapters JPA ficam em saída; REST fica em entrada.
4. A descoberta e execução das migrações Flyway V1–V11 permanecem inalteradas, incluindo as migrações Java V5/V6.
5. Build e suíte de testes do backend passam; os testes de contrato e integração existentes mantêm suas expectativas.
6. Diff contém apenas renomes/movimentações de identidade e estrutura requeridos, sem alteração funcional incidental.

## Hipóteses e questões
- `previx-plataform` é tratado como erro de digitação da marca técnica `previx-platform`, já usada no repositório; recomendação para pacote Java: `com.previx.platform`.
- Manter `group = com.example.icaro` temporariamente evita alterar coordenadas de publicação sem pedido explícito; o Builder não deve modificá-lo a menos que o Designer encontre dependência ou incoerência que exija decisão.
- A estrutura final detalhada de tipos de equipamento deve seguir decisão do Designer após mapear dependências reais. Diretriz: domínio pode permanecer no contexto `extinguisher.domain` se o modelo for compartilhado; extensão específica deve ter tipos de domínio nessa camada e classes JPA/adapters em `adapter.out.persistence`; casos de uso e portas devem residir em `application`/`application.port`.
