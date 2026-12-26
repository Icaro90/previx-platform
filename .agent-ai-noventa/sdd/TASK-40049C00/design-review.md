# Designer checkpoint — primeiro acesso e redefinição de senha

## Estado

Checkpoint realizado sobre o estado atual do produto e revisado após esclarecimento do usuário. O usuário confirmou que a conta pertence a um usuário interno da prestadora e fica associada a um Customer, sem criar portal ou conta para o cliente. Primeiro acesso e reset usam link/token de uso único, gerado para entrega manual pelo ADMIN. Não deve haver código para autenticar no login.

## Fatos observados

- O login atual é `POST /api/auth/login` com username/senha e JWT.
- O primeiro cadastro de usuário hoje usa convite criado por ADMIN (`POST /api/auth/invitations`) e aceito com código de uso único de 24 horas (`POST /api/auth/invitations/accept`). O código é compartilhado por canal externo.
- `auth_users` persiste username normalizado, username, hash da senha e role, sem relação a `Customer`.
- `Customer` tem email de contato, mas não há verificação de posse do email nem serviço SMTP. A configuração/contexto atual afirma explicitamente que o Brasa não envia email.
- A aplicação é de uma prestadora única. O papel `USER` atual não está vinculado a um cliente específico.

## Avaliação de UX, contrato e arquitetura

- A tela de login pode expor ações distintas para `Primeiro acesso` e `Esqueci minha senha`, ambas acessando casos de uso públicos separados do login. A aceitação do convite atual pode ser removida quando a estratégia de prova de identidade for aprovada; o login por senha/JWT permanece.
- Os casos de uso para provisionar a primeira credencial e solicitar/consumir reset devem ficar na camada application, através de portas de saída para persistência e entrega do token. REST permanece adaptador de entrada; persistência e eventual e-mail são adaptadores de saída. Domínio não deve depender de Spring/JPA.
- Primeiro acesso e reset devem usar segredo aleatório, armazenar apenas hash, ter expiração, uso único, consumo transacional e respostas que não revelem se um usuário existe. A senha segue BCrypt e a política atual de 12–72 caracteres.
- O primeiro acesso não pode ser autorizado apenas pelo username informado. Da mesma forma, um endpoint público de recuperação não deve devolver código/link ao navegador: isso equivaleria a não exigir prova de posse.
- Vincular autenticação à entidade `Customer` introduz uma decisão de autorização e possível isolamento de tenant. Se usuários de clientes puderem acessar a aplicação, as leituras e escritas devem ser escopadas ao cliente vinculado; simplesmente emitir um USER global deixaria os dados de todos os clientes expostos.
- Se a conta for provisionada durante a criação do cliente, definir como cadastro/edição lida com username duplicado, email vazio/não verificado, cliente inativo, e alteração posterior de username/email. O usuário não deve poder trocar email de recuperação sem verificação.
- Migração precisa preservar a conta ADMIN configurada por env e os usuários/convites já persistidos; decisões devem dizer o que acontece com convites pendentes e com contas USER sem relação a cliente.

## Decisões confirmadas pelo usuário

- A conta é de uma pessoa da prestadora interna e fica associada a um cliente cadastrado; não é um portal para o cliente.
- Primeiro acesso e reset usam um link/token único gerado pelo ADMIN e entregue manualmente por um canal externo.
- A tela de login deve ter ações `Primeiro acesso` e `Esqueci minha senha`; código/link nunca autentica diretamente nem substitui a senha.

## Contrato técnico recomendado

- Preservar a autorização/roles atuais e o acesso global do operador interno. O vínculo com `Customer` serve para associação operacional/auditoria e não cria isolamento por cliente. Não há requisito para novo RBAC nem para filtrar dados do operador; se o produto posteriormente exigir restrição de escopo, tratar isso como feature própria.
- Cadastro de cliente aceita username opcional conforme decisão de produto/UX do Planner. Quando informado, criar ou associar uma conta pendente ao Customer; não definir senha nem autenticar automaticamente no cadastro. O ADMIN gera uma ação de primeiro acesso e entrega o link manualmente.
- Reset público recebe username e responde sempre com confirmação genérica, sem revelar existência da conta. Como não há SMTP e o usuário pediu que possa solicitar, a interpretação proporcional é persistir solicitação de reset para conta conhecida e expô-la na área ADMIN existente, sem notificação externa. O ADMIN vê a fila, gera o link e faz a entrega manual. Solicitações inválidas/inexistentes não revelam resultado ao público e não criam links.
- Token/link deve vir de CSPRNG com entropia alta; guardar somente hash (SHA-256 adequado para token aleatório de alta entropia), nunca o valor bruto. Definir expiração curta e configurada (recomendação inicial: 24h, alinhada ao convite existente), uso único, transação com lock/consumo atômico e invalidação de token anterior ao emitir outro. Não persistir nem logar token bruto.
- Abrir link permite apenas formular senha; autenticação posterior continua exigindo username + senha por `/api/auth/login`. Validar a mesma política atual de 12–72 caracteres e BCrypt no armazenamento da senha.
- Para primeira senha, token só é emitido por ADMIN para uma conta pendente vinculada ao Customer. Para reset, token deve ser emitido após solicitação/administração e entregue manualmente; username isolado nunca prova identidade.
- Convites pendentes legados podem ser mantidos para migração/aceite temporário compatível, mas devem deixar de ser o caminho da UI para entrar. Contas já provisionadas e ADMIN env permanecem válidas; mudança de senha não deve revogar tokens JWT atuais salvo decisão explícita posterior.

## Riscos e pontos de atenção

- Se for requisito que o operador associado ao Customer veja apenas dados daquele cliente, isso exige autorização por recurso e teste de isolamento; não está incluso nesta feature confirmada.
- Como não há email, entrega manual é uma dependência operacional e reset não será autoexecutável até o ADMIN gerar e compartilhar o link.
- Como não há notificação, a solicitação persistida exige que o ADMIN verifique a fila na tela de usuários. Se o Planner preferir que a UI só instrua a pessoa a contatar o ADMIN, isso reduz persistência/UX, mas deixa de registrar a solicitação dentro do produto.
- Evitar que a tela pública gere/mostre o token, evitando enumeração, takeover e vazamento por logs/histórico do navegador.

## Resultado

O Designer não vê blocker de arquitetura/segurança após essas decisões. Builders podem seguir com o contrato acima; manter o vínculo com Customer sem isolamento novo e registrar qualquer necessidade de mudança de escopo antes de implementá-la.
