# Plano — Dados de demonstração locais

## Objetivo

Fazer o fluxo local usual iniciar com massa demonstrativa já disponível, mantendo a carga idempotente e separada do banco operacional padrão.

## Solução proposta

1. Preservar `TestDataSeedRunner` e o datasource isolado do perfil `testdata`.
2. Definir o fluxo local de `bootRun` para selecionar `testdata` por padrão apenas quando o desenvolvedor não informar perfil; uma seleção explícita continua prevalecendo.
3. Não anexar seed ao `compileJava`/`build`: a carga depende de datasource e acontece no startup da aplicação. Documentar o comando como build + inicialização.
4. Validar inicialização, saúde, contagens e idempotência ao iniciar duas vezes; confirmar que o banco padrão `extintores` não recebeu linhas DEMO.
5. Remover somente processo/banco temporário criado exclusivamente pela validação, preservando o banco local do usuário e os artefatos de evidência.

## Dependências e divisão

- T1 Planner consolida requisito e envia checkpoint de arquitetura.
- T2 Designer revisa isolamento, ativação de perfil e critérios de validação.
- T3 Builder (pendente de T2) ajusta o caminho de execução local e documentação/comandos, sem alterar o conteúdo de fixture fora do necessário.
- T4 Fixer (dependente de T3) revisa contrato e segurança e valida build, inicialização, health e idempotência.

## Risco

Ativar `testdata` por padrão no fluxo local pode surpreender quem espera usar a base `extintores`. A proposta mantém os dois arquivos H2 separados e exige que o perfil explícito informado pelo usuário prevaleça. Se essa interpretação não representar o esperado, pausar para decisão humana antes de implementação.
