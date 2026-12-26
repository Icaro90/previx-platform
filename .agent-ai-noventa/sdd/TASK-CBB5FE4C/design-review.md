# Designer — checkpoint de organização

**Execução:** TASK-CBB5FE4C  
**Resultado:** sem blocker; mudanças pequenas de localização fazem sentido. Não há revisão profunda de UX/fluxo ou mudança arquitetural necessária.

## Leitura do código e recomendações

### Backend
A aplicação já respeita a arquitetura hexagonal: `application` depende de `domain` e portas; REST e persistência/segurança estão em `adapter/in` e `adapter/out`; wiring Spring está isolado em `adapter/config`. Manter essa forma e os limites atuais. Não adicionar Spring Modulith nem converter para pacote por camada em módulos novos.

O ponto de descoberta mais fraco é `domain/Model.java`, que guarda vários tipos de domínio como classes aninhadas. Recomendo separar os tipos de domínio em arquivos Java próprios dentro de `domain/` (Customer, Extinguisher, ServiceOrder, Sale, enums e exceções), sem criar subárvore excessiva e mantendo package e comportamento. Isso reduz acoplamento visual e facilita achar as regras. A classe `MvpData` agrupa modelos simples do boundary de aplicação; manter agrupada evita sete arquivos pequenos sem necessidade.

Manter `adapter/config` por ser configuração dos adaptadores e montagem do Spring. Não mover para dentro de `application`/`domain`.

### Frontend
`themes/{auth,customers,dashboard,extinguishers,sales,service-orders}` e `shared/{api,customers,forms,ui}` já expressam corretamente a divisão pedida. Manter arquivos de cada tema co-localizados; subpastas `components/`, `styles/` e `hooks/` em todos os temas criariam profundidade vazia e não agregariam valor neste tamanho.

Mover o composition root `App.jsx` para `src/app/App.jsx`, deixando `src/main.jsx` como entrypoint explícito. O arquivo `shared/api/client.js` mistura transporte HTTP com formatadores/data/status. Recomendo separar somente as funções genéricas em `shared/lib/formatters.js` (e manter em `shared/api/client.js` sessão, `api` e chamadas HTTP). Isso deixa shared organizado por responsabilidade sem duplicar helpers. Confirmar imports de todos os temas e build.

## Compatibilidade e risco
- Nenhuma mudança esperada em API REST, persistência, fluxo de autenticação ou visual.
- Java package pode permanecer igual durante a divisão de arquivos; referências estáticas a `Model.*` devem ser substituídas por imports dos tipos, inclusive testes.
- Mover o App exige ajustar `main.jsx` e seus imports relativos. Extração dos helpers exige atualizar temas/tests que os importam.
- Build/test discovery deve confirmar as alterações; scripts Vite e Gradle não devem mudar.
- Frentes independentes podem executar em paralelo: um Builder restrito a `backend/`; outro a `frontend/`. Cada um deve parar em `review`; Fixer separado aprova depois de rodar validações.

## Evidência e referências
Os temas já seguem o agrupamento por responsabilidade e os componentes podem ser separados em arquivos onde isso melhora navegação; não há motivo para inventar estrutura mais profunda. Referências: https://react.dev/learn/importing-and-exporting-components e https://react.dev/learn/thinking-in-react. Para backend, a documentação do Spring Modulith usa pacotes para módulos lógicos/encapsulamento e recomenda evolução proporcional: https://docs.spring.io/spring-modulith/reference/fundamentals.html. Aqui usamos apenas esse princípio; não introduzimos a biblioteca.

## Gate
Designer checkpoint encerrado. Após o Planner incorporar estes limites e caminhos, as duas tarefas Builder independentes podem ser liberadas.
