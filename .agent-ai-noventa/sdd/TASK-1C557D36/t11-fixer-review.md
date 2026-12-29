# T11 — Fixer review do tenant/backfill

**Veredito:** reprovado; correção solicitada em T12.

## Validação independente

- `backend/gradlew.bat test -x buildFrontend --rerun-tasks` — BUILD SUCCESSFUL; 7 tarefas executadas.
- `git diff --check` — passou; apenas avisos de conversão LF/CRLF nos arquivos de estado do Noventa.
- O teste `ApiAuthorizationMatrixTests.adminsAndUsersCannotCrossServiceProviderBoundaries` cobre o ADMIN de duas prestadoras e valida que listas/detalhes de equipamento não cruzam o tenant.

## Achado

O teste cria `secondProviderUser`, mas não usa `secondProviderUser.token()` para tentar acessar os dados de outra prestadora. O cenário verifica o vínculo do USER com o segundo provider no banco, mas não prova por HTTP que esse USER não consegue consultar ou alterar customer, equipamento, ordem de serviço ou evidência do provider legado. O checkpoint Designer em `designer-architecture.md` linha 45 pede explicitamente testes em duas prestadoras com ADMIN e USER, incluindo listagem, busca/detalhes, mutações por ID e OS/equipamento/evidência.

O código revisado resolve o tenant da conta persistida e passa `ProviderId` nas operações de leitura/mutação examinadas. A suite completa passou, mas isso não substitui a verificação HTTP ausente do USER cross-provider. Não encontrei outro teste equivalente na busca da suite.

## Próxima ação

T12 deve usar o token real do USER do segundo provider para tentar listar e acessar IDs de customer/equipamento/OS/evidência pertencentes ao provider legado e uma mutação por ID, confirmando 403/404 ou resultado vazio conforme o contrato e ausência de dados do outro tenant. Depois, Fixer deve repetir a revisão e validar o comportamento.
