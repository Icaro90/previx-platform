# Plano — Acesso por empresa

## Análise
O cadastro de cliente já emite e apresenta o token inicial no próprio modal. O que está separado é a administração posterior de primeiro acesso e reset. Portanto, o principal ajuste de UX é exibir o vínculo/estado da conta e as ações correspondentes junto ao registro do cliente.

O estado comercial do cliente não deve ser confundido com o estado da credencial: um cliente pode estar ativo na carteira enquanto a conta ainda aguarda primeiro acesso, ou pode ter uma senha definida. Hoje não existe flag `active` na conta de usuário. Também há apenas um usuário por cliente no MVP.

## Caminho recomendado após decisão humana
1. Manter a emissão inicial atual após criar cliente e continuar mostrando o token uma única vez.
2. Em edição/detalhe do cliente, apresentar um bloco de acesso com login e estado de primeiro acesso/conta configurada.
3. Para conta pendente, oferecer reemissão de token de primeiro acesso; invalidar token anterior conforme comportamento atual.
4. Para conta que concluiu primeiro acesso e definiu senha, oferecer “Exigir troca de senha no próximo acesso”; persistir estado na conta e não emitir token de primeiro acesso/reset nessa ação.
5. No login seguinte, autenticar a senha atual e entregar sessão limitada ao fluxo obrigatório de troca; após sucesso, limpar o estado e estabelecer sessão normal. O backend bloqueia acesso às APIs do produto enquanto a troca estiver pendente.
6. Manter endpoints de gestão de acesso com autorização ADMIN e não expor token bruto, hash ou segredo em leitura/listagem. Reaproveitar para primeiro acesso o hash, expiração, uso único e rate limiting existentes.
7. Invalidar sessões JWT normais anteriores quando o ADMIN exigir a troca; o modelo JWT atual é stateless, então a implementação precisa de versão/revogação consultável em rotas protegidas (ou registrar explicitamente uma limitação aceita se não invalidar sessões existentes).

O sistema atualmente só emite token de reset a partir de um pedido público pendente. A decisão humana escolheu exigir troca no próximo acesso, logo o plano não deve reaproveitar essa emissão de reset: precisa de novo caso de uso/endpoint ADMIN para marcar o estado de credencial e de uma etapa de autenticação restrita para completar a troca. Isso afeta persistência, login/JWT, autorização e frontend.

## Dependências e revisão
- Designer deve avaliar a distinção de estados, contrato de leitura da conta, endpoint administrativo de reset direto, exposição/entrega do token e compatibilidade com a API atual.
- A avaliação pode concluir sem Builder enquanto o usuário não decidir entre emissão de reset manual sob ação do ADMIN e reset obrigatório no próximo login.
- Não há pesquisa externa necessária: o desenho depende dos fluxos e contratos já implementados no repositório.

## Validação para eventual implementação
- Confirmar que cliente ativo/inativo e conta pendente/conta com senha são mostrados separadamente.
- Confirmar distinção independente entre cliente ativo/inativo e conta pendente/conta com senha/troca obrigatória.
- Confirmar que somente conta que concluiu primeiro acesso pode ser marcada; a ação não muda senha nem emite token. A reemissão de primeiro acesso continua indisponível para conta com senha.
- Confirmar que login com troca obrigatória produz credencial restrita, que APIs de negócio negam acesso antes da troca, e que concluir nova senha limpa o estado sem criar bypass.
- Confirmar como sessões JWT emitidas anteriormente são invalidadas; cobrir sessão pré-existente e tentativa de contorno no backend.
- Confirmar proteção ADMIN nos endpoints e resposta de leitura sem token/hash/segredo; preservar resposta genérica do pedido público de reset.
- Testar backend e frontend para estados, falhas, acesso e concorrência/idempotência da ação administrativa.

## Implementação T3
- `auth_users` persiste `must_change_password` e `credential_version`, adicionados pela migração Flyway V10. A marcação ADMIN incrementa a versão uma única vez; a conclusão da troca e resets concluídos incrementam novamente.
- JWTs de contas carregam `account_id`, `credential_version` e acesso `FULL` ou `PASSWORD_CHANGE`. O conversor de autoridades consulta a versão e os estados atuais da conta em cada requisição protegida. Credenciais antigas não recebem a autoridade de acesso completo e a credencial limitada só recebe autoridade para concluir a troca.
- O login retorna `mustChangePassword`. A troca obrigatória usa o username e a versão vinculados ao JWT restrito, valida a senha e retorna uma nova sessão normal depois da alteração persistida.
- `GET /api/customers` inclui `accountAccess` apenas para ADMIN e nunca inclui token. A ficha do cliente oferece reemissão de primeiro acesso apenas enquanto pendente e exigência de troca de senha somente depois da definição de senha.
- A UI força a troca antes de abrir o workspace. O backend continua bloqueando chamadas de negócio mesmo que a UI seja contornada.

## Estado
Decisão humana registrada sem dúvida pendente. T3 entregou a implementação e seus testes, e aguarda revisão independente do Fixer. Ver evidências em `t3-implementation-report.md`.
