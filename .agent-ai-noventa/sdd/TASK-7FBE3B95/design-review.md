# Designer review — Roadmap Previx e corte inicial de marca

**Execução:** `TASK-7FBE3B95` · **Tarefa:** `T2` · **Data:** 2026-12-26

## Resultado

**No adjustment needed para liberar o Builder da marca.** O corte inicial é pequeno e independente do modelo de equipamentos. Atualizar superfícies de marca e metadados/documentação inventariados, mantendo autenticação, issuer e dados sem mudança. Não existe decisão pendente do usuário para essa entrega.

## Parecer técnico e UX

- A busca no código fonte em 2026-12-26 encontrou a marca visível em `frontend/src/app/App.jsx`, `frontend/src/themes/auth/Login.jsx`, `frontend/index.html`, `run.ps1` e `run.sh`. Atualizar navegação e login para “Previx”, `<title>`/metadados e mensagens de inicialização para manter consistência da primeira abertura ao uso. O subtítulo pode descrever gestão de equipamentos de segurança contra incêndio em vez de limitar o produto a extintores; manter tom de produto operacional para prestadoras.
- Não encontrei README com marca antiga nem exports customer-facing existentes. Atualização de README fica opcional; não expandir escopo para pacotes, entidades/tabelas, nomes de variáveis ou identidade da aplicação sem necessidade demonstrável.
- Manter `.issuer("brasa")` em `JwtAccessTokenAdapter`. Esse valor valida tokens JWT emitidos; alterá-lo pode rejeitar tokens já emitidos e não é requisito da mudança visual. Marca de tela e emissor técnico são conceitos diferentes.
- O rebranding não deve tocar credenciais, banco, usuários, clientes nem histórico. Fixer deve buscar “Brasa/brasa” no código fonte customer-facing e checar que o issuer técnico continua `brasa`, além de rodar build apropriado.
- O roadmap por dependência faz sentido: feature Previx pode ser implementada agora; as famílias aguardam modelo comum e contrato de OS. O contrato comum precisa incluir cliente/local/família/status e evento individual por item, e deve prever agrupamento opcional de itens em sistema/área/circuito. Isso não é requisito para o rebranding.

## Guardrails das futuras famílias

Referências estaduais de Goiás, Rio de Janeiro e Minas Gerais indicadas no spec (CBMGO NT-19/NT-18, catálogo CBMERJ NT 2-07/NT 2-06, catálogo CBMMG IT 13) são apropriadas para demonstrar escopo e alterações jurisdicionais. Nenhuma delas, isoladamente, justifica frequência nacional universal. Não gerar “conforme” automático nem preset até usuário informar estado/escopo e uma edição atual ser validada em fonte oficial/autorizada. A pesquisa dessas fontes foi registrada no SDD e consultada em 2026-12-26.

## Fontes

- [CBMGO — catálogo de legislação aplicável](https://www.bombeiros.go.gov.br/legislacao-aplicavel)
- [CBMERJ — Notas Técnicas](https://www.cbmerj.rj.gov.br/notas-tecnicas/)
- [CBMMG — Normas técnicas](https://bombeiros.mg.gov.br/normastecnicas.html)

Essas fontes dão contexto de requisitos e documentos estaduais; não prescrevem comportamento de branding e não substituem normas ABNT integrais. Acesso em 2026-12-26.
