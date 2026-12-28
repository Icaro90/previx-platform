# Designer review — Identidade visual abrangente

## Checkpoint

**No architecture adjustment needed.** Esta execução é discovery e não cria Builder. Não há alteração de contrato, arquitetura ou fluxo de dados; as superfícies visuais atuais podem receber uma eventual atualização de marca sem impacto técnico relevante.

## Evidências

- `frontend/src/app/App.jsx:152-153` e `frontend/src/themes/auth/Login.jsx:83` mostram a mesma marca `Previx`, o subtítulo `GESTÃO CONTRA INCÊNDIO` e o ícone `Flame`.
- `frontend/index.html:8` usa `Previx · Gestão contra incêndio` no título.
- A navegação inclui extintores, hidrantes/mangueiras/válvulas, alarmes de incêndio e iluminação de emergência. A chama continua ligada ao domínio do produto, mas pode sugerir extintores mais do que uma plataforma multiequipamento.
- O review anterior em `.agent-ai-noventa/sdd/TASK-7FBE3B95/design-review.md` já recomendou descrever gestão de sistemas/equipamentos de segurança contra incêndio e manter Previx como marca.

## Parecer

- **Marca principal:** manter `Previx`; esta solicitação não traz evidência para reabrir a escolha do nome principal.
- **Ícone:** a chama continua apropriada para comunicar prevenção/proteção contra incêndio e tem leitura imediata. Ela não cobre a amplitude de categorias por si só. Escudo é a alternativa mais neutra, mas pode comunicar segurança genérica; ícone de ativos conectados é mais amplo, porém menos reconhecível como prevenção contra incêndio. Recomendo manter a chama enquanto a prioridade for identificar o setor.
- **Subtítulo:** `GESTÃO DE SEGURANÇA CONTRA INCÊNDIO` é a alternativa de menor risco: mantém o domínio explícito e amplia a leitura para além de combate a incêndio. `GESTÃO DE EQUIPAMENTOS DE SEGURANÇA` é mais curta, mas omite o domínio; `GESTÃO DE SISTEMAS DE PROTEÇÃO CONTRA INCÊNDIO` cobre sistemas, mas é longa para a sidebar.
- **Consistência:** qualquer mudança deve atualizar sidebar, login e título HTML juntos. Conferir legibilidade em sidebar compacta e no cabeçalho estreito do login.

## Decisão e próximos passos

Não há decisão de arquitetura nem pergunta de produto necessária para encerrar esta avaliação. Uma implementação visual futura exige o usuário selecionar o texto final e confirmar se deseja manter a chama ou trocar para uma alternativa. O Planner deve manter esta execução como discovery e não criar Builder até essa solicitação.

Sem pesquisa externa; a decisão depende apenas do contexto e superfícies locais do produto. Não foram executados build ou testes, pois não houve alteração de código.
