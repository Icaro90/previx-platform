# Especificação — Revisão UX Previx

## Solicitação
Revisar layout, simplicidade, experiência de usuário e fluxos ponta a ponta do Previx; avaliar mudanças úteis; consultar fontes públicas atuais de concorrentes brasileiros e referências adjacentes. Esta execução é análise de produto e planejamento. Não altera código ou produto.

## Escopo observado
- Revisão estática da `main` em `133f083` (merge de PR #26; PR #25 também está incluído no histórico da main segundo o contexto da execução).
- Frontend React por temas: autenticação, visão geral, clientes, extintores, equipamentos contra incêndio, vencimentos, ordens de serviço, conclusão/evidências, vendas e administração de usuários.
- Pesquisa de páginas oficiais públicas de seis concorrentes diretos do segmento e uma referência adjacente de manutenção/serviços.
- Inventário das jornadas, achados priorizados com evidências do repositório e fontes, riscos, recomendações, questões de produto e checkpoint do Designer.

## Fora do escopo / limites
- Sem alterações de produto, implementação, branch, PR, teste funcional ou teste visual em dispositivos.
- Não houve acesso autenticado às aplicações dos concorrentes nem teste com usuários. As páginas concorrentes são evidência de posicionamento e funcionalidades anunciadas, não validação independente da qualidade/uso dos seus produtos.
- Revisão de código e fluxos estática: não comprova ergonomia visual real em viewport, latência, acessibilidade completa ou entendimento por usuários.
- Não fazer alegações regulatórias com base em marketing de fornecedor.

## Critérios de aceite da análise
1. Inventariar páginas e jornadas no Previx com referências de arquivos.
2. Identificar pontos de atrito/oportunidades com impacto e confiança explicitados e evidência concreta.
3. Comparar padrões concorrentes e adjacentes, distinguindo demonstração observável, texto comercial e capacidades que parecem ainda em desenvolvimento.
4. Recomendar prioridades com critério de sucesso e dependências; apontar o que convém preservar.
5. Identificar decisões de produto que só o usuário pode resolver, sem inventar regras.
6. Persistir relatório/artefatos Noventa e solicitar checkpoint do Designer antes de encerrar.

## Hipóteses e decisões
- Hipótese de análise: cliente/equipamento/OS são os objetos principais do domínio; a OS deve conectar vencimento, atendimento, registro técnico e histórico.
- Não assumimos que Previx precise ter ERP, emissão fiscal, estoque ou automação de WhatsApp para atingir o objetivo solicitado.
- Consolidação de navegação entre “Extintores” e “Equipamentos” é hipótese a testar, não decisão tomada: extintores parecem ter cadastro/histórico especializados enquanto Equipamentos cobre várias famílias.
- Política de papéis (ADMIN/USER) e prazo de sessão são tratados como regras já estabelecidas, não reavaliados nesta análise.

## Fontes externas
Páginas oficiais abertas em 2026-12-27; URLs e limitações estão no relatório `report.md`.
