# Previx

MVP full-stack para prestadoras de serviços de segurança contra incêndio, com gestão de clientes, equipamentos, inspeções e manutenção. O backend Spring e o frontend React ficam em pastas separadas.

## Agent AI Noventa

A aplicação está dividida em [`backend/`](backend/) (Java 21, Spring Boot, arquitetura hexagonal) e [`frontend/`](frontend/) (React + Vite, módulos por tema). A CLI, os papéis e o estado do Noventa ficam em [`.agent-ai-noventa/`](.agent-ai-noventa/), com o código da CLI em [`.agent-ai-noventa/cli/`](.agent-ai-noventa/cli/).

Noventa oferece os papéis Planner, Designer, Builder e Fixer, acompanha tarefas e dependências, registra mensagens e mantém artefatos SDD. Nesta versão, ela organiza o trabalho e prepara prompts; não executa modelos de IA.

### Execução paralela no Codex

Neste workspace, o Codex é o executor e deve usar seus subagents nativos para frentes independentes. O Codex coordena e integra os resultados, mostra o status individual dos agents e registra tarefas e decisões no Noventa. A CLI do Noventa não inicia sessões Codex; essa coordenação acontece na sessão Codex ativa e não exige um token do Codex.

Toda entrega de Builder fica em revisão até um Fixer independente validar o código, os contratos e os comandos relevantes. Se houver correções, o Fixer revalida antes de concluir a tarefa.

As instruções persistentes para sessões futuras estão em [`AGENTS.md`](AGENTS.md) e [`.agent-ai-noventa/context/project-context.md`](.agent-ai-noventa/context/project-context.md).

Exemplos, a partir da raiz do repositório:

```powershell
node .agent-ai-noventa/cli/dist/cli/index.js agents
node .agent-ai-noventa/cli/dist/cli/index.js run "Criar uma API de exemplo"
node .agent-ai-noventa/cli/dist/cli/index.js status
```

`run` cria uma execução e indica o próximo prompt do Planner. A CLI mostra os comandos disponíveis com:

```powershell
node .agent-ai-noventa/cli/dist/cli/index.js help
```

## Executar o MVP

Requer Java 21, Node.js 20.11+ e npm. No Windows, abra PowerShell na raiz do projeto:

```powershell
.\run.ps1
```

Em Bash/Git Bash, também é possível executar `bash ./run.sh`. Os scripts iniciam frontend e backend e encerram ambos com Ctrl+C. Para teste local, os padrões são usuário `admin` e senha `123`; você pode sobrescrevê-los pelas variáveis `APP_AUTH_USERNAME`, `APP_AUTH_PASSWORD`, `APP_JWT_SECRET` e `APP_JWT_EXPIRATION_SECONDS`. Os scripts prendem o backend e o frontend a `127.0.0.1`; o proxy local encaminha `/api` para o backend nesse endereço. As credenciais padrão são somente para desenvolvimento local e não devem ser usadas em implantação. Em produção, configure credenciais e chave seguras e defina explicitamente a interface de rede conforme o ambiente. Acesse o frontend em `http://127.0.0.1:5173` e o backend em `http://127.0.0.1:8080`. O token fica em memória no navegador; atualizar a página exige novo login.

O usuário inicial configurado por ambiente é o administrador. Depois de entrar, abra **Usuários** para criar um convite e compartilhar o código com a pessoa por um canal externo. O convite vale por 24 horas e só pode ser usado uma vez. Na tela de login, a pessoa escolhe **Tenho um convite**, informa o código e define uma senha de 12 a 72 caracteres; depois volta ao login normalmente.

O Gradle compila o React e empacota os arquivos em `backend/build/resources/main/static/`; o Spring serve o painel e a API na mesma origem. O H2 persiste os dados em `backend/data/`.

## Compilar o backend e frontend

```powershell
cd frontend
npm run build
cd ..\backend
.\gradlew.bat build
```

## Recompilar a CLI

Requer Node.js 20.11+ e npm:

```powershell
cd .agent-ai-noventa/cli
npm install
npm run build
```
# Dados locais de demonstração

Para iniciar o backend com a massa fictícia, rode na pasta `backend`:

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=testdata"
```

Esse perfil é opt-in. Ele usa `backend/data/previx-testdata.mv.db`, separado do banco normal `backend/data/extintores`, e preserva a massa entre reinícios. A inicialização verifica a URL antes do Hibernate atualizar o schema; qualquer destino diferente do arquivo H2 dedicado é recusado.

A carga é idempotente e pode ser repetida a cada inicialização. Os registros são fictícios e identificados pelo prefixo `DEMO-T7CFF5345`. São criados clientes, equipamentos, grupos, vendas, ordens e itens para todos os tipos, estados, etapas, modos de execução, resultados e faixas de datas suportados. Nenhum usuário ou senha padrão é criado. Use a conta admin configurada pelo ambiente; contas de cliente para testes de isolamento devem ser provisionadas separadamente.

O backend não cria metadados de evidências sem arquivo associado. Os fluxos de upload/listagem precisam de armazenamento configurado e devem ser validados à parte. A base de demonstração não é apagada ao reiniciar o serviço; remova-a somente quando quiser descartar explicitamente os dados locais de demonstração.
