# Designer checkpoint — padrão de botões

## Veredito

Checkpoint concluído. Não há decisão de produto pendente; liberar o Builder.

## Recomendações

- Mantenha uma API compartilhada pequena para variantes de botão: primária (laranja, ação principal), secundária (superfície clara/borda), quiet/terciária (ação auxiliar compacta) e destrutiva (vermelho reservado a perda/remoção). Corrija o estado atual em que `Button` aceita `secondary`, mas `styles.css` não fornece `.button-secondary`.
- Centralize no estilo compartilhado altura, tipografia, peso, padding, gap de ícone, raio e transições. Preserve ajustes de largura/posição por tema; temas não devem redefinir cores/identidade das mesmas variantes.
- Preserve foco visível e estados disabled/loading. O CSS global já tem foco visível e opacidade para `:disabled`; verifique que novas regras de hover/transform não ocultem esses estados. Use alvos de toque de pelo menos 40 px (preferivelmente 44 px em controles móveis).
- Não aplique preenchimento de CTA primário a toda ação. `.row-action` e `.subtle-link` continuam ações contextuais discretas, com tokens de texto/hover/foco compartilhados. Ações destrutivas precisam de sinalização semântica/visual própria.
- Em títulos de páginas, remova o nome do recurso do CTA quando o cabeçalho já nomear claramente a tela: `Novo` para clientes, extintores e equipamentos; `Nova` para ordem de serviço e venda. Ícone pode permanecer. Em empty states e formulários, mantenha rótulos descritivos quando o contexto local não for suficiente (por exemplo, `Cadastrar primeiro extintor`, `Salvar equipamento`).
- Use `Sair` com variante quiet/secundária e escala compartilhada no topbar. É encerramento de sessão, não exclusão de dados; não usar vermelho destrutivo.
- A `Button` atual usa `<button>` nativo e encaminha props, preservando semântica e `disabled`. Mantenha essa composição; não transforme links de navegação em botões ou vice-versa.

## Riscos e limites

- A regra “Novo/Nova” depende do substantivo contextual da página; conferir nomes reais antes de encurtar e não alterar mensagens de estado ou textos internos de modal por generalização.
- Botões nativos, `row-action` e ações em menus podem ter estilos locais. Harmonizar tokens e estados sem alterar fluxo, permissões, semântica ou comportamento de ações existentes.
- A ausência de CSS para `.button-secondary` pode fazer ações atuais dependerem acidentalmente do estilo base. Criar um estilo explícito e revisar seus usos (`Tentar novamente`, `Atualizar`, ações contextuais de vencimentos).

## Evidências

- `frontend/src/shared/ui/Primitives.jsx`: `Button({ variant = "primary" })` compõe classes e encaminha props.
- `frontend/src/shared/ui/styles.css`: existem `.button-primary`, `.button-quiet` e foco global; `.button-secondary` e `.logout-button` não têm regra compartilhada localizada. `.button` atual tem 38 px de altura mínima.
- `frontend/src/app/App.jsx`: `Sair` é botão nativo no topbar, sem variante compartilhada.
- CTAs atuais incluem `Novo extintor`, `Novo cliente`, `Novo equipamento`, `Nova ordem de serviço`/`Nova ordem` e `Registrar venda`. O contexto da página torna o rótulo curto adequado nas ações de criação do cabeçalho.
- `row-action` aparece em tabelas e cards móveis como ação contextual compacta; deve permanecer separado da hierarquia de CTA primário.
