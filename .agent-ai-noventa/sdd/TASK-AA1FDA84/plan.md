# Plano — Segurança da aplicação (P2)

## Objetivo

Entregar controles locais verificáveis para configuração do console H2, evitar vazamento de credenciais em logs e criar inventários de dependências reproduzíveis. Não depender de infra externa nem alterar autenticação.

## Achados e sequência

1. Confirmados pelo Planner: defaults vazios + validação de secrets já existem; console H2 habilitado no perfil padrão apesar de `anyRequest().permitAll()`; logging customizado não encontrado; SBOM ausente; lockfile npm presente.
2. Designer T3 aprovou: desabilitar H2 Console no padrão; scripts locais do backend bindam `127.0.0.1`; proxy Vite usa `127.0.0.1`; manter `admin`/`123` somente nos scripts locais com aviso de que não serve para implantação; usar CycloneDX Gradle 3.6.1 e `npm sbom --package-lock-only`.
3. T4 trata configuração H2 e SBOM, com ownership em `application.properties`, `backend/build.gradle` e `frontend/package.json`.
4. Em paralelo, T6 trata somente startup local, com ownership em `run.ps1`, `run.sh`, `frontend/vite.config.js` e README, se necessário. Verifica frontend→API após o bind; não define deployment policy.
5. Cada Builder recebe Fixer independente: T5 revisa T4 (H2/SBOM) e T7 revisa T6 (scripts/bind). Ambos preservam JWT e dados; SBOMs ficam em diretórios ignorados de build.

## Ownership

- T4 Builder: `backend/src/main/resources/application.properties`, eventual profile apenas se Designer aprovar, `backend/build.gradle`, `frontend/package.json` somente para script. Não tocar scripts de execução.
- T6 Builder: `run.ps1`, `run.sh`, `frontend/vite.config.js` e README, se necessário; manter alterações disjuntas e não tocar config/Gradle/npm.
- Fixers: T5 revisa T4; T7 revisa T6. Executar validações sem editar código até registrar achados.
- Nenhuma alteração em `SecurityConfiguration`, DTOs/auth, esquema ou dados H2. Caso a solução de console precise tocar `SecurityConfiguration`, suspender e pedir novo Designer gate por causa de headers/frame policy e superfície de segurança.

## Riscos e tradeoffs

- H2 Console fica desabilitado no default; qualquer reintrodução para uso local exige decisão futura específica com bind loopback.
- `admin`/`123` continua sendo credencial fraca nos scripts locais; loopback limita a exposição remota do fluxo de desenvolvimento, sem torná-la apropriada para qualquer ambiente exposto.
- SBOM enumera componentes, mas não prova ausência de CVEs nem substitui revisão; não será adicionado gate de scanner.
- O ambiente de implantação é desconhecido; TLS, firewall, rotação externa de secrets, logs operacionais e backups permanecem recomendações condicionais.

## Comandos de validação esperados

- Backend: `cd backend; .\gradlew.bat test` (e `build` se aplicável).
- Frontend: `cd frontend; npm test; npm run build`.
- SBOM: comando Gradle oficial e `npm sbom --sbom-format=cyclonedx --package-lock-only`, após confirmar suporte pela versão npm local.
- Fixer registra explicitamente limitações do pipe Windows: se não houver XML, não marcar testes HTTP/integração como aprovados.
