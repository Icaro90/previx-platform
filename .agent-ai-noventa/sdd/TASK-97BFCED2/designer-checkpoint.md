# Designer checkpoint — Consistência de botões

## Decisão do checkpoint

**Sem ajuste de escopo ou decisão humana necessária.** A hierarquia proposta é coerente: CTA de cadastro e submit de formulário são ações primárias laranjas; Cancelar, filtros, links e ações de linha mantêm variantes neutras; ações contextuais de workflow preservam verbos explícitos; Sair recebe a cor da marca sem mudar seu comportamento.

## Evidência revisada

- `frontend/src/shared/ui/Primitives.jsx:9`: `Button` usa `primary` por padrão. Os consumidores precisam escolher `secondary`/`quiet` explicitamente para controles auxiliares. Não classificar indiscriminadamente todo `<button>` como primário.
- `frontend/src/shared/ui/styles.css:143-186`: o bloco compartilhado final define `.button-primary` com texto branco e `--color-brand` (`#b94120`), `.button-secondary` branca/contornada e `.button-quiet` transparente. A cor primária vem das variáveis compartilhadas; alterações locais de token devem ser avaliadas junto com contraste e hover.
- `frontend/src/shared/ui/styles.css:187-215`: `.logout-button` compartilha a geometria de links, começa transparente e é explicitamente definido em `styles.css:211` com cor neutra. Esta é a causa local concreta do Sair não parecer primário; o Builder deve alterar a classe/variante dedicada, preservando o espaçamento de topbar e estados.
- `frontend/src/app/App.jsx:208`: o botão Sair chama `onLogout` e tem nome acessível textual. A mudança visual não precisa tocar no handler.
- Exemplos atuais de labels a normalizar: `CustomerModal.jsx:64`, `ExtinguisherModal.jsx:28`, `EquipmentCreateModal.jsx:33`, `SaleModal.jsx:28` e `CompleteOrderModal.jsx:40` repetem o nome do recurso após “Salvar”. `OrderModal.jsx:114` usa “Criando…”/“Criar ordem” porque a ação é criar uma OS; aplicar o requisito de salvar somente onde o submit é efetivamente um formulário de salvar, sem converter uma transição contextual em ação ambígua.
- `FamilyEquipmentPage.jsx:98` usa `variant="secondary"` na entrada principal de cadastro, embora seja CTA de criação. É um caso de consumidor a alinhar com o critério `+ Novo` laranja.
- `styles.css:216+` tem regra mobile inicial que reduz o CTA de cabeçalho a ícone; as regras posteriores `styles.css:…` dentro do mesmo breakpoint restauram largura, padding e texto. Preservar a ordem e validar o CSS final em viewport estreita para que “Novo” não desapareça nem quebre.
- `styles.css:127-135` já declara foco visível sólido `3px` com `--focus-ring: #b94120`; regra inicial de foco em `styles.css:2` usa um laranja translúcido, mas a declaração posterior de maior prioridade/ordem deve prevalecer para os controles listados. Confirmar no CSS compilado/inspeção que a borda sólida se aplica à classe `Button`, ao logout e a controles não cobertos. Não enfraquecer o foco ao ajustar cor/hover.
- `styles.css:185-186` mantém estado disabled (`cursor: not-allowed`, opacity `.62`), e o estado loading/disabled dos consumidores usa o atributo `disabled`. Manter indicação e leitura do estado durante o rename.
- A auditoria seletiva via `rg` encontrou estilos de botões por tema para filtros, quick actions e row-actions; eles são controles de apoio e não devem ser convertidos para CTA primária. A regra geral de `.button-primary`/variantes permanece no shared stylesheet; não duplicar overrides genéricos no final dos CSS temáticos.

## Recomendações de implementação

1. Fazer o Sair usar a variante primária de forma dedicada ou compartilhar os mesmos tokens de primária, sem perder o `min-height` e alvo clicável já fornecidos pela classe compartilhada.
2. Alinhar labels de criação a `+ Novo` e de gravação de formulário a `Salvar`/`Salvando…`; manter “Entrar”, “Desabilitar”, “Confirmar etapa”, “Registrar resultado” (quando não é submit de formulário) e outros verbos de workflow conforme a ação real.
3. Garantir accessible name contextual para o texto visível genérico “Novo” quando necessário; preferir `aria-label` específico ou contexto semântico da página, sem poluir o rótulo visível.
4. Preservar foco sólido, contraste do texto branco sobre `--color-brand`, hover, disabled e área acionável em desktop e mobile. Verificar computed styles após as folhas de tema serem carregadas.
5. Manter Cancelar, filtros, paginação, links, histórico e ações por linha neutros; affordance destrutiva/contextual não deve ser reclassificada só para uniformizar cor.

## Pesquisa e riscos

A hierarquia e clareza de rótulos já estão respaldadas pelas referências anotadas na `spec.md` (GOV.UK, NICE e Material Design; acesso em 2027-01-02). Não há necessidade de pesquisa externa adicional para este checkpoint de CSS/componentes. Riscos remanescentes são cobertura de consumidores fora do mapa, precedência de CSS por tema, foco visível efetivo e acessibilidade do rótulo genérico em contexto; os critérios e validações do Builder/Fixer já cobrem esses pontos.

## Resultado

Checkpoint aprovado para liberar T3. Não editei código de produto. O Builder deve tratar especificamente o `.logout-button` neutro, a CTA secundária de cadastro em `FamilyEquipmentPage.jsx`, os labels de formulário mapeados e os breakpoints/foco; manter ações secundárias e de workflow no nível correto.
