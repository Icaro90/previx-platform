# Especificação — TASK-CBB5FE4C

## Objetivo
Reduzir atrito de navegação no código de backend e frontend por uma reorganização incremental, mantendo comportamento, contratos, dependências e comandos.

## Estado atual observado
- Backend: pacote Java raiz `com.example.icaro.demo.test`; aplicação MVP sob `extinguisher/` separada em `domain`, `application` (serviços, DTOs e portas), `adapter/in/rest`, `adapter/out/persistence|security` e `adapter/config`. Os testes espelham alguns desses diretórios.
- Frontend: `src/themes/{auth,customers,dashboard,extinguishers,sales,service-orders}` e `src/shared/{api,customers,forms,ui}`. Os arquivos de cada tema estão no primeiro nível; `App.jsx` concentra navegação, carregamento global e composição.
- O Gradle empacota `frontend/dist` como recurso estático; a organização não pode alterar o pipeline.

## Escopo
- Backend: padronizar a localização de configuração e nomes de pacotes dentro da arquitetura hexagonal existente. Preferir melhorias de legibilidade/localização e evitar divisão por camadas que crie duplicação. Preservar domínio sem Spring/JPA, casos de uso/portas na aplicação, REST de entrada e persistência/segurança de saída.
- Frontend: manter diretórios por tema de negócio e itens compartilhados. Agrupar dentro de cada tema seus componentes, estilos, lógica e testes quando houver mais de um tipo de arquivo; manter API/UI/forms/formatadores realmente compartilhados em `shared`; preservar nomes de import e fluxo.
- Atualizar caminhos/importações, documentação de estrutura se apropriado e testes existentes afetados.

## Fora de escopo
- Alterar comportamento de produto, API, autenticação, modelo de domínio, dependências/bibliotecas ou design visual.
- Introduzir novos frameworks de modularização, container ou convenções profundas.
- Reiniciar processos de backend/frontend.

## Critérios de aceite
1. Estrutura final pequena e explicável; feature code permanece perto de seu tema/adapter e responsabilidades hexagonais continuam visíveis.
2. Frontend continua dividido por tema e shared; componentes/estilos/lógica específicos não ficam espalhados em raiz genérica.
3. Todos imports, descoberta de testes, Gradle `processResources` e scripts continuam válidos.
4. Fixer distinto revisa cada entrega por área e executa builds/testes relevantes; Builder fica em review até aprovação individual.
5. SDD registra Designer checkpoint, mudanças, comandos e limitações.

## Referências
- React recomenda separar componentes em arquivos conforme a composição e reuso: https://react.dev/learn/importing-and-exporting-components
- React usa hierarquia de componentes e fluxo de dados explícito: https://react.dev/learn/thinking-in-react
- Spring Modulith documenta organização em módulos lógicos e encapsulamento por pacotes, iniciando simples e evoluindo conforme necessidade: https://docs.spring.io/spring-modulith/reference/fundamentals.html

As referências servem como princípios de agrupamento/encapsulamento; não justificam adicionar Spring Modulith ou alterar a arquitetura do MVP.
