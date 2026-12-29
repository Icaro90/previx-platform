# Plan — Rotina operacional

## Estado
Planejamento de feature concluído; **feature pendente de implementação**. Nenhum Builder/Fixer é iniciado porque o usuário pediu Planner para depois continuar.

## Abordagem
1. Reusar Dashboard, fila de OS e Vencimentos como fontes e pontos de navegação; revisar seus contratos antes de qualquer mudança.
2. Na retomada de implementação, comparar os dados atuais para listar gaps de API e definir a regra de agregação antes de editar componentes.
3. Prototipar uma visão de rotina com três períodos; propor 7 dias para Semana e 30 dias para Mês, alinhados às referências atuais, pendentes de validação de produto.
4. Ligar cada linha à fonte existente (OS/Vencimentos) ou à ação de planejamento de OS; evitar duplicar fluxos especializados.
5. Avaliar a experiência com dono, administrativo e técnico em desktop e celular antes de fechar o design.

## Sequência quando a implementação for autorizada
1. Confirmar com produto as janelas e a regra da fila (pessoal/equipe, datas vazias e concluídos).
2. Designer detalha fluxo, responsividade, acessibilidade e arquitetura/contrato de dados.
3. Builder implementa agregação/API apenas se o dado disponível não bastar, e integra UI ao Dashboard ou à página definida pelo Designer.
4. Fixer verifica critérios, limites de tenant, estados parciais/vazios e comportamento em telas móveis; Builder corrige e Fixer revalida.
5. Medir adoção e definir baseline; não afirmar melhoria de retenção sem coorte/telemetria observada.

## Riscos e mitigação
- **Duplicar telas:** começar com integração e navegação, conservar o detalhamento em OS/Vencimentos.
- **Carga visual excessiva:** limitar a rotina a ações/próximos passos e permitir abrir a fonte para detalhe.
- **Datas/contagens ambíguas:** explicitar referência temporal, janelas e unidade de contagem; testar virada de data/fuso e dias inclusivos.
- **Visibilidade indevida:** revisar escopo de tenant e papel no backend/contrato antes de implementar qualquer agregado.
- **Métricas ausentes:** definir eventos/baseline e separar proxy de uso do resultado de retenção.

## Decisões pendentes para produto
Janelas exatas de Semana/Mês; visão pessoal versus equipe; tratamento de itens sem data e concluídos; ordenação; papel do resumo do dono. Não bloquear o registro de planejamento, mas pedir decisão antes de fixar comportamento de implementação.
