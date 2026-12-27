# Plan

## Estado
Decisão humana T2 registrada. D9 está liberado pelo closeout Fixer T22. Checkpoint Designer T3 aprovado. Backend T4/T12 e Fixer T13 concluíram; frontend T7 e Fixer T8 também concluíram. Relatórios estão anexados ao SDD neste branch.

## Decisão e estratégia
1. Storage não é configurado até a infraestrutura de deploy ser definida. Não usar H2 ou filesystem público como fallback.
2. Bloquear o controle/fluxo de anexar até storage persistente estar configurado e validado. Para single-host usar volume privado persistente; para deploy distribuído usar storage S3-compatible.
3. Não aplicar expiração automática no MVP. Não oferecer exclusão/retificação nem remoção operacional direta de blobs; definir política, autoridade, backup e capacidade antes do rollout de storage real em produção.
4. O escopo é genérico para todos os itens atuais de OS, sem diferenciar serviço/nível e sem checklist normativo. Aceitar PDF/JPEG/PNG com validação de conteúdo e limite configurável, default de 10 MiB.
5. Backend T4 implementa pacote isolado `service_order_evidence`, migration V9, readiness, endpoints próprios por item e falha fechada com `503 EVIDENCE_STORAGE_UNAVAILABLE`; reutiliza somente em leitura entidade/repositório de item. Ownership detalhado em `tasks.md`; Fixer T5 revisa autorização, isolamento, contrato, limites e falhas.
6. Frontend T7 e revisão independente T8 passaram. Restante: reconciliar a alteração de `ServiceOrders.jsx` com a branch do lifecycle e preparar PR contra `main`.

## Dependências e paralelismo
Não existe fatia de implementação independente do vínculo ao OS/item. O checkpoint Designer T3 foi concluído. T4 tem ownership isolado e foi liberada pelo Planner; não pode editar os arquivos compartilhados do lifecycle backend. Cada Builder tem Fixer independente. T7 depende da API T4/T5 e do lifecycle frontend T9/T10 por compartilhar o tema `service-orders`.

## Limitações de validação D9
Closeout T22 liberou o contrato comum. Permanecem anotados na execução D9 os resultados históricos T3/T4 e a suíte completa inconclusiva por javatool; isso é risco ambiental já registrado, não bloqueio para o contrato liberado.
