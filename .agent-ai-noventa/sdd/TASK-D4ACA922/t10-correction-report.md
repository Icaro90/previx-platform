# Relatório Builder — T10

## Correção

- Ações “Novo extintor” e “Cadastrar primeiro extintor” agora navegam para Equipamentos com `EXTINGUISHER` pré-selecionado no cadastro central.
- A página de Extintores não abre mais seu modal de cadastro próprio. O modal central continua montando a requisição de extintor para `POST /api/extinguishers`, preservando o contrato e os campos existentes.
- A cobertura de `familyForSpecializedCreate` inclui extintores junto de alarmes, iluminação e hidrantes/mangueiras/válvulas, incluindo a família escolhida no filtro hidráulico.

## Validação

- `npm test` (em `frontend/`) — 38 testes passaram, 0 falharam.
- `git diff --check` — passou; sem erros de whitespace. O Git emitiu apenas avisos de conversão LF/CRLF nos arquivos de estado do Noventa.
- A tentativa `npm test -- --runInBand` não é suportada pelo runner Node configurado e foi substituída pelo comando correto `npm test`.

## Handoff

T10 está em revisão para o Fixer T11. Não foi marcada como concluída pelo Builder. A revisão deve conferir os CTAs em runtime, confirmar o preselect no modal central e validar o contrato `/api/extinguishers`.
