# Builder report — T6 local loopback

## Alterações

- `run.ps1` força `SERVER_ADDRESS=127.0.0.1` para o backend Spring iniciado pelo script.
- `run.sh` exporta `SERVER_ADDRESS=127.0.0.1` antes de iniciar o backend.
- `frontend/vite.config.js` envia o proxy `/api` para `http://127.0.0.1:8080`, alinhado ao bind local literal.
- `README.md` explica que o script prende os serviços a loopback e que `admin`/`123` é somente credencial de teste local, imprópria para implantação.

Nenhum arquivo de autenticação/JWT, configuração H2, build ou dependência foi alterado neste T6. A UI continua usando caminhos relativos `/api`; o Vite proxy encaminha ao mesmo IPv4 literal do backend. Não alterei a persistência nem dados.

## Validação observada

- PowerShell parser de `run.ps1`: passou, sem erros sintáticos.
- `npm run build` na pasta `frontend`: passou; Vite 7.3.8 transformou 1612 módulos e gerou `dist` em 2,39 s. O comando foi executado antes do pedido do Planner para serializar npm/Gradle com T4; não rodei mais validações npm após o aviso.
- `bash -n run.sh`: bloqueado, `bash` não está instalado/disponível no PATH desta sessão.
- Conferência UI→API: estática; frontend usa proxy `/api` e alvo coincide com `SERVER_ADDRESS`. Não executei teste end-to-end nem servidor vivo.
- `git diff --check`: bloqueado porque `git` não reconhece este workspace como working tree (`fatal: not a git repository`).

## Estado

T6 deve permanecer em `review` para Fixer independente. A verificação shell e a confirmação end-to-end do backend ficam pendentes de ambiente; nenhum sucesso dessas etapas foi alegado.
