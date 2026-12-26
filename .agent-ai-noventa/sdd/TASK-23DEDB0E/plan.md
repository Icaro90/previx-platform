# Plano — Alarmas de incêndio e iluminação de emergência

## Dependência bloqueante
Central Planner (`TASK-7FBE3B95`) está coordenando a feature base de equipamentos e contrato de OS em lote. Hoje os usos e DTOs de OS exigem `extinguisherId`; alteração direta criaria duas representações incompatíveis. Nenhum Builder deste stream deve editar modelos comuns, rotas compartilhadas, `MvpUseCases`, serviço/entidade/repositório de OS ou API/UI atual de extintores.

Implementação pode dividir-se em arquivos próprios de `fire-alarm` e `emergency-lighting` somente depois que a feature base registrar contratos claros: equipamento comum (ID, cliente, localização, tipo, situação), eventos de atividade (um resultado para cada item) e endpoint/serviço que aceita o novo tipo de equipamento. Planner central e Designer devem determinar se módulos de família ficam em pacotes Java próprios ou dentro de módulo comum. Builder da família usará somente contratos aprovados; Fixer próprio revisa cada Builder.

## Proposta de decomposição futura
1. Cadastro e histórico da família alarme: tipos de componentes; fabricante/modelo/série; área, circuito/loop/endereço opcionais; eventos de inspeção/teste/manutenção por item, status, resultado, recomendação e prazo configurável.
2. Cadastro e histórico de iluminação: sistema/tipo de luminária, localização, fonte/arranjo de alimentação e bateria; eventos funcionais/manutenção e ensaio de autonomia/bateria, resultados e troca de bateria; prazos configuráveis com fonte.
3. Fixer independente por Builder, rodando testes/build e avaliando contrato, migrações e preservação dos dados de extintores.

## Regras de calendário e proveniência
Sem UF inicial escolhida e sem texto autorizado vigente das normas ABNT. Não codificar intervalos/frequências universais. Guardar data e resultado efetivamente informado; próxima data é opcional. Caso futuro preset venha a ser validado, registrar órgão/UF, código/edição/data e escopo, facilitar atualização e nunca chamar de “conforme” sem evidência e contexto.

## Fontes
CBMGO NT-19 (alarme), NT-18 (iluminação), catálogo CBMERJ (NTs 2-07/2-06), catálogo CBMMG (IT 13), e guia patrimonial FBN, detalhados na especificação. Acesso em 2026-12-26. Referências estaduais indicam variação de contexto e atualização; não sustentam regras universais.

## Status
Discovery e contrato de dependência concluídos. Designer checkpoint ainda é obrigatório. Builder bloqueado até integração alinhada com Planner da base comum. Não afirmar que houve revisão de Designer até receber e registrar sua resposta.
