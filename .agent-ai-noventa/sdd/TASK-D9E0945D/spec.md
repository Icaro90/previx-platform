# Especificação — Modelo comum de equipamentos e OS Previx

## Objetivo
Desenhar o contrato compartilhado que permita administrar extintores atuais e novas famílias de equipamentos em uma única carteira operacional, com sistemas/agrupamentos opcionais, histórico por componente e ordens de serviço com um ou vários itens. Esta execução fecha arquitetura e contrato; não implementa produto até aprovação do Designer.

## Evidência observada no repositório
- O domínio atual está centrado em `Extinguisher` e `ServiceOrder` sob `backend/src/main/java/.../extinguisher/`.
- `ServiceOrderJpaEntity` possui relação única com `ExtinguisherJpaEntity`; `ServiceOrderStore` consulta histórico por `extinguisherId`; os casos de uso/DTOs da OS também exigem `extinguisherId`.
- Frontend organiza telas por tema em `frontend/src/themes/{extinguishers,service-orders,...}` e consome APIs em módulo comum.
- Banco H2 em arquivo guarda dados existentes. Preservar clientes, usuários, credenciais, extintores, OS e histórico.

## Requisitos confirmados
- A prestadora precisa poder cadastrar e controlar hidrantes, mangueiras, válvulas, detectores, sensores, centrais de alarme e iluminação de emergência além dos extintores já registrados.
- Um equipamento/component deve manter identificador estável, relação com cliente e local/área e situação; cada visita, inspeção, teste ou manutenção conserva resultado por item.
- Agrupamento de equipamento é opcional: dispositivos podem pertencer a um sistema/área/circuito/fonte, mas componentes standalone são válidos.
- Ordem de serviço pode conter vários itens; execução deve registrar um resultado e histórico para cada item visitado e preservar OS legadas com um extintor.
- Tipos, campos e fluxos precisam permitir extensões por família sem impor campos de alarme/iluminação a extintores ou vice-versa.
- Não há UF inicial definida. Não codificar calendário/prazo/checklist legal universal nem afirmar conformidade automática. Datas futuras podem ser configuráveis e associadas a fonte/região/versão quando houver decisão e documentação autorizada.
- Manter arquitetura hexagonal backend e módulos React por tema; base comum/contrato não deve criar dependência de domínio em Spring/JPA.

## Aceite para o desenho/contrato
1. Diagramar/explicar modelo comum, entidades de família e ligações de sistema/grupo opcional.
2. Definir semântica de ID, cliente/local, inativação/reativação, histórico e itens da OS; explicitar como assegurar um resultado por equipamento.
3. Definir contratos REST e evolução compatível para OS atual, evitando duas fontes de verdade e sem apagar dados.
4. Especificar migração aditiva/compatibilidade de banco para registros atuais, com rollback ou plano de recuperação adequado.
5. Identificar pastas/pacotes, portas/adaptadores e ownership para trabalho paralelo sem colisões de arquivo.
6. Definir quais mudanças de UX/API podem ocorrer em família específica sem tocar API/entidade compartilhadas.
7. Separar decisões de produto pendentes das decisões técnicas; não criar Builder até Designer dizer que contrato está pronto para uma etapa de implementação.

## Questões que exigem resposta do Designer
- Representar `Equipment` como agregado base com extensão por família, ou manter extintor como agregado atual ligado por um catálogo/identidade comum? Avaliar migração, compatibilidade e histórico.
- O que é “local”: texto livre inicial, entidade `Site/Location` reutilizável, ou outro modelo? Não assumir endereços próprios de várias unidades sem requisito.
- Como OS multi-item deve preservar endpoints/DTOs legados e garantir que clientes antigos não deixem de criar/consultar OS de extintores.
- Agrupamento é árvore de parentesco ou entidade de sistema nomeado com membros, e como evitar que um item tenha múltiplos grupos conflitantes? Pode começar opcional e simples se as famílias confirmarem.
- Quais rotas e módulos front-end comuns pertencem à entrega base, e quais são extension points isolados por categoria?

## Limites regulatórios e segurança de dados
Os itens e normas variam por jurisdição; o modelo não deve transformar cadências de um CBM ou referência ABNT em regra geral. Guardar proveniência (órgão/UF, código, edição, data de revisão) se presets legais forem configurados no futuro. Não armazenar ou trocar chaves/issuer de autenticação; manter usuários e histórico existentes.
