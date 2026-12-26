# Plan

## Estado
Planner fez discovery; Designer checkpoint pendente por limite de sessões. Nenhum Builder será liberado antes do contrato comum de equipamento/OS ser combinado com `TASK-7FBE3B95` e `TASK-<alarms>` e revisado pelo Designer.

## Estratégia
1. Inventariar contratos e tabelas atuais de customer, extinguisher e service order para anexar novo ativo sem migrar/extinguir os dados existentes.
2. Definir contrato compartilhado `Equipment/Asset` em coordenação com o Planner principal e Planner de alarmes/iluminação: identidade, cliente/local, status, categoria, vínculo com OS, histórico e vencimentos. Evitar três implementações divergentes.
3. Designer avaliar a fronteira do modelo: agregado por ativo vs. equipamento de sistema com pontos/componentes; requisitos de autorização, trilha de auditoria, migração, contrato REST e UX. Designer deve registrar avaliação com fontes atuais; Builder permanece bloqueado até a resposta.
4. Após checkpoint, Builder backend (domínio/aplicação/portas e adaptadores REST/JPA), Builder frontend (tema equipment/hydrants-hoses-valves ou estrutura comum acordada) com arquivos separados/ownership explícito. Se o shared model for um PR de fundação, terminar Fixer desse contrato primeiro e liberar módulos independentes depois.
5. Fixer revisa cada entrega Builder de forma independente, executa testes e valida build/contratos/regressão de extintores; falha volta para correção e revalidação.
6. Registrar fontes/cadências configuradas e preservar trilha de alterações. Não criar calendário normativo embutido sem jurisdição definida e fonte verificada.

## Risco de conflito
`ServiceOrder`, API DTOs, mapper, configuração de use-cases e raiz de navegação React são pontos compartilhados e não podem ser editados por duas frentes ao mesmo tempo. Possível divisão após contrato: nosso Builder possui exclusivamente backend `equipment/hydrant`, `equipment/hose`, `equipment/valve` e tema frontend próprio; outro Planner possui alarm/fire/emergency-lighting. A camada comum pertence ao Designer/Builder de fundação definido pelo Planner central.

## Fora deste recorte
- Dimensionamento de sistemas, emissão de AVCB, certificação legal automática ou substituição de responsabilidade técnica.
- Checklists oficiais ABNT embutidos ou ciclos universais presumidos.
- Portal/login do cliente proprietário.
- Reescrever módulo de extintores ou modificar históricos existentes.

