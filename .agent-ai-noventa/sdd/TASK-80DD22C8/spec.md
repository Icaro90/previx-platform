# Specification

## Solicitação original
Analisar a resiliência do backend Previx, com foco em retries, timeouts, idempotência e tolerância a falhas em integrações.

## Escopo desta frente
Leitura do backend em `backend/`, incluindo dependências Gradle, pontos de persistência e tratamento de conflitos concorrentes. Não implementar código nem adicionar dependências. Identificar recomendações sustentadas pelo repositório e marcar como hipótese aquilo que requer contexto operacional ainda indisponível.

## Critérios de aceite
- Cada achado aponta evidência concreta (caminho e linhas/classes) e distingue fato de inferência.
- Retry só é recomendado quando o erro é transitório, há timeout e orçamento total definidos, e operações com efeitos colaterais têm idempotência.
- Recomendações priorizadas e com condições para adoção; evitar adicionar resiliência4j ou infraestrutura sem necessidade demonstrada.

## Requisitos confirmados e limites
- Repositório usa Java 21, Spring Boot 4.2.1 e Spring Data JPA; dependências do backend não incluem cliente HTTP nem framework de retry (`backend/build.gradle`).
- Inspeção textual não encontrou `RestClient`, `WebClient`, `RestTemplate`, Feign, SMTP, `HttpClient`, tarefas agendadas ou integração remota no `backend/src/main/java`.
- Não há dados de SLO, latência, tráfego, incidentes ou dependências externas no escopo; decisões de valores e política de retry ficam condicionadas a esses dados.

## Dúvidas e hipóteses
- Hipótese: a ausência de integrações encontradas no código-fonte representa o escopo atual, mas pode não cobrir integrações planejadas ou componentes externos ao repositório.
- Não inferir escalabilidade multi-instância a partir da configuração H2 local; confirmar ambiente de produção antes de recomendar mecanismos distribuídos.
