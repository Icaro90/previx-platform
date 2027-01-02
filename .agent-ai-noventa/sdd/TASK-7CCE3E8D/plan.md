# Plano — padrão visual e semântico de botões

## Estado
T1 (Planner) e T2 (Designer) concluídas; T3 (Builder) em implementação.

## Estratégia
1. Designer valida convenções propostas, especialmente rótulos curtos Novo/Nova em cada contexto, hierarquia de variantes, destrutivo vs sair, acessibilidade e limites para ações de linha. Conclusão: não há decisão humana pendente; `Sair` é ação quiet de conta; `.row-action` e `.subtle-link` continuam contextuais, compartilhando geometria e estados sem virar CTAs primários.
2. Builder centraliza as variantes em `shared/ui/styles.css`, atualiza rótulos de ações de criação nos cabeçalhos de tela e integra `.logout-button` ao padrão.
3. Fixer verifica usos globais das variantes e classes, estados de teclado/disabled/loading, responsividade e diferenciação destrutiva; valida build e testes pertinentes.

## Escopo provável de implementação
- Camada compartilhada `Button` e tokens/classes de estilo.
- Pontos que renderizam botões de criação, botões secundários, chamadas compactas de linha e logout.
- CSS de tema somente onde houver override que contradiz o padrão; preservar layout específico do tema.
- Modal/formulário: manter rótulos como “Salvar cliente” e “Criar ordem” se necessários para clareza; o encurtamento `Novo/Nova` aplica-se ao CTA de criação na tela cujo contexto nomeia o recurso, não a qualquer botão do fluxo.

## Critérios de validação
- Usos de `Button` usam variantes definidas e documentadas; não permanece variante visual sem regra CSS.
- Botões equivalentes têm escala, tipografia, padding, altura e gap de ícone uniformes, incluindo breakpoints, sem reduzir alvos interativos a menos de 40 px em contextos touch.
- CTA de criação da tela usa apenas `Novo`/`Nova` conforme o substantivo contextual e não duplica o recurso; rótulos fora da tela continuam claros.
- `Sair` integra o sistema visual, continua fácil de identificar e não usa cor destrutiva reservada a remoção/perda de dados.
- Ações destrutivas continuam visual e semanticamente distintas; foco visível, contraste, disabled/loading e nomes acessíveis permanecem.
- Verificar todos os temas consumidores e estados responsivos; registrar build/testes realmente executados.

## Decisões do Designer
- O título visível já nomeia o recurso nas telas Clientes, Extintores, Equipamentos hidráulicos, sistemas de alarme/iluminação, Ordens de serviço e Vendas; os CTAs respectivos usam `Novo` ou `Nova` conforme o substantivo do recurso.
- Na tela de equipamentos, “equipamento” é o termo contextual e masculino; usar `Novo`.
- `primary`: laranja; `secondary`: superfície branca com borda neutra; `quiet`: ação auxiliar sem destaque; `destructive`: vermelho somente para remoção ou perda de dados.
- `Sair` encerra a sessão e usa o tom quiet de conta, sem vermelho destrutivo.
- `.row-action` e `.subtle-link` continuam links de ação/contextuais em forma de botão textual. Compartilham altura mínima, tipografia, foco e hover; não devem receber preenchimento primário.
- Preservar alvo de toque de pelo menos 40 px, foco visível, estados desabilitados e layout compacto móvel.
