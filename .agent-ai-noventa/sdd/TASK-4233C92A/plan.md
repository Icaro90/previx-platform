# Plano de discovery e roadmap

## Método
1. Ler contexto do projeto, features recentes e modelos/fluxos reais do backend e frontend.
2. Separar capacidades existentes de lacunas; não recomendar duplicatas como features novas.
3. Consultar fontes oficiais atuais para restrições de inspeção/manutenção/selo; distinguir requisito citado de oportunidade comercial.
4. Comparar padrões públicos de produtos voltados a oficinas e prestadoras.
5. Solicitar revisão do Designer com foco em arquitetura, produto e guardrails regulatórios.
6. Entregar backlog priorizado com valor, evidência, esforço aproximado e dependências; não iniciar Builders.

## Sequenciamento sugerido (proposta, não decisão de implementação)
1. Fechar o modelo de OS para visita/lote e transições operacionais; depois dividir entrega em fluxo/agenda e entrega/coleta.
2. Fazer modelo técnico por equipamento/serviço e rastreabilidade/documentos; validar campos com fonte normativa atual e especialista antes de codificar checklists.
3. Converter vencimentos em follow-up/orçamento e medir retorno comercial.
4. Evoluir estoque/consumo/selos após o modelo de OS e materiais estar acordado.
5. Depois, cotação/contratos e importação, conforme operação confirmada.

## Riscos
- Regras regulatórias mudam e dependem de tipo/condição; datas do dashboard atuais não devem ser confundidas com motor de conformidade.
- ABNT NBR 12962/12274 não foi consultada em texto integral; qualquer checklist detalhado precisa de acesso e validação.
- Produtos concorrentes são fontes de padrões de UX/mercado, não evidência de obrigação ou de demanda já confirmada pelo usuário.
- Armazenar fotos/documentos amplia questões de acesso, retenção e backup; decidir junto à futura arquitetura.

## Checkpoint Designer
Pedido persistido no log Noventa para T2 (`architecture_question`, mensagem `f63ff6f9-4940-4899-966a-b4b2d6a0d77b`) e respondido por Designer (`9ba3d7c6-d292-4c4c-a5fd-a86423e05762`). O checkpoint recomenda o fluxo vencimento → agenda/OS → execução → histórico/comprovante, atendimento em lote, evento por equipamento e regras de prazo configuráveis/versionadas. Não requer decisão humana para este discovery. Checklist detalhado depende de consultar a especificação vigente e de validação técnica; ABNT não foi acessada.

## Execução
Discovery apenas. Não criar Builder/Fixer para código nesta execução. Nenhum servidor, build ou teste necessário para a análise.
