# Tasks — Consistência de botões

| ID | Agente | Atividade | Dependências | Status |
|---|---|---|---|---|
| T1 | Planner | Consolidar escopo, hierarquia, mapa de telas e validação | — | completed |
| T2 | Designer | Revisar sistema de variantes, rótulos, acessibilidade e exceções | T1 | completed |
| T3 | Builder | Auditar e padronizar CTAs primárias, submits de formulário e Sair | T2 | ready; queued after OS work |
| T4 | Fixer | Validar T3 independente | T3 | pending |
| T5 | Fixer | Revisar branch final em todas as telas e estados | T4 | pending |

## T1 — Planner

- **Artefatos:** `spec.md`, `plan.md`, `tasks.md`.
- **Aceite:** escopo e rótulos claros; mapeamento global; critérios distinguem primária de secundária e ações contextuais; nenhuma decisão de produto pendente.
- **Verificação:** revisão de requisitos e referências; registrar Designer no Noventa antes de liberar Builder.
- **Status:** concluído; T2 liberada.

## T2 — Designer

- **Referências:** `frontend/src/shared/ui/Primitives.jsx`, `frontend/src/shared/ui/styles.css`, `frontend/src/app/App.jsx` e lista de telas no spec.
- **Aceite:** validar hierarquia laranja/neutra, consistência visual e semântica dos rótulos, logout, foco visível, disabled/loading, uso mobile e exceções destrutivas/ações de workflow; registrar riscos ou “sem ajuste necessário”.
- **Verificação:** conferir regras CSS compartilhadas e específicas e apontar dependências/alterações necessárias antes do Builder.
- **Status:** concluído; sem decisão humana pendente. Revisão confirmou laranja para CTAs principais e Sair, mantendo ações auxiliares neutras.

## T3 — Builder

- **Arquivos:** `Primitives.jsx`, `styles.css`, `App.jsx` e consumidores de botões listados no spec (auth, dashboard, customers, equipment/extinguishers/fire-safety/hydrants, due-portfolio, sales, service-orders e imports).
- **Aceite:** CTAs de cadastro em todas as páginas/empty states mostram `+ Novo` laranja; submits de criação/edição/resultado mostram `Salvar` e `Salvando…`; Sair laranja; Cancelar, filtros, links, table actions, import, imprimir/fechar e workflow preservam nível secundário/contextual; sem mudança comportamental.
- **Verificação:** `npm run build`, `npm test`, `git diff --check` e inspeção visual desktop/viewport estreita dos estados default, hover, active, focus-visible, disabled/loading e vazio/modal.

## T4 — Fixer automático de T3

- **Dependência:** T3.
- **Aceite:** auditar uma a uma as telas do mapa, procurar rótulos/casos não tratados com busca global, verificar ordem de CSS/variantes e garantir que os handlers/contratos não mudaram.
- **Verificação:** executar build/test/diff-check e evidenciar as telas/estados vistos. Se falhar, registrar achado concreto e permitir correção/revalidação.

## T5 — Fixer final independente

- **Dependência:** T4 aprovado.
- **Aceite:** revisar diff integrado contra o spec, confirmar consistência em todas as telas e que não houve regressão de navegação, permissões, payloads, labels contextuais ou acessibilidade.
- **Verificação:** `npm test`, `npm run build`, `git diff --check` e revisão visual final em desktop/mobile; registrar resultados e limpeza de artefatos descartáveis criados para validar.
