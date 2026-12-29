# Designer checkpoint — Rotina operacional

## Resultado

Revisão de fluxo necessária para uma implementação futura, porque a oportunidade reúne três fontes já visíveis em áreas distintas. Não há decisão arquitetural que precise ser tomada nesta etapa de planejamento; a feature permanece **Pendente de implementação**.

## Recomendações de UX

- Tratar a rotina como um ponto de entrada curto e acionável, integrado ao Dashboard ou à navegação principal, sem copiar tabelas completas de Vencimentos e Ordens de serviço.
- Oferecer períodos com rótulos inequívocos: **Hoje**, **Próximos 7 dias** e **Até 30 dias**. O produto já separa OS de hoje e próximos 7 dias e usa janelas de 30 dias no resumo de vencimentos; confirmar se esses períodos servem ao usuário antes de implementar.
- Diferenciar visualmente ordem de serviço e vencimento; não somar suas contagens como se fossem a mesma unidade. O resumo de Vencimentos conta registros de prazo, enquanto a fila de OS conta ordens.
- Mostrar em cada item uma ação que leve à tela de origem ou ao fluxo de planejamento de OS. Manter o detalhe, filtros e histórico nas telas especializadas.
- Tratar **Sem agendamento** como necessidade de planejamento, não como atraso. Uma OS aberta pode já aparecer em outra faixa; a implementação deve deduplicar itens e explicar os totais.
- Não inventar responsável, prazo ou prioridade para registros incompletos. Definir se entradas sem data ficam numa seção própria ou permanecem somente nas telas de origem.
- Para períodos em que uma fonte falha, manter as demais fontes utilizáveis e informar qual seção precisa de atualização. Estados vazios devem indicar uma ação possível.
- Em telas estreitas, usar blocos/listas compactas com alvos de toque adequados; evitar uma tabela única com muitas colunas.

## Arquitetura e dados

- Reutilizar os contratos atuais como primeira alternativa. Só propor endpoint agregado se a experiência precisar de dados que os carregamentos existentes não fornecem ou se o volume demonstrar um problema.
- Verificar escopo de empresa e permissões no backend antes de introduzir consulta agregada. As regras pessoal versus equipe ainda não estão especificadas.
- Preservar a fonte de verdade de cada registro e evitar persistir uma segunda cópia da demanda consolidada.
- Usar a data de referência da aplicação em vez de computar janelas de forma divergente entre frontend e backend.

## Pontos para fechar antes de Builder

1. A visão é individual por usuário, da equipe toda ou alternável?
2. Como lidar com OS concluídas, OS abertas sem agendamento e vencimentos sem uma data válida?
3. “Mês” significa próximos 30 dias ou mês de calendário?
4. Quais ações e contagens o usuário espera ver primeiro, e qual o limite de itens na visão resumida?

O Planner pode continuar com hipóteses no SDD sem bloquear o registro da oportunidade. Essas regras devem ser resolvidas antes de congelar critérios de implementação.

## Validação

Revisei `Dashboard.jsx`, `DuePortfolio.jsx` e `serviceOrderQueue.js`, além do SDD do Planner. Este checkpoint é documental; não executei testes nem alterei código.
