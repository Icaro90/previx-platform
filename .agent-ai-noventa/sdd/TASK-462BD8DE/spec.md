# Specification — Backend observability

## Solicitação original

Adicionar um baseline para medir latência e volume nos endpoints do backend e melhorar a qualidade dos logs `INFO`, `WARN`, `ERROR` e `DEBUG`.

## Escopo proposto

- Habilitar métricas HTTP do Spring Boot/Micrometer, incluindo contagem e duração por rota, método e status, com histograma apropriado para apoiar o baseline de leitura.
- Expor somente os endpoints Actuator estritamente necessários e proteger métricas com autenticação ADMIN; não expor detalhes de runtime sem necessidade.
- Adicionar logs estruturados/seletivos em eventos de aplicação e erros inesperados, definindo quando usar `INFO`, `WARN`, `ERROR` e `DEBUG`.
- Incluir correlação de requisição somente após decisão do Designer sobre solução e contrato; não registrar tokens, senha, códigos de convite/reset, payloads pessoais ou campos livres.
- Documentar como consultar os dados e quais medidas observar em carteiras, ordens e dashboard. Não estabelecer SLO ou valores de alerta sem decisão de operação.

## Evidência local

- `backend/build.gradle:22-28` lista web, JPA, Flyway, validação e segurança; não inclui Spring Boot Actuator.
- `backend/src/main/resources/application.properties` não configura `management.*` nem `logging.*`.
- Busca em `backend/src/main` encontrou somente `System.getLogger(...).log(INFO, ...)` em `SafeFlywayMigrationStrategy.java:77`; não encontrou logs de aplicação nos níveis restantes.
- `SecurityConfiguration.java:56-75` fornece uma cadeia customizada e termina com `.anyRequest().permitAll()`. Expor `/actuator/metrics` sem regra explícita deixaria a métrica acessível sem autenticação; corrigir isso faz parte do escopo.
- Os serviços de negócio não registram chamadas HTTP/tempo; não há histogramas, contadores ou exportador métricos configurados.

## Critérios de aceite para implementação

1. Com o Actuator habilitado, `http.server.requests` expõe contagem, total de duração e distribuição/temporização para rotas com tags limitadas a template HTTP, método, status/outcome. Nenhuma tag usa ID, query string, email ou conteúdo de request.
2. Métricas não são acessíveis anonimamente; acesso a métricas requer ADMIN. Endpoints de saúde, se expostos, têm conteúdo mínimo e regra de acesso explícita.
3. Logs têm política documentada por nível e eventos reais úteis: falha inesperada com stack trace em `ERROR`, condição operacional degradada em `WARN`, evento de ciclo operacional apropriado em `INFO`, detalhe de diagnóstico seguro em `DEBUG`.
4. Nenhum log de sucesso genérico para cada request, senha, bearer/JWT, secret, token de uso único, código de convite/reset, payload inteiro, PII ou observação técnica livre.
5. Correlação request/trace (se aprovada pelo Designer) é gerada/propagada sem confiar ou refletir conteúdo arbitrário do cliente, e é testável sem alterar contratos de negócio.
6. Documentação explica como consultar métrica e usar o baseline para comparar latência/volume. Sem benchmark ou alegação de performance, salvo quando medidos em ambiente representativo.

## Fora de escopo / premissas

- Não criar dashboards, alertas, exportação Prometheus/OTLP, collector ou infraestrutura de produção sem uma decisão de implantação.
- Não definir SLO, percentis de limite/alerta ou retenção sem carga e orçamento operacional.
- O ambiente atual não tem inventário de destino de métricas; por ora o baseline poderá ser consultado em memória via endpoint autenticado. Confirmar com Designer se acesso local autenticado é suficiente ou se endpoint privado/exportador é obrigatório.
- Sem operação remota no backend que exija tracing distribuído neste escopo.
