# Entrega Builder — Marca Previx

**Execução:** `TASK-7FBE3B95` · **Tarefa:** `T3` · **Data:** 2026-12-26

## Alterações
- Atualizei a marca da sidebar e login para `Previx` com o subtítulo `GESTÃO CONTRA INCÊNDIO`.
- Atualizei título e descrição HTML para refletir o posicionamento mais amplo de gestão de equipamentos e serviços de segurança contra incêndio.
- Atualizei os textos de inicialização dos scripts `run.sh` e `run.ps1` para `Previx iniciando:`.
- Atualizei título e descrição inicial do README.
- Mantive issuer JWT `brasa`, nomes de pacotes, identificadores de persistência, credenciais e demais dados sem alteração, conforme parecer T2.

## Validação Builder
- `npm run build` em `frontend/`: exit code 0; Vite transformou 1604 módulos e gerou bundle de produção.
- Busca de `brasa`/`Brasa` e rótulos de marca em fontes frontend, `index.html`, README, scripts e backend encontrou apenas `JwtAccessTokenAdapter.issuer("brasa")`, o identificador técnico preservado pelo Designer.
- Nenhum teste foi adicionado.

## Arquivos alterados
`frontend/src/app/App.jsx`, `frontend/src/themes/auth/Login.jsx`, `frontend/index.html`, `run.sh`, `run.ps1`, `README.md`.

## Revisão
Entrega deixada em `review`; Fixer deve confirmar superfícies, compatibilidade e build de forma independente antes de encerrar T3.
