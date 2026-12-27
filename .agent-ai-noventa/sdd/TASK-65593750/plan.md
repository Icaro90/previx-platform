# Plan

## Estado
Plano v1 para feature/inspection-outcome. Revisão de design registrada em TASK-65593750.

## Estratégia
Decisão v2 registrada no Noventa. Opção B. Pendência nos três resultados sem aprovação. Em inspeção realizada com FAILED registrar data da última inspeção. NOT_TESTED e UNAVAILABLE registram apenas tentativa. Nenhum dos três renova prazos, libera ou condena automaticamente. Preservar histórico e conclusão da OS. Uma conclusão legada sem classificação não libera pendência anterior.

O item 6.1.4 do RTQ trata da data e das não conformidades no relatório de inspeção. A escolha de estado interno é uma decisão do Previx. Referências consultadas em 26/12/2026: [Portal IQ](https://portaliq.mdic.gov.br/requisitos/inspecao-tecnica-e-manutencao-de-extintores-de-incendio-portaria-58-2022?layout=relatorio_item), [RTQ](https://www.legisweb.com.br/legislacao/?id=479109) e [RoCost](https://rocost.com.br/preventivo-de-incendio/).

O Builder trabalha em backend/src,frontend/src/themes/service-orders/CompleteOrderModal.jsx. O Fixer revisa o contrato e valida a entrega antes do PR para main.
