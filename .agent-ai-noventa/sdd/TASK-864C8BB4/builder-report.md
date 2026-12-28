# Builder report — Modal de desabilitação de cliente

## Alteração

- `frontend/src/themes/customers/Customers.jsx` abre o `Modal` compartilhado ao escolher Desabilitar.
- O modal identifica a empresa e mantém o aviso existente sobre histórico e novos vínculos.
- Cancelar, X e backdrop fecham sem enviar PATCH. A saída do modal fica bloqueada enquanto o PATCH está em andamento.
- Confirmar envia `PATCH /api/customers/{id}/status` com `{ active: false }`, preserva os callbacks existentes e impede envios duplicados com guarda síncrona.
- Reativar continua imediata, sem confirmação.

## Validação

- `npm test` em `frontend/`: passou, 34/34.
- `npm run build` em `frontend/`: não executou; `vite` não está instalado nesta worktree (`'vite' não é reconhecido...`). Não tentei instalar dependências pela rede.
- `git diff --check`: sem erros de whitespace; o Git reportou somente avisos de conversão LF/CRLF nos arquivos de estado Noventa já alterados nesta worktree.

## Limitações

- Não há testes de interação React para esta tela no conjunto atual; a validação independente do Fixer deve inspecionar abertura, cancelamento sem requisição, confirmação única, falha e reativação.
- A implementação permanece em revisão até o Fixer registrar seu resultado.
