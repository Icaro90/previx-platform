# Especificação — Acesso por empresa

## Solicitação original
Avaliar mover geração de token de acesso para dentro do cliente e simplificar o fluxo por empresa: se empresa/usuário já tiver cadastro ativo, não gerar token novo e iniciar reset de senha no próximo acesso. Investigar auth atual, segurança, contrato e UX; apontar ambiguidades de produto. Sem implementar.

## Evidências do repositório
- `POST /api/customers` cria o cliente e provisiona uma conta de usuário vinculada; a resposta inclui um token de primeiro acesso. A tela `CustomerModal` já apresenta esse token após o cadastro inicial.
- A tela administrativa `Usuários` (`InvitationAdmin`) lista contas pendentes de primeiro acesso e pedidos de reset. Os tokens são emitidos a partir dessas filas e entregues manualmente; o projeto não tem SMTP.
- O usuário é associado a no máximo um cliente (`customer_id` é único). O MVP não oferece múltiplos usuários por empresa.
- O campo `customers.active` indica se a empresa está ativa na carteira. `auth_users.firstAccessPending` distingue primeiro acesso de uma conta que já definiu senha. A conta de usuário não tem um booleano próprio de ativa/inativa; portanto “empresa ativa” e “conta já ativada” são estados diferentes.
- O fluxo de reset atual pede ao usuário um pedido público de redefinição e exige que o ADMIN emita o token correspondente. A resposta pública é genérica. Tokens são de uso único, expiram em 24 horas, têm hash persistido, propósito verificado e tokens anteriores não consumidos da mesma finalidade são invalidados ao emitir outro.

## Objetivo da avaliação
Definir a forma mais simples de administrar o acesso a partir do registro do cliente, sem ampliar o MVP para várias contas por empresa e sem expor tokens ou estado de conta a usuários não autorizados.

## Requisitos confirmados
1. A ação de acesso deve ficar junto ao cliente, em vez de exigir navegação para a tela administrativa separada.
2. Conta ainda no primeiro acesso usa a finalidade existente de primeiro acesso.
3. Para conta que já concluiu o primeiro acesso, usar o fluxo de redefinição de senha em vez de emitir outro token de primeiro acesso.
4. Tokens continuam one-time, com validade e armazenamento seguro existentes; o token bruto só é mostrado uma vez ao ADMIN para entrega manual.
5. Esta tarefa é avaliação/planejamento; não altera código de produto.

## Hipótese de planejamento
Reaproveitar os casos de uso/contratos atuais e expor, na área de acesso do cliente, o estado da conta e a ação apropriada: emitir/reemitir token de primeiro acesso para conta ainda pendente; iniciar reset para conta que já definiu senha. O fluxo de reset hoje depende de um pedido público já existente; tornar a emissão diretamente disponível dentro do cliente pode exigir um endpoint/admin use case para emissão por account/customer id, protegido por ADMIN. Não se deve incluir token bruto em listagens ou leituras do cliente.

## Decisão de produto pendente
“Cadastro ativo” pode querer dizer `customers.active == true` ou que o usuário já concluiu o primeiro acesso. E “reset de senha no próximo acesso” pode significar o ADMIN iniciar agora o reset e entregar manualmente o código para o usuário usar, ou forçar troca de senha durante o próximo login com um novo estado/fluxo. Essas opções têm contratos e UX diferentes. A pergunta e recomendação estão registradas no Planner/Noventa; o desenho final aguarda decisão.

## Decisão humana registrada
- “Ativa” significa que a conta concluiu o primeiro acesso e definiu senha; não se refere a `customers.active`.
- Para essa conta, o ADMIN deve exigir troca de senha no próximo acesso. Isso não significa emitir um token de primeiro acesso nem entregar um token de reset manual.
- Conta ainda pendente mantém a ação de emitir/reemitir token de primeiro acesso. O estado da conta e o estado comercial `customers.active` são exibidos separadamente.

## Parecer técnico do Designer
O fluxo exige mudança de autenticação, pois hoje `firstAccessPending` só separa a primeira senha das contas que já definiram senha; login bem-sucedido sempre recebe JWT normal, e os JWTs existentes são stateless. A avaliação recomenda adicionar um estado persistente de troca obrigatória na conta e uma ação administrativa autorizada na ficha do cliente. O estado deve ser retornado apenas em um resumo administrativo de conta sem campos de segredo; leituras/listagens nunca retornam token bruto. A ação de ADMIN deve ser idempotente e não deve alterar `customers.active` nem a senha atual.

No próximo login, o backend deve autenticar a senha atual e emitir uma credencial limitada para concluir a troca, sem liberar APIs do produto. A conclusão deve validar a nova senha, limpar o estado persistido e permitir uma nova sessão normal. A UI deve levar diretamente para uma tela/etapa de troca obrigatória, sem opção de contornar para a aplicação. O endpoint de conclusão precisa ser explícito e autenticado pela credencial limitada (ou alternativa de segurança equivalente documentada); a regra deve ser aplicada no backend, não apenas no frontend.

Há uma implicação que a implementação precisa resolver: JWTs normais emitidos antes de o ADMIN marcar a troca continuam válidos até expirar no desenho atual. Para que a exigência também bloqueie sessões já emitidas, a implementação deve adicionar revogação/versão de credencial validada em requisições protegidas, ou definir e documentar que a exigência vale somente para o próximo novo login e sessões anteriores continuam até expirar. A recomendação de segurança é invalidar as sessões anteriores. Este ponto técnico não altera a decisão de produto registrada; precisa constar no plano e nos testes.

### Contrato e UX recomendados
- No cliente: mostrar “Primeiro acesso pendente” com “Gerar token de primeiro acesso”; ou “Senha definida” com “Exigir troca de senha no próximo acesso”. Não chamar esse último estado de “cliente ativo”.
- A resposta de leitura da ficha/listagem do cliente pode conter estado de conta resumido, nunca token, hash de senha ou detalhes de credenciais. Rotas e ações são ADMIN-only e identificadas pelo cliente/conta vinculada.
- A emissão inicial no `POST /api/customers` pode seguir retornando o token uma única vez como já ocorre. Reemissão para primeiro acesso permanece uma ação separada e nunca deve ser permitida para conta que já definiu senha.
- A ação administrativa de exigência não emite token. O token bruto segue restrito ao resultado de emissão de primeiro acesso, mostrado uma única vez.
- Login deve comunicar de forma inequívoca que uma troca obrigatória está pendente; o JWT/estado de sessão resultante deve ser limitado até a troca concluir. Falha ou abandono não pode abrir acesso normal.

### Pesquisa e limites
Não foi necessária pesquisa externa. Evidências consultadas no repositório: `AuthController`, `LoginApplicationService`, `JwtAccessTokenAdapter`, `SecurityConfiguration`, `AccountAccessController`, `AccountAccessJpaAdapter`, `UserAccountJpaEntity`, `Login.jsx`, `App.jsx` e `CustomerModal.jsx`. Não houve alteração de código de produto nesta revisão.

## Fora de escopo desta avaliação
- Várias contas por empresa, envio automático de e-mail/SMS, gestão de papel por cliente, mudança de senha obrigatória para todas as contas ou alteração de regras de autenticação não pedidas.
