# Specification

## Solicitação original
Padronizar rótulos, design e cores dos botões do sistema; usar Novo/Nova conforme gênero, evitar rótulos específicos redundantes e ajustar botão Sair.

## Requisitos refinados
- Botões de criação em telas cujo título/contexto já identifica o recurso usam apenas `Novo` ou `Nova`, com gênero conforme o substantivo do recurso; não repetir o nome do recurso no rótulo.
- Definir convenção única de tamanho, altura, tipografia, peso, espaçamento ícone-texto, borda e estados para variantes compartilhadas.
- Definir paleta semântica consistente: ação primária, secundária/neutra, destrutiva e ações contextuais/terciárias.
- Ajustar o botão `Sair` para participar da linguagem visual e escala do sistema, mantendo aparência de ação de conta discreta e identificável.
- Inventariar usos do componente `Button`, botões nativos e classes locais como `row-action`/`subtle-link`; escopo deve padronizar variantes sem transformar toda ação textual em botão principal.
- Respeitar semântica de HTML, foco visível, disabled/loading, nomes acessíveis e contraste. A harmonização visual não pode apagar a diferença de ações destrutivas.

## Inventário inicial
- Componente compartilhado: `frontend/src/shared/ui/Primitives.jsx`, `Button({ variant = "primary" })`; estilos em `frontend/src/shared/ui/styles.css`.
- Variantes encontradas em uso: `primary` (default), `quiet` e `secondary`. O CSS compartilhado define `.button-primary` e `.button-quiet`, mas o inventário inicial não encontrou regra `.button-secondary`, indicando variante usada sem estilo próprio.
- Ações de linha usam `.row-action` em várias áreas; links de ação do dashboard usam `.subtle-link`. São ações contextuais compactas e precisam de tokens/alinhamento coerentes, sem necessariamente adotar o mesmo preenchimento dos botões de formulário.
- `Sair` é botão nativo `.logout-button` no topo em `frontend/src/app/App.jsx`; inventário não encontrou regra CSS específica para `.logout-button`.
- Rótulos de criação incluem, entre outros, “Novo cliente”, “Novo equipamento”, “Nova ordem de serviço” e “Registrar venda”; modal/formulário e avisos de estado precisam manter rótulo descritivo quando o contexto não é suficiente.

## Convenções propostas para validação do Designer
- Ação de criação na página: `Novo`/`Nova` conforme gênero do recurso; tela de equipamentos usa `Novo`? Confirmar substantivo visível/título no contexto; recomenda-se manter `Novo` apenas se houver substantivo masculino contextual claro, caso contrário `Nova` para “nova ficha/cadastro” é possível, mas deve ser escolhido pelo texto da interface.
- Botão primário: laranja, uso para ação principal/submissão; secundário: superfície clara com borda neutra; quiet/terciário: texto/contorno leve para ações auxiliares; destrutivo: vermelho reservado para desativar/excluir/encerrar sessão apenas quando a ação for realmente destrutiva.
- Padronizar altura, line-height, fonte, raio, padding horizontal, gap de ícone e estados hover/focus/active/disabled/loading em CSS compartilhado; temas podem ajustar largura/layout, não redefinir identidade visual.
- `Sair` é ação de sessão, não equivalente a excluir dados: recomendar variante secundária/quiet discreta, sem vermelho destrutivo, mantendo affordance e alvo de toque acessível.

## Decisão humana
Nenhuma decisão humana foi necessária. Designer confirmou `Novo` para telas cujo recurso contextual é equipamento (masculino), `Nova` para ordem e venda, e variante quiet para `Sair`.
