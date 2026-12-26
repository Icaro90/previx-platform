# Especificação — Segurança da aplicação (P2)

## Solicitação

Revisar segredos e configuração, logs/PII e inventário/SBOM de backend e frontend. Confirmar achados no código antes de alterar. Preservar login/JWT e manter CORS, CSP, TLS, backup e firewall condicionais à topologia de implantação ainda desconhecida.

## Fatos confirmados no repositório

- `backend/src/main/resources/application.properties` não contém valores padrão para usuário, senha ou chave JWT. `AuthSettings` rejeita valores ausentes e chave menor que 32 bytes. Test properties têm credenciais de teste.
- O console H2 está habilitado no perfil padrão (`spring.h2.console.enabled=true`) e `/h2-console` cai em `.anyRequest().permitAll()` na configuração atual. Isso pode expor interface administrativa do banco se a aplicação estiver acessível pela rede; exposição real depende do bind e do ambiente. Não foi encontrado perfil de desenvolvimento/produção que limite essa configuração.
- Os scripts de desenvolvimento `run.ps1` e `run.sh` definem `APP_AUTH_USERNAME=admin` e `APP_AUTH_PASSWORD=123` quando não há override. Eles iniciam o backend sem definir `server.address`; o frontend Vite é ligado a `127.0.0.1` e usa proxy de `/api` para `localhost:8080`. Os scripts também exibem o endereço local. Isto torna os defaults credenciais locais de teste, mas o bind do backend pode permitir acesso de rede conforme o host/firewall. Não há prova de exposição externa nesta verificação.
- Não foram encontrados logger explícitos, `System.out`, `printStackTrace` nem logger de aplicação em `backend/src/main` nos padrões pesquisados. Arquivos de log em `backend/data/` foram tratados como dados locais e não inspecionados.
- `frontend/package-lock.json` existe. `backend/build.gradle` não aplica gerador SBOM. Não há script SBOM no `frontend/package.json`.
- Não há evidência de secret real rastreado nesta verificação. Os arquivos de configuração e scripts devem ser revisados sem copiar valores sensíveis para o SDD.

## Requisitos e critérios de aceite

1. Manter o contrato atual de login, JWT, reset e primeiro acesso; nenhuma chave/credencial real em código, documentação ou logs.
2. Desabilitar H2 Console no padrão sem criar profile que o ligue automaticamente. O backend iniciado por `run.ps1`/`run.sh` deve bindar somente `127.0.0.1`; o proxy Vite deve usar o mesmo endereço literal. Manter `admin`/`123` restrito aos scripts locais de teste e registrar no README que não é credencial de implantação. Verificar o fluxo frontend→API após o bind.
3. Não registrar senha, access token, token de convite/reset, Authorization header, segredo de configuração ou PII sensível em logs. Se não houver logging customizado, não adicionar logging de credenciais; documentar limites dos logs padrão e cobrir sanitização somente se houver código reproduzível.
4. Fornecer comandos reproduzíveis para gerar SBOM CycloneDX: plugin Gradle `org.cyclonedx.bom` 3.6.1, task `cyclonedxBom`, e `npm sbom --sbom-format=cyclonedx --package-lock-only --sbom-type=application`; saída vai a diretórios de build ignorados pelo Git, não contém secrets e informa versões/escopo.
5. Executar compilação/testes aplicáveis e gerar ambos SBOMs; registrar comandos, ferramenta/versão, arquivos gerados e resultado. Não adicionar scanner que bloqueie builds nem política automática de CVE nesta entrega.
6. Registrar TLS, firewall, rotação/armazenamento externo de secrets e backup criptografado como controles do operador condicionados à implantação; não afirmar conformidade sem ambiente conhecido.

## Fora de escopo

CORS/CSP/TLS/headers de borda, servidor/proxy, WAF, secret manager, alteração de JWT/issuer, rotação, MFA, multi-tenant, retenção de logs, centralização de logs, varredura de CVE bloqueante e qualquer mudança de dados persistidos. O bind de loopback se aplica somente aos scripts de execução locais existentes, não define uma política para deployment.

## Referências

- [OWASP Secrets Management Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html) — orientação para guardar, rotacionar e não expor segredos; não há infraestrutura de secrets manager presumida.
- [OWASP Logging Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html) — exclui tokens, senhas e PII sensível de logs.
- [CycloneDX Gradle Plugin](https://github.com/CycloneDX/cyclonedx-gradle-plugin) e [Plugin Portal](https://plugins.gradle.org/plugin/org.cyclonedx.bom) — geração de SBOM para grafo Gradle; a versão deve ser compatível com wrapper e Java 21 no checkpoint.
- [npm sbom](https://docs.npmjs.com/cli/commands/npm-sbom/) — gera SBOM CycloneDX ou SPDX com base no projeto/lockfile. Usar modo determinístico com lockfile e verificar disponibilidade na versão npm local.
- [CycloneDX Gradle Plugin](https://github.com/CycloneDX/cyclonedx-gradle-plugin) — Designer confirmou compatibilidade do 3.6.1 com Gradle Wrapper 9.9.4 e Java 21; execução continua sujeita à validação do Builder/Fixer.
- O backlog geral e a justificativa de prioridade permanecem em [TASK-F3AA7F14](../TASK-F3AA7F14/designer-review.md).
