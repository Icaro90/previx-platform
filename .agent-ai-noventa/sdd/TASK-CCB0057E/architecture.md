# Designer checkpoint — rolagem interna responsiva de tabelas

## Decisão de design

Sem decisão de produto pendente. Liberar implementação com os limites contextuais abaixo. O requisito de rolagem interna deve ser aplicado às tabelas que permanecem visíveis; cartões móveis substitutos podem continuar no mobile se expõem os mesmos dados e ações.

## Padrão para listas de página

- Use a altura real disponível: viewport dinâmica (`100dvh`, com fallback) menos cabeçalho sticky, título/toolbar e paginação. Prefira a página em flex/grid com `min-height: 0` e a região da lista recebendo o espaço restante. Evite aplicar `100vh` diretamente ao wrapper e criar um segundo scroll externo.
- Wrapper com `min-width: 0`, `min-height: 0`, `overflow: auto` para os dois eixos e largura mínima legível na tabela. Barras aparecem quando o conteúdo exceder a área.
- Cabeçalho sticky é adequado em listas altas, desde que permaneça dentro do mesmo wrapper de rolagem e não cubra foco ou primeira linha.
- A região focável precisa de `tabIndex=0`, rótulo acessível descrevendo a tabela e foco visível. Preserve a navegação normal por teclado dentro da tabela.
- Toolbar e paginação ficam fora do wrapper e visíveis; não podem ser consumidas pela altura calculada da tabela.

## Exceções contextuais

- Tabelas pequenas do dashboard mantêm altura natural enquanto couberem. Se excederem, usam um limite compacto contextual e rolagem interna. Não crescem até a altura total da janela.
- Não foi encontrada tabela dentro de modal no inventário. Modais mantêm o limite/scroll do `.modal-card`. Caso uma tabela modal seja encontrada no escopo, limitar o wrapper à área interna restante do modal e evitar dois scrolls verticais concorrentes; o eixo horizontal pode permanecer no wrapper.
- Em `extinguishers.css`, `family-equipment.css` e `hydrant-family.css`, a tabela é escondida abaixo de 760 px, mas há cartões móveis substitutos. Preservar os cartões se oferecerem as mesmas informações e ações; a regra não equivale a remover conteúdo. Para desktop/tablet onde a tabela está visível, aplicar os dois eixos de scroll normalmente.
- OS já alterna a apresentação da tabela em viewport estreito; não forçar simultaneamente uma tabela larga e cards sem necessidade. Garantir que a representação ativa contenha as mesmas ações e não gere scroll aninhado inesperado.

## Riscos e validação para Builder/Fixer

- `body` tem `min-width: 320px`, `.topbar` é sticky e `.page-content` usa padding vertical; altura deve ser medida no layout da página, sem incluir uma segunda vez os 65 px do cabeçalho (58 px no breakpoint móvel).
- Testar viewport baixo e estreito, lista paginada, dashboard, ordens de serviço, carteira de vencimentos e modal de criação/edição. Confirmar que a página não cresce por causa da lista, eixos só rolam quando necessário, toolbar/paginação continuam acessíveis, cabeçalho sticky não oculta conteúdo e regiões têm foco visível.
- Confirmar conteúdo equivalente entre tabela desktop e cartões móveis de extintores, equipamentos por família e hidrantes.

## Evidências

- Base compartilhada: `frontend/src/shared/ui/styles.css` define `.table-scroll { width:100%; overflow:auto }`, cabeçalho sticky da aplicação e `.modal-card` responsivo.
- Alternativas móveis: `frontend/src/themes/extinguishers/extinguishers.css`, `frontend/src/themes/fire-safety/family-equipment.css` e `frontend/src/themes/hydrants/hydrant-family.css` escondem `.table-scroll` no breakpoint de 760 px e exibem cartões substitutos.
- O SDD lista tabelas de clientes, equipamentos/famílias, carteira de vencimentos, dashboard, extintores, hidrantes, vendas e ordens de serviço. Os componentes existentes já usam wrappers com `role=region`, `tabIndex=0` e rótulos em várias dessas telas; uniformizar os restantes sem duplicar regiões.
