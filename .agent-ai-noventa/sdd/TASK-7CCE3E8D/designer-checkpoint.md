# Checkpoint do Designer — padrão de botões

**Execução:** TASK-7CCE3E8D
**Estado:** concluído; Builder liberado.

## Inventário
- API compartilhada `Button` em `shared/ui/Primitives.jsx`, estilo base e variantes em `shared/ui/styles.css`.
- Variantes observadas: `primary` por padrão, `quiet` e `secondary`. O CSS encontrado define primária/quiet, mas não uma regra explícita `button-secondary`.
- Classes contextuais usadas por ações compactas: `row-action` em listas/ordens e `subtle-link` no dashboard.
- `Sair` é botão nativo `.logout-button` em `app/App.jsx`; não foi localizada regra CSS de logout no primeiro inventário.

## Resultado da revisão
1. Rótulos de criação nos cabeçalhos usam `Novo`/`Nova` conforme o recurso contextual: `Novo` em Clientes, Extintores e Equipamentos; `Nova` em Ordens de serviço e Vendas. `Nova OS` pode permanecer em ações de linha de equipamentos, pois descreve a ação e não é CTA de criação da tela.
2. Hierarquia: primária laranja; secundária neutra com borda; quiet para ações auxiliares; destrutiva vermelha somente para remoção/perda de dados.
3. `Sair` usa estilo quiet de conta, mantendo affordance reconhecível sem cor destrutiva.
4. `.row-action` e `.subtle-link` permanecem contextuais e textuais, compartilhando altura/alinhamento/estados e sem preenchimento primário.
5. Manter foco visível, contraste, disabled/loading, alvos de toque de ao menos 40 px e responsividade.

## Decisão humana
Nenhuma necessária. Implementação liberada.
