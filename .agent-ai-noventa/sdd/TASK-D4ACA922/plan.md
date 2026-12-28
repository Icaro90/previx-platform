# Plan

## Estado
Planejamento do item 5 concluído; aguardando checkpoint obrigatório do Designer. Nenhuma implementação foi iniciada.

## Intenção e recomendação
Equipamentos já cumpre o papel de inventário transversal, filtros e agrupamentos. O ponto confuso é a ação de cadastro restrita a extintores. Recomenda-se tornar a página o início único do cadastro por família e manter as páginas especializadas para acompanhar vencimentos, históricos e serviços.

## Caminho proposto para futura implementação
1. Designer confirma fluxo, limites das famílias e compatibilidade do cadastro de extintores com o contrato comum.
2. Mapear por família campos comuns, detalhes técnicos, regras de validação e destino de persistência. Reusar contratos/adaptadores existentes quando couber; não criar uma segunda fonte de verdade. Antes do Builder T6, registrar como beans os adapters existentes de hidrante, mangueira e válvula, pois o `POST /api/equipment` depende de `EquipmentFamilyExtensionPort` e não há esses beans no contexto atual.
3. Introduzir o seletor de família e formulário dinâmico acessível a partir de Equipamentos. Encaminhar ações “Novo” das páginas especializadas para essa entrada com a família pré-selecionada.
4. Preservar os recursos particulares de cada página especializada. Para Extintores, usar `/api/extinguishers`; para demais famílias, usar `/api/equipment`. Não trocar chamadas nem mover dados.
5. Validar todos os tipos, edição, erros, refresco da carteira e consistência entre inventário e visões especializadas; validar responsividade e acessibilidade. Reusar `EquipmentApiContractTest` e `EquipmentFamilyExtensionTest` para backend; criar cobertura de UI no local apropriado, pois `Equipment.test.jsx` não existe.

## Riscos e dependências
- Duas famílias/rotas com aparência de registro comum podem ter persistência separada; confirmar entidades, IDs, histórico e prazos de extintores antes de qualquer migração.
- Nem todas as famílias têm hoje formulário central equivalente; cobertura de detalhes específicos deve vir dos contratos existentes e não de um formulário genérico que descarte dados.
- A remoção de telas especializadas pode retirar fluxos de inspeção/prazo/serviço. Esta proposta as mantém como vistas operacionais.
- Nenhuma pesquisa externa é necessária nesta fase, pois as decisões são internas ao produto e os contratos estão no repositório.

## Revisão do escopo após inspeção do Builder
T4 foi bloqueada porque a proposta inicial supunha que todas as famílias funcionavam em `/api/equipment`; os adapters de HYDRANT, FIRE_HOSE e VALVE existem, mas não estão registrados como beans. O caminho é tecnicamente viável sem decisão humana: T6 substitui T4, inclui o registro dos três adapters e cobertura backend/frontend com arquivos existentes ou novos explicitamente identificados. T4 permanece bloqueada como escopo supersedido e T5 continua vinculada à T4; a validação independente automática de T6 é T7.

## Decisão sugerida
Prosseguir com cadastro central e manter páginas especializadas, usando-as como visões/atalhos por família. Não migrar dados de extintores como parte da unificação visual. Não foi identificada uma decisão humana material para a etapa de avaliação; o Designer deve confirmar se essa separação atende ao fluxo e se a fronteira técnica é suficiente.
