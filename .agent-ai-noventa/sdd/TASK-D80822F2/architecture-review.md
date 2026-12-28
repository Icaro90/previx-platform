# Checkpoint de arquitetura — remoção de códigos one-time

## Resultado

**Checkpoint aprovado com risco de produto aceito no chat; registro interativo Noventa em TASK-5A8A66C2/T3 ainda pendente.**

## Escopo arquitetural

- Remover a opção, resposta de criação, endpoints e telas que emitem ou consomem códigos avulsos de primeiro acesso e de redefinição.
- Preservar JWT Bearer de sessão, que autentica login e chamadas da API.
- Preservar a ação administrativa de marcar `mustChangePassword`, para que a conta existente autentique pelo fluxo normal e seja obrigada a trocar a senha.
- Checar `enabled` no backend antes de autenticar e antes de concluir qualquer fluxo inicial.
- Não apagar colunas nem valores antigos nesta mudança; descontinuar emissão/consumo não exige remoção destrutiva de histórico.

## Dependência e risco

O usuário escolheu reivindicar a conta usando apenas username e cadastrar senha, e confirmou que aceita o risco: quem souber o username pode assumir uma conta habilitada. A frente TASK-5A8A66C2 registrou safeguards no backend para contas desabilitadas, troca obrigatória e JWT Bearer; Builder deve implementar/remover os códigos sem enfraquecer esses controles.

## Decisão

Não é preciso separar o JWT Bearer da remoção de geração de token: o JWT permanece. O requisito atual permite remover os códigos de ativação e reset porque o usuário pediu a retirada da geração de token e o comportamento previamente acordado para reset é exigir mudança no próximo login. Contas existentes marcadas como pendentes precisam de tratamento explícito e nunca devem ser ativadas silenciosamente.

## Liberação

T2 está aprovada em design. T3 pode iniciar depois que a confirmação interativa Noventa em TASK-5A8A66C2/T3 for registrada e o Planner confirmar a dependência. Revisar contratos de `AccountAccessController`, `ExtinguisherApiController`, DTOs, UI de cliente/login, estados pendentes e testes. Não remover o JWT Bearer.
