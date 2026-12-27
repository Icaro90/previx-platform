# Specification — Massa de dados local para testes

## Solicitação original

Preparar dados locais persistentes e substanciais para facilitar testes manuais, cobrindo cadastros, vencimentos, vendas, ordens de serviço, execução em campo/oficina, resultados e isolamento por cliente. Preservar dados existentes, atualizar `main` após revisão e reiniciar os servidores.

## Requisitos confirmados

1. A carga deve ser habilitada explicitamente em desenvolvimento local. Não pode rodar por padrão nem em produção.
2. O conjunto precisa sobreviver a reinícios do backend. Usar um arquivo H2 separado e claramente nomeado para a massa de teste; não apontar para `data/extintores` nem alterar o banco já usado pelo usuário.
3. A carga deve ser repetível: reexecutar ou reiniciar não duplica nem sobrescreve registros existentes fora do conjunto identificado como dados de demonstração.
4. O volume deve ser suficiente para testar listas, filtros, paginação e painéis sem tornar o startup lento. Meta mínima: 20 clientes, 100 equipamentos distribuídos por todas as famílias aceitas, 30 ordens, 80 itens de OS e 30 vendas. Se a estrutura existente impedir um tipo, registrar a limitação em vez de criar dados inválidos.
5. Cobertura de dados: clientes ativos e inativos; dados de contato completos e parciais; equipamentos nas oito famílias e quatro estados; todos os tipos e estados de OS; ordens simples e multi-item; execução `FIELD` e `WORKSHOP`; cada etapa do workflow; resultados `APPROVED`, `FAILED`, `NOT_TESTED` e `UNAVAILABLE`; datas vencidas, próximas, futuras e ausentes; vendas em diferentes datas e quantidades; grupos de equipamentos.
6. Os registros devem manter consistência entre cliente, equipamento, ordem e item. Dados amostrais devem ser fictícios, visualmente identificáveis e usar números de série/documentos reservados ao prefixo de demonstração.
7. Não inserir metadados de evidência sem arquivo correspondente. Como o armazenamento local de evidências ainda está sujeito a configuração de infraestrutura, cobrir upload/listagem manualmente após o backend indicar disponibilidade ou deixar essa parte explicitamente bloqueada.
8. Seed de contas de tenant não pode conter senha padrão em código ou log. A cobertura de isolamento deve usar contas já provisionadas pela configuração local ou ser documentada como validação manual separada.
9. A execução padrão do app não pode criar, apagar ou resetar a massa. A limpeza, se implementada, deve operar somente sobre registros marcados como demonstração e exigir comando/perfil explícito.

## Cenários e critérios de aceitação

- Com o perfil local de dados de teste ativado em banco H2 dedicado novo, backend e frontend sobem e a UI lista os dados da demonstração.
- Após encerrar e iniciar o backend novamente com o mesmo perfil, clientes, equipamentos, vendas, OS e itens continuam disponíveis; não há duplicação.
- Contagens atingem os mínimos definidos e consultas/filtros encontram cada família, estado, tipo, etapa, modo, resultado e faixa de vencimento listados acima.
- Ao abrir os registros relacionados, cada item pertence a um equipamento e uma OS do mesmo cliente; ordens multi-item apresentam vários equipamentos do cliente.
- O perfil de seed não muda o comportamento nem o esquema do banco de produção/desenvolvimento padrão e não contém credenciais reais.
- Validação independente confere repetibilidade, persistência após restart, integridade das relações, proteção de dados existentes e inicialização do aplicativo.

## Achado de compatibilidade que bloqueia o banco padrão

No código integrado atual, `V1__legacy_schema.sql` cria `auth_invitations.token_hash`, mas `InvitationJpaEntity` mapeia `code_hash`. Não existe migração posterior que alinhe o schema. Com `spring.jpa.hibernate.ddl-auto=validate`, o backend encerra a inicialização com `missing column [code_hash]`. Isso afeta a inicialização do banco padrão mesmo sem a massa de demonstração.

Para viabilizar o objetivo local sem modificar dados existentes, o desenho deve usar perfil explícito e H2 de arquivo separado com Hibernate criando/atualizando apenas esse schema local. Corrigir a migração de produção é um débito separado; só deve entrar nesta entrega se não houver caminho local seguro e isolado.

## Hipóteses e limites

- “Todos os cenários possíveis” é aberto e não é mensurável. O escopo cobre cada enum/ramo de dados representável e os principais estados de lista/fluxo; não substitui testes automatizados exaustivos.
- Datas relativas a `CURRENT_DATE` são preferíveis para manter os grupos de vencimento visíveis ao longo do tempo.
- O cliente continuará responsável por validar isolamento real por login; massa multi-cliente por si só não prova autorização.
