# Plan — Experiência de Ordens de Serviço

## Estado

Planner e Designer concluídos. T3/T4/T5 (scroll) e T6/T7/T8 (lista/detalhe) passaram; T9/T10/T11 (wizard) passaram. A revisão final independente T12 está em andamento. O rótulo do submit (`Salvar`/`Salvando…`) está deferido à execução separada de consistência dos botões.

## Abordagem e ordem

1. **Designer checkpoint (T2):** validar requisitos, hierarquia da lista, detalhe da OS e fluxo de três etapas. O Designer identificou que um drawer abriria modais existentes sobre um diálogo sem focus trap/restauração de foco; adotar visão dedicada dentro da tela, com retorno que preserva busca, filtros, ordenação, página e posição da fila.
2. **Fila e scroll (T3 → T4):** primeiro remover overflow horizontal dos filtros e conter o scroll em `.table-scroll`; Fixer valida viewport, teclado e ausência de mudança de comportamento da fila.
3. **Resumo e detalhe dedicado (T6 → T7):** reduzir linhas e apresentar a OS numa visão dedicada, com estado da fila preservado; manter ações do item e evidências acessíveis e sob demanda. Fixer compara cada critério e responsividade.
4. **Formulário (T9 → T10):** implementar três etapas com defaults em lote, exceções por item e resumo final; preservar API/prefill. Fixer valida regras, estados de erro e criação de OS.
5. **Revisão final (T12):** Fixer independente revisa o branch integrado contra este SDD, verifica regressões e executa validações de frontend. O CLI mantém metadata de T12 dependente apenas de T8 e não oferece edição suportada de dependências; o Planner só despachou T12 depois de todas as entregas/validações anteriores passarem. Nenhum arquivo JSON de estado foi editado manualmente.

## Divisão de arquivos

- **T3/T4 — scroll:** `frontend/src/themes/service-orders/service-orders.css`, `ServiceOrders.jsx` apenas se necessário para separar regiões; evitar tocar em formulário ou dashboard.
- **T6/T7 — lista/detalhe:** `frontend/src/themes/service-orders/ServiceOrders.jsx`, `service-orders.css` e componente de detalhe local se necessário; preservar estado da fila e aproveitar `WorkflowTransitionModal.jsx`, `CompleteOrderModal.jsx` e `ServiceOrderEvidencePanel.jsx` sem reimplementar contratos.
- **T9/T10 — criação:** `frontend/src/themes/service-orders/OrderModal.jsx`, `service-orders.css` e helpers/testes próprios de service-orders se necessários. Manter contrato POST intacto.
- Os arquivos dos grupos são sequenciais: T5 começa depois de T4; T7 começa depois de T6. Não há escrita paralela entre Builders.

## Riscos e tratamento

- **Modais existentes:** `Modal` não implementa focus trap nem restauração de foco. Evitar diálogo aninhado; a visão dedicada mantém os modais atuais operando sem sobreposição. Preservar foco no retorno.
- **Conteúdo denso por OS:** resumo da linha deve continuar comparável. A visão dedicada não deve carregar ou exibir todo o histórico/evidência antes de o usuário solicitar.
- **Scroll móvel:** chips de fila são controles de filtro, não conteúdo tabular; devem quebrar ou virar seletor compacto. Não esconder filtros atrás de rolagem horizontal.
- **Prefill de vencimentos e duplicidade:** manter a validação atual e não converter automaticamente atividades incompatíveis; erro deve continuar visível e acionável.
- **Atividade/caminho por item:** defaults em lote são apenas atalho de preenchimento; os valores enviados seguem individuais por equipamento.

## Validação

- Em cada entrega frontend: build do frontend (`npm run build`) e testes existentes do tema (`npm test`); Fixer acrescenta checagens visuais/teclado em desktop e viewport estreita e `git diff --check`.
- T3: verificar em desktop e em 320–820 px que filtros não rolam horizontalmente, tabela contém scroll e coluna/identificador da OS continua reconhecível.
- T5: abrir e retornar do detalhe por teclado e mouse, sem perder a consulta; cobrir progresso, conclusão, transição, histórico/resultado e evidência usando a API existente.
- T7: criar OS com um equipamento, vários com valores comuns e vários com exceções; testar prefill de vencimentos, voltar entre etapas, campos opcionais, duplicidade e falha de API.
- T9: execução final `npm test`, `npm run build`, `git diff --check` e revisão de acessibilidade e contrato. Registrar resultados observados no Noventa.
