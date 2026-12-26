# Plano — Programa sequencial Previx

## Objetivo e estratégia
Usar execuções Noventa separadas por feature e workstreams independentes em paralelo quando não compartilham arquivos/contratos. Esta execução coordena o roadmap; Designer revisa dependências globais e o corte de rebranding. Após clearance, Builder implementa a marca e Fixer valida em revisão independente. Workstreams de pesquisa/produto podem avançar em paralelo. Builders que dependem do modelo comum/OS aguardam contrato aprovado e ownership de arquivos. Após cada entrega aprovada pelo Fixer, iniciar automaticamente a próxima feature compatível, sem pedir novo comando ao usuário; pausar só diante de decisão material não inferível.

## Workstreams e estado atual
| Workstream | Execução/artefatos | Estado | Dependência antes de Builder |
|---|---|---|---|
| Marca Previx | TASK-7FBE3B95, este SDD; `design-review.md`, `branding-delivery.md`, `fix-report.md` | T1/T2/T3/T4 concluídos; T4 passou | Entrega aprovada; issuer `brasa` preservado |
| Hidrantes, mangueiras, válvulas | TASK-66287EFA (SDD próprio) | Descoberta/contrato propostos | Modelo comum de ativo/OS e Designer; nenhum Builder autorizado |
| Alarmes e iluminação de emergência | TASK-23DEDB0E (SDD próprio) | Descoberta concluída, Designer da família em andamento | Modelo comum aprovado; Builder segue bloqueado |
| Modelo comum de ativo/OS em lote | TASK-D9E0945D, SDD próprio; T2 em `SESSION-T2-D06B533E` preparado | T1 concluído; Designer ativo | Deve fechar migração aditiva, API, grupos opcionais e evento por componente antes de famílias |
| Outras recomendações | Sequência 7–11 abaixo | Planejadas, sem código | Reavaliar após modelo comum e cada dependência |

Os Designers dos streams familiares já sinalizaram que o sistema atual exige `extinguisherId` na OS. O Designer de alarmes adicionou a necessidade de agrupamento opcional (sistema/área/circuito/fonte) com IDs e registros de teste por componente. O Planner aceitou isso como requisito a avaliar no contrato comum; nenhuma implementação de família pode contornar a dependência.

## Descoberta do rebranding
Busca de fontes (`frontend/src`, `backend/src`, recursos e README) encontrou marca visível em `frontend/src/app/App.jsx` e `frontend/src/themes/auth/Login.jsx`, e issuer `brasa` em `JwtAccessTokenAdapter`. Verificar também `<title>`, metadados e eventuais documentos/exports na busca global, excluindo `dist`/`node_modules` para evitar artefatos gerados. O issuer é identidade técnica de tokens e pode afetar validação de JWT existente; manter por padrão, salvo parecer do Designer que justifique mudança segura e compatível.

Inventário refinado: `frontend/index.html` tem `<title>Brasa · Gestão de extintores</title>`; `run.sh` e `run.ps1` imprimem “Brasa iniciando”; README identifica o produto genericamente como MVP. Não foi encontrado export customer-facing com marca. `backend/.../JwtAccessTokenAdapter.java` usa issuer `brasa`; nomes de package, schema/tabelas, env vars e `frontend/package.json` são identificadores técnicos internos, fora da mudança de marca por padrão. Feature 1 deve atualizar todas as superfícies visíveis acima e verificar busca em fontes; logos podem ser ícone sem nome, mas não substituir/remover assets fora do escopo.

## Sequência detalhada
### 1. Marca Previx
Escopo de código pequeno, uma Builder task com arquivos UI/metadados e eventual documentação; Fixer separado. Aceite: todas as superfícies de marca atuais mostram Previx; busca de código-fonte relevante não deixa marca antiga em tela; build/testes aplicáveis passam; issuer e dados existentes preservados salvo decisão técnica explícita.

### 2. Base de equipamentos contra incêndio
Designer define modelo compartilhado e migração aditiva. Planejar importação/representação sem mudar a classe de dados e o histórico atual de extintores; definir identificador, cliente/local, família, situação ativa/inativa e vínculo a eventos. Prever agrupamento opcional de componentes por sistema/área/circuito/fonte, sem exigir grupo para equipamento independente. Eventos técnicos permanecem por item. Atributos invariantes no ativo comum; dados técnicos especializados em módulo/extensão por família (decidir após inspeção de código e API). Builder e Fixer na própria execução.

### 3–5. Famílias de equipamentos
Executar separadamente: (3) hidrantes, mangueiras, válvulas; (4) detectores, sensores e centrais de alarme; (5) iluminação de emergência. Em cada uma definir campos e registro de inspeção/teste/funcionamento/manutenção/bateria específicos apenas após revisar referência vigente e escopo. Prazos configuráveis e fonte/versão registrável; não afirmar conformidade legal automática.

### 6. Ordem de serviço em lote
Generalizar OS para atendimento de múltiplos equipamentos e tipo de serviço/campo/oficina, preservando estágio e evento individual por equipamento. O Designer deve esclarecer fluxo e migração antes de execução.

### 7–11. Oportunidades do discovery anterior
Registro técnico/comprovantes (7), agenda e follow-up (8), estoque e consumo (9), orçamento/contrato (10), importação/exportação e experiência móvel (11). Separar ainda mais caso o Designer identifique escopo excessivo. Reavaliar prioridade e dependências após cada entrega, sem iniciar duas features dependentes simultaneamente.

## Referências regulatórias — guardrail de produto
- [CBMERJ — notas técnicas vigentes](https://www.cbmerj.rj.gov.br/notas-tecnicas/) contém NTs específicas para hidrantes/mangotinhos e iluminação e registra atualização por ato estadual.
- [CBMGO — NT 22/2023](https://normas.bombeiros.go.gov.br/nt-22/) é fonte estadual para hidrantes/mangotinhos.
- [CBMMG — normas técnicas](https://bombeiros.mg.gov.br/normastecnicas.html) lista a IT de iluminação e sua relação com referência ABNT.
- [Manual público da Anvisa](https://www.gov.br/anvisa/pt-br/centraisdeconteudo/publicacoes/servicosdesaude/publicacoes/manual-seguranca-contra-incendio-em-estabelecimentos-assistenciais-de-saude.pdf) cita manutenção de mangueiras, mas é material de contexto, não fonte suficiente para automatizar calendário nacional.
- [Guia patrimonial da Fundação Biblioteca Nacional](https://www.gov.br/bn/pt-br/acesso-a-informacao-2/institucional/portarias/portarias-fbn-2023/portaria-fbn-no-088-de-09-de-novembro-de-2023-manual-de-gestao-patrimonial-de-bens-imoveis-fbn.pdf) cita referências ABNT para manutenção de sistema de alarme; validar com fonte vigente autorizada.
- [Trecho NBR 10898 hospedado pelo CAU](https://transparencia.caubr.gov.br/arquivos/2017_-_NBR_10898_-_Rev_6_-_23-5-201.pdf) parece edição antiga/recorte; não transformar seus dados em checklist de produção sem verificar edição atual autorizada.

Essas fontes mostram regras estaduais e referências normativas; não definem calendário universal. Cada Builder de família precisa de Designer para confirmação de jurisdição, versão e nível de prescrição. Se usuário não escolheu UF até a etapa que precise de valor padrão, Planner pergunta; cadastro genérico não fica bloqueado.

## Riscos e mitigação
- **Escopo excessivo:** uma execução por feature e entrega sequencial.
- **Compatibilidade de dados:** migrações aditivas; preservar histórico e contas atuais; não renomear package/DB/env como parte da marca visual.
- **Regulatório:** configurações e proveniência explícitas; separar prática comercial de obrigação legal.
- **Issuer JWT:** manter estável até análise; qualquer rotação requer estratégia de aceitação/expiração de tokens.
- **Mudança em telas compartilhadas:** Builder com ownership claro, sem outras sessões escrevendo os mesmos arquivos; Fixer revisa depois.

## Checkpoint de arquitetura
T2 precisa revisar (1) se rebranding é seguro mantendo issuer interno; (2) se roadmap deve preservar modelo atual e seguir base comum antes das famílias; (3) se a etapa atual requer decisão do usuário. Antes da fase de equipamento, designer deve novamente revisar especificação da feature concreta. Fontes estaduais indicadas acima são contexto; pesquisar página oficial na etapa concreta e registrar acesso/escopo.

## Execução
Nenhum Builder foi liberado. Espera-se retorno T2 do Designer para finalizar o plano e iniciar feature 1.
