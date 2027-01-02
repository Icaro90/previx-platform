# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\dashboard-overview
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:01:56.247Z
- Query: Planejar: Melhorar a hierarquia da Visão geral: manter página única sem abas; r… Consultar contexto e SDD, esclarecer ambiguidades e decompor esta feature em tarefas nomeadas. Antes de concluir, enviar ao Designer uma solicitação persistida para avaliar ajustes, riscos e decisões de arquitetura.
- Truncated: true

## AGENTS.md:19-21 (score 23.942)

```
- Mantenha uma fila explícita de etapas autorizadas que aguardam vaga. Quando uma vaga liberar, inicie automaticamente a próxima etapa dependente já aprovada (Designer, Builder ou Fixer) e atualize o status; não espere o usuário pedir novamente. Se não houver etapa pronta ou existir bloqueio/decisão humana, informe o usuário imediatamente e continue qualquer trabalho independente.
- Para tarefas com frentes independentes, o Codex deve iniciar subagents nativos em paralelo, atribuindo a cada um uma tarefa e arquivos próprios. O Planner coordena e consolida; sempre chama o Designer para checagem antes de liberar Builders. O Designer pode concluir que revisão aprofundada não é necessária, mas registra essa avaliação.
- Mostre ao usuário uma lista de status por agent antes e durante o trabalho, atualizando para `pending`, `running`, `blocked`, `review` ou `completed` conforme o estado real. Não apresente como iniciado um agent que ainda não foi lançado.
```

## AGENTS.md:23-25 (score 20.505)

```
- Para Builders liberados em features, fluxos e mudanças de risco/impacto material, mantenha a tarefa em `review` e acione Fixer independente para validar critérios, contrato e validação pertinente. O Builder corrige e o Fixer revalida. Não exija sessão de Fixer para pesquisa somente de leitura ou alteração trivial já coberta por revisão/CI; registre a validação proporcional.
- Após o Planner fechar uma feature ou mudança de risco, inicie Designer antes do Builder. O Designer registra questões de fluxo, arquitetura, contrato, UX e riscos ou `sem revisão de design necessária` com justificativa. Para ajuste trivial, registre por que checkpoint não se aplica e não abra uma etapa pendente sem trabalho.
- Todo agent deve comunicar dúvidas, requisitos ambíguos, hipóteses contestadas ou discordâncias diretamente ao responsável pela tarefa/artefato. O responsável responde ou revisa o artefato; ninguém segue em silêncio com uma suposição contestada. Se não houver acordo, escale ao Planner e, para decisões de produto, ao usuário.
```

## README.md:8-10 (score 14.47)

```

Noventa oferece os papéis Planner, Designer, Builder e Fixer, acompanha tarefas e dependências, registra mensagens e mantém artefatos SDD. Nesta versão, ela organiza o trabalho e prepara prompts; não executa modelos de IA.

```

## docs/product/retention-feature-backlog.md:66-68 (score 13.553)

```
- **Como provar:** medir tempo até primeiro valor, conclusão da configuração, erros/duplicados por importação e uso continuado após 30/60/90 dias.
- **Dependências e questões:** definir entidades/campos importáveis, regras para conflitos, validação e desfazer importação, limites de arquivo, proteção de dados e como o prazo de migração aparece para empresa e suporte. Decisão confirmada: criar entidade própria da prestadora assinante e manter Clientes como carteira atendida; antes de implementar, planejar a transição de `customerId`, contas e dados existentes para esse tenant. O catálogo de grupos, formato, prazo e tratamento de erros continuam pendentes. Integração com sistemas externos não está assumida.

```

## frontend/src/app/App.jsx:39-41 (score 12.39)

```

const pageNames = { dashboard: "Visão geral", customers: "Clientes", imports: "Importar dados", extinguishers: "Extintores", hydrants: "Hidrantes, mangueiras e válvulas", "fire-alarms": "Alarmes de incêndio", "emergency-lighting": "Iluminação de emergência", "service-orders": "Ordens de serviço", "due-portfolio": "Vencimentos", sales: "Vendas" };

```

## README.md:14-16 (score 11.697)

```

Toda entrega de Builder fica em revisão até um Fixer independente validar o código, os contratos e os comandos relevantes. Se houver correções, o Fixer revalida antes de concluir a tarefa.

```

## docs/product/retention-feature-backlog.md:124-126 (score 10.859)

```

O objetivo final é retenção. Para conectar cada iniciativa a esse resultado, estabelecer baseline e coortes antes/depois; acompanhar retenção em 30/60/90 dias, retorno semanal por empresa, tempo até primeiro valor, conclusão de tarefas e uso por papel. Esses indicadores são sugestões para validar, não telemetria cuja existência foi confirmada.

```

## frontend/src/app/App.jsx:20-22 (score 8.953)

```
  { label: "GESTÃO", items: [
    { id: "dashboard", label: "Visão geral", icon: LayoutDashboard },
    { id: "customers", label: "Clientes", icon: Building2 },
```

## frontend/src/themes/dashboard/Dashboard.jsx:197-199 (score 8.953)

```
  return <section>
    <PageHeading eyebrow="ACOMPANHAMENTO DA OPERAÇÃO" title="Visão geral" description="Veja o que precisa de atenção e mantenha os serviços em dia." action={<Button onClick={open}><Plus size={16} /> Nova ordem de serviço</Button>} />
    <RoutinePanel orders={data.orders} refreshKey={data.dueSummary} navigate={navigate} />
```

## frontend/src/themes/service-orders/OrderModal.jsx:98-100 (score 8.953)

```
      if (!form.items.length) throw new Error("Selecione ao menos um equipamento para a ordem de serviço.");
      if (new Set(form.items.map((item) => String(item.equipmentId))).size !== form.items.length) throw new Error("Cada equipamento pode aparecer uma única vez na ordem. Resolva vencimentos duplicados antes de continuar.");
      if (form.items.some((item) => !ORDER_ACTIVITIES.has(String(item.activityType || "").toUpperCase()))) throw new Error("Escolha uma atividade compatível para cada equipamento da ordem.");
```

## frontend/src/shared/api/client.js:34-36 (score 8.73)

```
    const message = payload?.message || payload?.detail || payload?.error || (typeof payload === "string" ? payload : null);
    throw new Error(message || `Não foi possível concluir a solicitação (${response.status}).`);
  }
```

## frontend/src/shared/api/client.js:107-109 (score 8.73)

```
  const message = payload?.message || payload?.detail || payload?.error || (typeof payload === "string" ? payload : null);
  return new Error(message || `Não foi possível concluir a solicitação (${response.status}).`);
}
```
