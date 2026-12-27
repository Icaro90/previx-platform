# Plano — Revisão UX Previx

## Método
1. Conferir instruções Noventa, estado da main e estrutura React.
2. Mapear páginas/jornadas pelo código de composição, labels e regras de fluxo.
3. Ler páginas oficiais de concorrentes e referência adjacente; distinguir capacidade anunciada, demo/artefato visível e marketing.
4. Sintetizar achados priorizados, critérios e dependências em `report.md`.
5. Solicitar ao Designer revisão persistida do escopo, riscos, necessidade de pesquisa complementar e decisões humanas; integrar a resposta antes de fechar.

## Decomposição e dependências
- T1 Planner: inventário de páginas, revisão estática das jornadas, benchmark com fontes públicas, relatório de achados e recomendações. Estado: em revisão pelo Designer.
- T2 Designer: checkpoint obrigatório dos requisitos, plano e achados, dependente de T1. Deve registrar se há ajustes de arquitetura/fluxo, riscos e decisão humana ou “sem revisão de design necessária” com justificativa.
- Sem Builder/Fixer: execução é análise, não implementação; nenhum código será alterado.

## Critérios para prioridade
- P0: bloqueio ou risco de registro incorreto no fluxo central.
- P1: atrito recorrente / risco operacional alto; afeta jornadas centrais ou múltiplas famílias.
- P2: melhoria de clareza, descoberta ou eficiência que pode ser validada após P1.
- Confiança: alta quando código mostra o comportamento/estrutura diretamente; média quando inferido do fluxo estático; baixa quando depende de uso real, persona ou telemetria ausente.

## Validação adequada para a etapa seguinte
Antes de implementação, Designer deve confirmar fluxo/contrato. Para UX visual, validar em viewport desktop e celular com tarefas representativas. Para prioridades de produto, observar métricas de abandono, retrabalho, tempo até concluir OS e sucesso de localizar vencimentos. Não executar agora.

## Riscos e limites
- Fonte pública de concorrente é enviesada comercialmente; funcionalidades precisam ser verificadas em trial/demo antes de decisão de paridade.
- Sem persona formal, analytics, entrevistas ou teste de usabilidade, o relatório identifica hipóteses para validação, não prova impacto quantitativo.
- O dashboard aparenta agregar vencimentos de extintores especificamente enquanto o portfólio apresenta famílias de equipamentos diversas; validar se esse recorte é intencional.

## Estado
Planejamento e análise concluídos; Designer concluiu checkpoint sem bloqueio, conforme `designer-checkpoint.md` e resposta Noventa `28a491c8-8feb-4fa6-9e7c-8edfd94a70b3`. O estado interno Noventa de T1/T2 não pôde ser avançado por limitação de transição/dependência da CLI; o detalhe está em `tasks.md`.
