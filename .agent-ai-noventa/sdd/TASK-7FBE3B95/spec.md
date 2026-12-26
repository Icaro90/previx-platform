# Especificação — Programa de evolução Previx

## Solicitação
Converter as recomendações do Planner em features nomeadas e entregá-las uma por vez. Ao aprovar uma entrega no Fixer, iniciar automaticamente a próxima feature. A interface deve usar a marca **Previx**. O produto deve evoluir para controle de sistemas/equipamentos de segurança contra incêndio, incluindo hidrantes, mangueiras, válvulas, alarmes (detectores, sensores e centrais) e iluminação de emergência, com inspeções, testes, funcionamento, baterias e manutenção conforme a categoria.

## Contexto confirmado
- Aplicação de uma prestadora de serviços, com backend Spring em `backend/` (arquitetura hexagonal) e React em `frontend/` organizado por temas.
- Já existem clientes, extintores, ordens de serviço, vendas, autenticação e painel.
- Marca atual aparece na navegação e login como “brasa”; token JWT contém issuer `brasa`.
- Não há requisito de portal de cliente, multiempresa, integração automática ou faturamento fiscal.
- O contrato comum de ativo deve prever agrupamento opcional (por exemplo, dispositivos em um sistema/área ou luminárias em circuito/fonte) e manter identificação e eventos técnicos por componente. Itens isolados continuam válidos.
- Atributos invariantes do equipamento ficam no modelo comum; atributos técnicos por família ficam em extensão/módulo específico, sujeito a confirmação do Designer para domínio, persistência e API.

## Critérios de trabalho
- Cada feature deve ter SDD próprio, escopo e aceite verificáveis, dependências explícitas e execução Noventa separada quando iniciar.
- Não iniciar Builder antes do checkpoint Designer.
- Manter cada Builder em `review` até Fixer independente passar; depois iniciar a próxima feature sem esperar nova solicitação.
- Preservar clientes, contas, equipamentos, histórico e dados existentes. Não recriar ou apagar a base de dados.
- Separar requisito formal citado de decisão de produto. Não apresentar checklist, intervalo ou conformidade como universal sem fonte oficial atual, região/escopo aplicável e validação apropriada.

## Roadmap proposto (prioridade e ordem de dependência)
1. **Marca Previx nas telas** — substituir marca visível em login e aplicação e atualizar referências de produto/documentação necessárias; avaliar issuer JWT sem invalidar sessões ou compatibilidade indevidamente.
2. **Cadastro unificado de equipamentos de incêndio** — modelar tipos/categorias e localização/responsabilidade do cliente para extintores existentes e novos equipamentos, sem migrar destrutivamente dados atuais.
3. **Hidrantes, mangueiras e válvulas** — inventário e ciclo de inspeção/manutenção com resultado por item e eventos auditáveis.
4. **Alarmes de incêndio** — cadastro de detectores, sensores e centrais; planejamento e registro de testes/manutenção conforme escopo aplicável.
5. **Iluminação de emergência** — cadastro de luminárias/sistemas e registros de funcionamento, bateria e manutenção.
6. **Ordens de serviço em lote e fluxo operacional** — agregar vários equipamentos por visita/lote, transições operacionais e evento/histórico por equipamento.
7. **Registro técnico e comprovantes** — dados estruturados, anexos/laudos e rastreabilidade, depois de fonte técnica aplicável e regras de armazenamento validadas.
8. **Agenda de vencimentos e follow-up comercial** — converter alertas em ações rastreáveis; contato inicial manual.
9. **Estoque e consumo na OS** — catálogo, movimentação, uso e custo conforme regras acordadas.
10. **Orçamentos e contratos recorrentes** — proposta, conversão em OS e renovação conforme processo da prestadora.
11. **Importação/exportação e experiência móvel** — considerar após os modelos estabilizarem.

## Referências e enquadramento
Fontes estaduais indicam que especificações e atualizações variam por Corpo de Bombeiros. Ex.: [CBMERJ — Notas Técnicas](https://www.cbmerj.rj.gov.br/notas-tecnicas/) lista documentos para hidrantes/mangotinhos e iluminação; [Corpo de Bombeiros de Goiás — NT 22/2023](https://normas.bombeiros.go.gov.br/nt-22/) trata do sistema de hidrantes/mangotinhos; [CBMMG — Normas Técnicas](https://bombeiros.mg.gov.br/normastecnicas.html) lista IT de iluminação de emergência. Materiais públicos federais citam referências ABNT para mangueiras, alarmes e iluminação, mas não substituem texto vigente autorizado nem definem um calendário nacional aplicável a toda instalação. O produto deve permitir parâmetros por região, categoria, fabricante/manual, contrato e perfil de serviço; as regras e referências específicas são decisão do Designer em cada feature. Acesso em 2026-12-26.

## Decisões em aberto
- Região/UF inicial para presets de referência regulatória não foi informada. Não bloquear cadastro/gestão genérica; manter parâmetros configuráveis sem preset legal até esclarecer.
- Escopo exato de serviços da prestadora por categoria (inspeção própria, manutenção própria ou terceirizada, atendimento em campo/oficina) deve ser perguntado quando afetar campos obrigatórios ou fluxo.
- Checklist ou cadência padronizada depende de acesso autorizado à edição vigente da norma/IT aplicável e validação técnica. Enquanto isso, registrar dados observados e permitir configuração, sem afirmar conformidade.

## Primeiro corte a executar
Somente a feature 1 (marca Previx), após Designer. Inventariar nome em todas as telas, login/sidebar, título/metadados do app, documentos e exports customer-facing se existirem. Não alterar razão social, dados de clientes, esquema de persistência, senhas nem conteúdo histórico. Identificadores internos e issuer JWT permanecem estáveis por padrão; mudança de issuer só pode ocorrer se a validação do Designer confirmar compatibilidade e risco aceitável.
