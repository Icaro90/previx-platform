# Plan

## Estado
Planejamento concluído; aguarda checkpoint Designer antes do Builder.

## Estratégia
- Fazer inventário concreto dos cabeçalhos e modelos de linha nas listas Clientes, Vendas, OS, Extintores, hidrantes, alarmes/iluminação e Carteira de vencimentos.
- Preferir comportamento compartilhado em frontend para ordenar/paginar listas inteiras sem duplicar regra; preservar os módulos por tema e componentes visuais locais. O Designer confirma a fronteira entre utilitário compartilhado e componentes por tema.
- Nas listas carregadas inteiras: derivar resultados filtrados, depois ordenados, depois paginados; preservar imutabilidade, estado de busca/filtros e ações atuais.
- Na carteira: manter busca/paginação do backend, passar page size escolhido e tratar ordenação no backend se o contrato atual não fornecer ordenação global. Não ordenar apenas as linhas da página presente.
- Não adicionar paginação ao Dashboard. Não incluir correção de layout de rodapé já mergeada no #59.
- Após o Designer, um Builder integra o comportamento nas listas acordadas. Fixer independente revisa critérios, estados de borda, acessibilidade e build/CI; sem criar uma nova suíte de testes por padrão.

## Riscos e decisões técnicas para Designer
- Cabeçalhos longos e tabelas densas: indicador de ordenação deve preservar layout responsivo e foco/teclado.
- `FamilyEquipmentPage` apresenta cartões móveis e tabela desktop; ambos precisam refletir a mesma página, sem duplicar itens de um breakpoint para outro.
- Datas ISO e números monetários devem ser comparados como valores, não texto localizado.
- A Carteira de vencimentos usa paginação backend (`page`, `totalPages`, `totalElements`); confirmar suporte atual a `pageSize` e `sort`, com fallback sem mudanças de API apenas se a API já suportar ordenação global.
- Definir faixa para lista vazia (0–0 de 0), estados de carregamento e reset da página em filtros/tamanho.
