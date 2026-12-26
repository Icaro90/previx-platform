# Fixer review — UI hidrantes, mangueiras e válvulas

**Escopo:** revisão isolada do módulo React `frontend/src/themes/hydrants/`. A revisão não cobre navegação integrada, persistência backend de extensões técnicas ou upload de evidências.

## Verificações realizadas

- `npm run build` em `frontend/`: passou (Vite transformou 1606 módulos). O painel hidráulico ainda não é importado pela aplicação, então esse build não valida sua inclusão no grafo de produção.
- Transformação explícita de `HydrantFamilyPanel.jsx` com `vite` `transformWithEsbuild`: passou.
- Inspecionei imports para `shared/ui/Primitives.jsx` e `shared/lib/formatters.js`; os exports utilizados existem.
- Atributos de status e datas são compatíveis com os nomes do contrato comum; conclusão usa `LocalDate` como o backend atual.
- Não alterei código de produto.

## Veredito: fail — correção de UI necessária

Em `HydrantFamilyPanel.jsx`, ao editar um equipamento existente, o seletor `Família` permanece editável. Trocar a família também zera `details`, mas mantém o mesmo `equipmentId`. Isso permite enviar o ID de uma extensão existente junto com outra família e apagar os dados técnicos exibidos, contrariando a extensão de família 1:1 aprovada. A edição deve manter a família imutável para um equipamento persistido, ou usar uma ação explícita de substituição com regra/endpoint próprios. Nenhuma regra de substituição está definida, portanto recomendo desabilitar o seletor durante edição.

## Limitações e dependências abertas

- O módulo não está ligado à navegação e o contrato não define CRUD genérico das extensões não-extintor nem persistência de anexos. Não é possível aprovar a feature fim a fim nesta revisão.
- A CLI ainda não tem uma tarefa Builder UI separada registrada para este artefato; `TASK-66287EFA` lista T3/T4 no escopo anterior de implementação. O Planner deve criar/atribuir a tarefa UI específica e vincular este relatório antes de gravar `task review` no Noventa.
- Após o Builder corrigir a imutabilidade da família e integrar o módulo ao contrato aprovado, o Fixer deve revalidar build/imports e regressão da edição.
