# Plan

## Estado

Planner e Designer fecharam contrato. Campos opcionais de Customer: `document`/CNPJ, `phone` e `email`. Brasil/pt-BR; CNPJ alfanumérico suportado; API e banco persistem valores canônicos; máscara é apresentação da UI. Nenhuma regra nova de unicidade ou obrigatoriedade.

## Divisão

- T17 frontend: máscara progressiva e exibição para CNPJ numérico/alfanumérico e telefone BR, validação UX de e-mail, testes e envio de valores canônicos. Escopo `frontend/` apenas.
- T18 backend: normalizar/validar CNPJ, telefone e e-mail na fronteira do domínio, persistir/responder valores canônicos, manter campos opcionais e cobrir API/casos de uso com testes. Escopo `backend/` apenas.
- T19 Fixer: revisar T17 e T18 separadamente assim que cada Builder chegar a `review`; conferir contrato, testes e build; solicitar correções e revalidar antes de aprovar.

## Estratégia e riscos

- Builders podem trabalhar em paralelo por diretórios sem sobreposição. Inicie a revisão Fixer para cada entrega sem aguardar a outra.
- Use vetores oficiais confiáveis para dígitos verificadores do CNPJ alfanumérico; não invente regra.
- Não altere unicidade, obrigatoriedade ou suporte internacional porque não foram solicitados.
- Testes cobrem vazios, máscara/canonicalização, formatos válidos e inválidos.
