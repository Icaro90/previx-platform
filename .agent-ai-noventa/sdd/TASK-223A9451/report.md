# Relatório — Organização e manutenibilidade do backend

**Execução:** TASK-223A9451  
**Branch de documentação:** `feature/backend-architecture-review`  
**Modo:** inspeção somente leitura. Não executei build/testes e não alterei código ou documentação de produto.  
**Designer:** aprovado com ajustes incorporados; sem implementação liberada nesta execução.  
**Data de acesso às referências:** 2026-12-27.

## Achados priorizados

### O1 — TTL documentado diverge do valor efetivo — P2, confiança alta

- **Evidência:** `backend/src/main/resources/application.properties:12` define `app.auth.expiration-seconds` com default de `1800` segundos. `backend/README.md:11` usa `APP_JWT_EXPIRATION_SECONDS=3600`, e `backend/README.md:15` afirma que o default é `3600`.
- **Impacto:** o exemplo pode levar operadores e usuários do repositório a esperar uma sessão de 60 minutos quando, sem override, a configuração define 30 minutos. É uma divergência objetiva entre a configuração e a documentação, com consequência operacional para expiração de sessão.
- **Recomendação:** alinhar README e propriedade em uma única decisão documentada. Como o pedido anterior já estabeleceu expiração de 30 minutos, o candidato é corrigir as duas menções do README para 1800 e adicionar uma verificação simples de documentação/configuração, sem mudar o default atual.
- **Aceite verificável:** exemplo e frase de default descrevem 1800s; uma revisão de diff confirma que nenhum valor de runtime foi alterado.

### O2 — Identidade herdada de scaffold permanece em nomes de produção — P3, confiança alta

- **Evidência:** o README raiz identifica o produto como `Previx` (`README.md:1`), mas o entry point é `DemoTestApplication` em `backend/src/main/java/com/example/icaro/demo/test/DemoTestApplication.java:1,7,10`; o nome Spring é `demo-test` em `backend/src/main/resources/application.properties:1`; o pacote-base usa `com.example.icaro.demo.test`; e `backend/build.gradle:8-9` mantém `group = 'com.example.icaro'` e `version = '0.0.1-SNAPSHOT'`.
- **Impacto:** nomes de scaffold podem aparecer em logs/telemetria, artefatos, diagnósticos de runtime e imports. A divergência aumenta o custo de onboarding e deixa a identidade do deploy pouco clara. Não há evidência de colisão atual nem de impacto funcional.
- **Recomendação:** confirmar o nome Java/artefacto que a equipe quer estabilizar e planejar a troca em um PR específico; atualizar entry point, package, application name, Gradle coordinates e referências de teste no mesmo movimento. Fazer apenas se Previx é o nome técnico duradouro e se não há dependência externa no coordenado atual.
- **Aceite verificável:** busca no backend por `demo-test`, `DemoTestApplication` e `com.example.icaro` retorna apenas referências históricas explicitamente intencionais; build e testes passam após a eventual renomeação (validação futura, não executada nesta análise).

### O3 — Respostas de erro REST não têm um contrato único documentado — P3, confiança média

- **Evidência:** `adapter/in/rest/ApiExceptionHandler` (`backend/src/main/java/com/example/icaro/demo/test/extinguisher/adapter/in/rest/ApiExceptionHandler.java:18-58`) retorna mapas de `message` e, na validação, `errors`; `AuthExceptionHandler.java:17-48` retorna `message`; `evidence/adapter/in/rest/EvidenceExceptionHandler.java:16-41` inclui `code` em dois casos e apenas `message` em outros. Os advice são separados e alguns são escopados por controller, o que pode ser intencional.
- **Impacto:** consumidores e testes precisam lidar com formatos diferentes para erros REST; sem contrato escrito, novas rotas podem ampliar a divergência. Não há evidência de quebra atual do frontend.
- **Recomendação:** documentar o envelope e decidir se `code` é obrigatório para todos os erros ou somente categorias integráveis. Preservar handlers locais/específicos onde a separação de contexto ajuda; avaliar um DTO compartilhado e testes de contrato antes de unificar comportamento.
- **Aceite verificável:** tabela/contrato lista status, campos e estabilidade dos erros; testes de contrato cobrem validação, conflito, autenticação e evidência. Adiar consolidação de handlers até o contrato ser decidido.

## Melhorias que não são defeitos confirmados

- Considerar configurar nomes de aplicação e coordenadas Gradle para o nome técnico final do produto (O2 condicionado a decisão de naming).
- Rever a organização dos arquivos `application*.properties` quando forem definidos ambientes de deploy. O Spring Boot reconhece `application-{profile}`; hoje há `application-testdata.properties` opt-in, enquanto `src/test/resources/application.properties` usa H2 em memória. Não foi observado conflito de profile na inspeção.

## Recomendações resumidas para decisão

1. **Corrigir a divergência de TTL no README**: baixo esforço. Atualizar para 1800s somente se a decisão vigente de sessão de 30 minutos continuar válida; confirmar essa decisão antes de alterar a documentação.
2. **Confirmar e então renomear a identidade técnica**: importante para clareza antes de estabilizar artefatos e deploy, mas depende de decisão de naming e tem custo amplo de referências.
3. **Registrar o envelope REST de erro**: definir primeiro o contrato; unificar handlers só se reduzir inconsistência sem apagar códigos e mensagens específicos.

## Fontes externas

- Spring Boot, [Externalized Configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html), consultado em 2026-12-27. A documentação explica arquivos `application-{profile}` e fontes externas de configuração; sustenta a recomendação de manter configuração de ambiente explícita e documentada, sem sugerir que profiles sejam obrigatórios no estado atual.
- Spring Boot, [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html), consultado em 2026-12-27. A referência descreve testes por fatias; relevante caso seja aprovada cobertura de contrato por camada, mas não foi usada para afirmar lacuna de cobertura.

## Limitações

- Runtime, infraestrutura, logs de produção e comportamento do frontend em produção não foram inspecionados.
- Os itens O2 e O3 são propostas de manutenção, não falhas de produção demonstradas.
- Revisão independente do Designer pendente. Nenhuma implementação foi liberada.

## Revisão do Designer

- O1 permanece classificado como divergência documental/configuração. A correção do README para 1800s depende de confirmar que a decisão de 30 minutos ainda é a regra vigente.
- O2 permanece condicional à decisão de manter Previx como identidade técnica e à verificação de dependências externas antes de renomear pacotes/coordenadas.
- O3 permanece como proposta: definir e testar o contrato de erro primeiro; só depois considerar centralização de handlers.
- Resultado: aprovado com estes ajustes; sem código nesta execução.
