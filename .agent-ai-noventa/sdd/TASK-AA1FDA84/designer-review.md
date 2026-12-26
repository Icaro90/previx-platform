# Parecer do Designer — Segurança da aplicação (P2)

Data: 2026-12-26  
Execução: `TASK-AA1FDA84`, checkpoint focado T3, referenciando o threat model aprovado em `TASK-F3AA7F14`.

## Resultado

**Ajustes mínimos necessários antes de liberar Builder.** O caminho do SBOM é compatível; a configuração H2 e o escopo do startup local precisam ser refletidos no SDD. Não há decisão de produto indispensável.

## Evidências verificadas

- `application.properties` habilita H2 Console no perfil padrão. `SecurityConfiguration` deixa `/api/**` autenticado/autorizações específicas e conclui com `.anyRequest().permitAll()`. A interface H2 pode permitir acesso administrativo ao banco sem autenticação do app se o servidor estiver acessível.
- `run.ps1` e `run.sh` fornecem `admin`/`123` como defaults explicitamente locais; README apresenta esses valores para teste local. Nenhum script de backend define bind loopback; o Vite está em 127.0.0.1, mas seu proxy usa `localhost:8080`.
- Backend em mesma origem após build; no dev, Vite proxy chama a API em localhost. Limitar o backend do script de desenvolvimento a loopback é compatível com o uso esperado. Para remover ambiguidade IPv4/IPv6, ajustar proxy Vite e bind de backend para o mesmo endereço literal `127.0.0.1`.
- Configuração JWT atual usa ausência de defaults e validação de campos/chave; não há razão para alterar autenticação. Os defaults `admin`/`123` podem permanecer exclusivamente nos scripts locais, desde que ambos os serviços de desenvolvimento estejam presos a loopback e documentação diga que não são para implantação.
- Não encontrei logging customizado de aplicação em `backend/src/main`. Os scripts gravam stdout/stderr em `backend/data/`, já ignorado pelo Git e fora dos recursos estáticos; não foi necessário ler os logs preexistentes. Não adicionar logging de senha, bearer, convite/reset, segredo ou dados pessoais.
- Ferramentas locais: Gradle Wrapper 9.9.4, Java toolchain 21, Node 24.11.0 e npm 11.6.1. `npm sbom --help` confirma `--package-lock-only` e formatos CycloneDX/SPDX. O plugin oficial CycloneDX Gradle 3.6.1 requer Gradle 8.4+ e Java 8+ (compatibilidade de Java 21 listada), então é candidato compatível; Builder/Fixer devem confirmar execução, resolução e saída.

## Ajustes mínimos para o SDD

1. Desabilitar H2 Console no default; não criar habilitação automática em profile. A aplicação continua usando a base H2 em arquivo sem a UI. Se a equipe precisar da UI depois, abrir uma decisão específica com profile local e bind loopback.
2. Atualizar `run.ps1`/`run.sh` para iniciar o backend com `server.address=127.0.0.1`. Atualizar proxy Vite de `localhost:8080` para `127.0.0.1:8080`; verificar chamada real da UI à API. Manter `admin`/`123` apenas como valores de teste locais por compatibilidade com fluxo já adotado, e registrar a restrição no README.
3. Incluir esses scripts, `frontend/vite.config.js` e README no ownership do Builder. Preservar persistência, contratos e dados; nenhuma alteração a `SecurityConfiguration` é necessária para esta decisão.
4. SBOM: usar o plugin oficial Gradle CycloneDX 3.6.1 e a task `cyclonedxBom`. A documentação do plugin descreve `build/reports/cyclonedx` como diretório padrão; a validação observada nesta execução produziu somente `backend/build/reports/cyclonedx/application.cdx.json` (CycloneDX 1.6), com `xmlOutput: null`. O Builder deve registrar o caminho/formatos efetivamente observados, configurando saída explícita apenas se necessária. Em frontend usar `npm sbom --sbom-format=cyclonedx --package-lock-only --sbom-type=application`, redirecionando saída JSON para `frontend/build/reports/sbom.cdx.json`; confirmar que `build/` fica ignorado. Não adicionar scanner/gate de CVE.
5. Como não há logger customizado e nenhum vazamento foi reproduzido, não adicionar logging de segurança nesta entrega. Incluir revisão estática dos caminhos de logging/erros e afirmar somente o escopo observado. Controles de log operacional, backup, TLS/firewall, secrets externos e CORS/CSP continuam dependentes do deploy.

## Fontes consultadas

- [CycloneDX Gradle Plugin — requisitos e quick start](https://github.com/CycloneDX/cyclonedx-gradle-plugin) (acesso em 2026-12-26): versão 3.x requer Gradle 8.4+; Java 21 está na matriz testada; plugin 3.6.1 gera `cyclonedxBom`/`cyclonedxDirectBom` e saídas padrão em `build/reports/cyclonedx`.
- [Gradle Plugin Portal — CycloneDX](https://plugins.gradle.org/plugin/org.cyclonedx.bom) (acesso em 2026-12-26): versão publicada 3.6.1.
- [npm sbom](https://docs.npmjs.com/cli/commands/npm-sbom/) (acesso em 2026-12-26) e `npm sbom --help` local (npm 11.6.1): formato CycloneDX e leitura lockfile-only disponíveis.
- [OWASP Logging Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html) e [OWASP Secrets Management Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html): não registrar tokens, senhas ou PII sensível; manter segredos fora de código/log.

## Gate

O escopo é aprovado após Planner atualizar `spec.md`, `plan.md` e `tasks.md` com os ajustes 1–5. A task Builder então deve ser liberada; Fixer independente continua obrigatório.
