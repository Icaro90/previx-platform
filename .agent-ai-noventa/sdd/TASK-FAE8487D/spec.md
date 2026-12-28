# Especificação — Identidade visual abrangente

## Solicitação
Avaliar se o ícone de chama representa bem um produto que agora cobre várias categorias de equipamentos de segurança contra incêndio e sugerir alternativas para o subtítulo atualmente exibido como “Gestão contra incêndio”. Esta execução é discovery; não alterar a interface nem escolher a marca sem validação do usuário.

## Evidências do repositório
- O produto já usa a marca **Previx** na navegação e no login. O subtítulo atual é `GESTÃO CONTRA INCÊNDIO` e o ícone é `Flame` do lucide-react, em `frontend/src/app/App.jsx` e `frontend/src/themes/auth/Login.jsx`.
- Há telas para extintores, hidrantes/mangueiras/válvulas, alarmes de incêndio e iluminação de emergência. A descrição do HTML já usa “Gestão operacional de equipamentos e serviços de segurança contra incêndio.”
- Uma entrega anterior de marca (`TASK-7FBE3B95`) escolheu Previx e preservou o subtítulo/ícone no primeiro corte; seu Designer avaliou que a marca visual podia ser feita sem decisão pendente. A pergunta atual é um refinamento de posicionamento após a ampliação do escopo.

## Avaliação preliminar
A chama continua semanticamente ligada ao domínio de prevenção e segurança contra incêndio, então não fica incorreta só porque o produto cobre mais de um equipamento. Ela, porém, sugere fogo/extintores com mais força do que gestão operacional. Um ícone abstrato de proteção (escudo) ou de ativos (quadrados/círculos conectados) representaria melhor múltiplas famílias, mas comunica menos diretamente a área de atuação. Recomenda-se manter a chama enquanto a prioridade for reconhecimento imediato do setor; considerar escudo/ativos se o objetivo principal for comunicar plataforma multiequipamento.

## Alternativas para o subtítulo
1. **GESTÃO DE EQUIPAMENTOS DE SEGURANÇA** — ampla e direta; não explicita o domínio incêndio.
2. **GESTÃO DE SEGURANÇA CONTRA INCÊNDIO** — mudança pequena, mais precisa e abrangente que a atual.
3. **EQUIPAMENTOS E SERVIÇOS DE SEGURANÇA** — destaca operação e serviços, mas pode soar amplo demais.
4. **GESTÃO DE SISTEMAS DE PROTEÇÃO CONTRA INCÊNDIO** — cobre equipamentos e sistemas; é mais técnico e comprido.
5. **OPERAÇÃO DE SEGURANÇA CONTRA INCÊNDIO** — conciso e operacional, porém menos explícito sobre cadastro/ativos.

## Escopo e aceite desta execução
- Atualizar a marca da aplicação e do login para usar o ícone de escudo e o subtítulo aprovado pelo usuário.
- Atualizar o título e a descrição HTML para refletir a identidade aprovada.
- Preservar a marca principal Previx e os identificadores técnicos.
- Fixer valida independentemente a implementação antes de concluir.

## Decisão do usuário
- Ícone: escudo.
- Subtítulo: “Gestão de equipamentos de segurança”.
