# Project context

## Stack observada

- Backend: Java 21, Spring Boot 4.2.1 e Gradle Wrapper em `backend/`.
- Aplicação Spring em `backend/src/main/java/com/example/icaro/demo/test/DemoTestApplication.java`.
- Backend em arquitetura hexagonal: domínio, aplicação/portas, adaptador REST de entrada e adaptador JPA de saída.
- Frontend React + Vite em `frontend/`, organizado por temas de negócio.
- H2 em arquivo local em `backend/data/` durante a execução.
- Autenticação: JWT stateless; `APP_AUTH_USERNAME`/`APP_AUTH_PASSWORD` configuram o ADMIN inicial e `APP_JWT_SECRET` exige no mínimo 32 bytes UTF-8. Convites ADMIN-only são de uso único e expiram em 24 horas; usuários convidados recebem role USER. Sem SMTP: compartilhar o código por fora. O convidado define senha de 12 a 72 caracteres e depois faz login.

## Comandos

- Instalar frontend: `cd frontend; npm install`.
- Aplicação: `cd backend; ./gradlew bootRun` (Windows: `cd backend; .\gradlew.bat bootRun`).
- Build: `cd backend; ./gradlew build` (Windows: `cd backend; .\gradlew.bat build`); Gradle compila e empacota o React.
- Testes: `cd backend; ./gradlew test` (Windows: `cd backend; .\gradlew.bat test`).
- CLI Noventa: `node .agent-ai-noventa/cli/dist/cli/index.js <comando>` na raiz do projeto.

## Convenções

- Preserve a estrutura Java/Gradle existente ao adicionar recursos.
- Não invente requisitos de produto; peça esclarecimento quando necessário.
- O Codex desta workspace é o executor: deve lançar subagents nativos para frentes independentes e apresentar status individual e fiel para Planner, Designer, Builder e Fixer usados na tarefa.
- O Planner coordena e consolida. Depois de planejar e antes de iniciar Builders, sempre inicie a checagem do Designer; ele registra os pontos de UX/fluxo, arquitetura, contrato, segurança e riscos ou justifica que não há design aprofundado necessário. Fixer valida cada entrega Builder individualmente antes de concluí-la. Separe arquivos ou use worktrees para evitar conflitos de escrita paralela.
- Registre execução, tarefas, dependências, mensagens e resultados no Noventa sempre que possível. A CLI mostra execução, tarefas e sessões com `status`.
- A CLI Noventa mantém o estado e prepara prompts, mas não inicia sessões Codex. Os subagents são iniciados pelo Codex nesta sessão, sem token/API key do Codex.
