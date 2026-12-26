# Relatório — Análise de novas features Brasa

## Resultado
Discovery concluído sem mudança no código do produto. O SDD prioriza fluxo operacional de OS/lote, registro técnico e rastreabilidade, conversão de vencimentos em agenda/follow-up, estoque, orçamentos/contratos e importação. A análise separa evidência regulatória oficial de padrões de produto publicados por concorrentes.

## Top 3
1. **OS ponta a ponta e vários equipamentos por lote (L):** resolve o salto atual entre aberta e concluída; estrutura recebimento, oficina/campo, pronto e entrega.
2. **Registro técnico e rastreabilidade por serviço/equipamento (L):** histórico estruturado, evidências, selo/lacre e comprovante; depende de validar campos com regulamento vigente antes de checklist.
3. **Agenda e follow-up da carteira de vencimentos (M):** transformar os vencimentos existentes em próxima ação comercial e OS, com regras configuráveis e contato manual primeiro.

## Designer
T2 foi concluída e respondeu ao pedido persistido do Planner. Recomendou conectar vencimentos → agenda/OS → execução → histórico/comprovante; suportar várias unidades e estados de coleta/oficina/entrega; modelar eventos de atendimento e regras configuráveis/versionadas. Sem decisão humana necessária para este discovery. Fontes e limitações regulatórias constam em `spec.md`.

## Validação e limites
- Inspeção read-only de `MvpApplicationService`, modelos de domínio, contrato SDD original e temas React. Nenhum build/teste executado, pois não houve alteração executável.
- Pesquisa web acessada em 2026-12-26: Portal IQ/MDIC e FAQs Inmetro vigentes, além das páginas públicas Zenix, Fragasoft EXTINTORES, Gestão Extintores e gesttAI.
- A análise não substitui interpretação jurídica/normativa. Texto integral das ABNT NBR citadas não foi acessado; não detalhar checklists sem esse insumo.
