# Plano — tabelas com rolagem interna responsiva

## Estado
T1 do Planner e T2 do Designer concluídas. O Builder implementou as áreas de rolagem de viewport, dashboard compacto e alternativas móveis. O build do frontend passou; aguarda revisão independente do Fixer.

## Estratégia
1. Inventariar tabelas/contêineres e estilos atuais; diferenciar listas principais de cards de dashboard e conteúdo modal.
2. Designer valida o padrão para altura responsiva, overflow vertical/horizontal, cabeçalho, teclado/acessibilidade e comportamento móvel. Confirmar se conteúdo de dashboard e modal deve ficar em limites contextuais menores.
3. Builder aplica classe de página para listas principais, usa CSS compartilhado com `100dvh`/fallback e `min-height:0`, adiciona regiões focáveis a todos os wrappers e mantém cartões móveis equivalentes roláveis.
4. Fixer valida todas as telas e resoluções pertinentes, incluindo scroll horizontal, vertical, foco por teclado, toolbar/paginação e as regras móveis que hoje escondem tabela.

## Padrão recomendado para o Designer avaliar
- Contêiner em layout flex/grid com `min-height: 0`, `min-width: 0`, `overflow: auto` e altura máxima calculada do viewport; usar `100dvh` com fallback adequado.
- Preferir a altura disponível no conteúdo após heading/toolbar/paginação (`minmax(0, 1fr)`/flex), evitando simplesmente fixar `max-height: 100vh` e causar overflow adicional.
- Listas principais ocupam o espaço disponível; dashboard usa limite compacto contextual; modal respeita `max-height` do modal e controla sua tabela sem criar duplo scroll confuso.
- Tabela mantém largura mínima/colunas legíveis e permite scroll-x no wrapper; cabeçalho sticky só se não conflitar com o contexto de scroll.
- Manter `role=region`, `tabIndex=0`, rótulo acessível e indicador de foco para scroll por teclado.

## Verificação prevista
- Cobrir cada ponto de tabela do inventário no desktop e viewport móvel.
- Verificar que documento não cresce por causa da lista, ambas as barras aparecem apenas quando conteúdo excede o wrapper, e usuários de teclado conseguem percorrer a região.
- Inspecionar casos com paginação, tabelas compactas do dashboard e modais.
- Registrar build e testes executados; não presumir validação sem execução.
