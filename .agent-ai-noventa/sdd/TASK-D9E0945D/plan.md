# Plano — Base de equipamentos/ordens Previx

## Natureza desta execução
Contrato e desenho antes de implementação. T1 registra a análise. T2 é gate obrigatório do Designer. Não criar Builders nesta execução até Designer avaliar compatibilidade, migração e decisões de produto. Depois, abrir tarefas Builder/Fixer em execução própria conforme escopo aprovado.

## Arquitetura candidata para avaliação, sem decidir antes do Designer
- Modelo comum com identidade de equipamento, cliente/local, família e estado de cadastro.
- Dados técnicos de cada família em extensão/tabela/módulo próprio; serviços e medições comuns tipados por evento e relacionados ao componente individual.
- Agrupamento opcional de componentes dentro de sistema/área/circuito/fonte (alarmes e iluminação sinalizaram essa necessidade); equipamento standalone continua válido.
- OS representa cabeçalho/visita e seus itens individuais, com estado e datas próprias quando acordadas; não manter uma lista paralela dentro de JSON se comprometer consultas/histórico. Evitar inferir todos os fluxos de campo/oficina sem validação.
- Componente legado Extinguisher e seus endpoints/histórico precisam de estratégia de compatibilidade/migração; a implementação só acontece depois do desenho.

O Designer confirma, propõe alternativa e aponta limites. Não migrar agora nem produzir API final antes da revisão.

## Workstreams downstream
1. Base de modelo comum e OS (decidir decomposição real, migração, contratos, testes).
2. Hidrantes/mangueiras/válvulas, Builder(s) em arquivos próprios após contrato; Fixer separado por entrega.
3. Alarmes (detectores/sensores/centrais) e iluminação de emergência; separação de famílias depende da estimativa/overlap do Designer; Fixer para cada Builder.
4. Registro técnico/comprovante e agenda de vencimentos/follow-up dependem de evento comum e regras de prazo versionadas.
5. Estoque/consumo, orçamento/contratos e importação/móvel podem ser paralelos após limites de ownership/contrato estarem claros.

## Fontes oficiais atuais consultadas (26/12/2026)
- [CBMERJ — índice de Notas Técnicas](https://www.cbmerj.rj.gov.br/notas-tecnicas/) lista notas técnicas específicas por categoria e inclui Portaria 1317/2025. Exemplo de atualidade/jurisdição estadual.
- [CBMGO — NT 22](https://normas.bombeiros.go.gov.br/nt-22/) é referência estadual para hidrantes/mangotinhos (página inacessível na abertura automática, URL oficial fornecida e checada pelo Planner de hidrantes).
- [CBMMG — índice de normas técnicas](https://bombeiros.mg.gov.br/normastecnicas.html) apresenta portarias/alterações em 2026 e ITs estaduais.
- [INMETRO — FAQ de mangueiras de incêndio](https://www.gov.br/inmetro/pt-br/acesso-a-informacao/perguntas-frequentes/avaliacao-da-conformidade/mangueiras-de-incendio/a-inspecao-manutencao-e-ou-teste-hidrostatico-periodico-de-mangueiras-de-incendio-fazem-parte-do-escopo-da-portaria-inmetro-ndeg-148-de-13-de-marco-de-2015) distingue certificação do produto novo da inspeção/manutenção/teste periódico no escopo da Portaria 547/2022. Limite de escopo, não especificação de formulário.

Essas fontes não estabelecem uma rotina nacional comum para todos os equipamentos. Valores regulatórios/presets dependem de UF, tipo de sistema, edição e acesso autorizado; modelo genérico não terá defaults legais.

## Riscos e critérios
- **Duplicação/migração:** proteger base existente e evitar criar equipamento Extinguisher duplicado sem vínculo explícito.
- **Compatibilidade de API:** preservar comportamento front/back existente e planejar depreciação somente se contrato for aprovado.
- **Integridade de evento:** resultado da execução pertence ao equipamento/item visitado, com autor/data e campos adequados.
- **Escala de agrupamento:** só incluir hierarquia/associação útil ao domínio, sem exigir grupo em equipamento avulso.
- **Governança paralela:** não liberar implementadores de família para arquivos de OS/ativos comuns; cada Builder terá sua própria Fixer revisão.
