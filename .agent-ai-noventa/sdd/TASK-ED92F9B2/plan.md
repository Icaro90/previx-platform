# Plano de implementação

## Arquitetura

- Backend: adapter REST de autenticação e configuração Spring Security; casos de uso/portas de autenticação na camada application; identidade configurada em propriedades; tokens JWT stateless com decoder/encoder Nimbus.
- Frontend: tema `auth`, contexto de sessão em memória e cliente API que adiciona bearer e encerra sessão em 401.
- Contrato: same-origin, `POST /api/auth/login`, resposta e propriedades registradas em `auth-api-contract.md`.

## Divisão e revisão

1. Builder backend (T7): dependências, security filter chain, JWT, caso de uso/login e testes específicos. Deve terminar em `review`.
2. Builder frontend (T8): login, sessão em memória, token nas requisições e logout; consome contrato congelado. Deve terminar em `review`.
3. Fixer (T9): validar T7 e T8 separadamente, build/testes e integração do fluxo; comunicar findings ao Builder responsável, que corrige; Fixer revalida. Só aprovar/completar uma tarefa Builder após sua revisão individual.

## Riscos e decisões

- Definir valores locais convenientes sem usar segredo default em produção; segredos por environment variables.
- O token em memória termina após refresh. Sem refresh token nesta entrega.
- Preservar recursos estáticos e login como públicos e proteger apenas APIs de negócio.
