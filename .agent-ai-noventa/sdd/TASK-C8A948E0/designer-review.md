# Revisão do Designer — Acesso por empresa

## Resultado

**Ajuste necessário; sem nova decisão de produto.** A resposta humana fixa a regra: conta “ativa” para esta funcionalidade é aquela que concluiu o primeiro acesso e definiu senha. Para essas contas, o ADMIN exige troca de senha no próximo acesso. O campo `customers.active` permanece independente. Conta que ainda não concluiu primeiro acesso continua usando token de primeiro acesso.

## UX e fluxo

1. Na ficha do cliente, mostrar o estado de conta separadamente do estado comercial do cliente.
2. Em conta pendente, manter a ação de emitir/reemitir token de primeiro acesso, com exibição única ao ADMIN.
3. Em conta com senha definida, disponibilizar ao ADMIN a ação “Exigir troca de senha no próximo acesso”. A ação não emite token e não troca a senha naquele momento.
4. No próximo login válido, conduzir o usuário obrigatoriamente à definição de uma nova senha. Não deve haver acesso à aplicação até a conclusão. Tokens de reset manual continuam no fluxo atual de pedido público e não substituem esta decisão.
5. Exibir estado claro de troca obrigatória na ficha. A ação deve ser segura quando repetida e apresentar feedback de sucesso/falha.

## Arquitetura e contrato

- Persistir um estado de troca obrigatória na conta (`UserAccount`), controlado por caso de uso/porta de aplicação e adaptador de persistência; não acoplar domínio à JPA ou Spring.
- Criar ação REST ADMIN-only orientada ao cliente/conta, com resposta sem segredo. Confirmar que a conta vinculada concluiu primeiro acesso e não aceitar IDs de conta de outro cliente por engano.
- Incluir estado resumido de acesso na resposta administrativa da ficha/listagem de cliente, sem token bruto, hash de senha, hash de token ou segredo de autenticação.
- Ao autenticar credenciais corretas com troca pendente, emitir estado de autenticação restrito para completar somente a troca obrigatória. O contrato do login deve tornar isso explícito. O endpoint de conclusão valida a nova senha e limpa o estado de modo atômico; após sucesso, a sessão normal passa a ser obtida conforme contrato documentado.
- Aplicar a restrição no backend em toda rota de negócio. Um redirecionamento React sozinho não é controle de acesso.
- A emissão inicial do `POST /api/customers` pode manter a resposta one-time atual. Tokens de first access continuam hashados, expirados, de uso único e com invalidation da emissão anterior. Não retornar token em GET.

## Segurança e risco a resolver pelo Builder

JWTs existentes não têm revogação: `JwtAccessTokenAdapter` emite claims de subject/role com validade; o resource server os valida sem consultar o estado da conta em cada requisição. Se o ADMIN marca uma conta enquanto existe um JWT válido, esse JWT ainda autoriza APIs até expirar no desenho atual. Para cumprir a intenção de exigir troca, a implementação deve invalidar as sessões anteriores (por exemplo, versão de credencial/revogação consultada em requisições protegidas) e provar isso com teste. Se isso for deliberadamente substituído por uma regra que só se aplica a novos logins, tal limitação precisa voltar ao Planner para decisão de produto; o Designer recomenda não assumir essa limitação silenciosamente.

Outros critérios: endpoint de marcação ADMIN-only; reset não pode marcar conta pendente como “senha definida”; token de troca limitada não pode ser aceito em chamadas comuns; falha/abandono mantém o bloqueio; requisições concorrentes não podem consumir a troca em estado parcialmente limpo; ação repetida não expõe informação privilegiada.

## Evidências e validação

Revisados `AuthController`, `LoginApplicationService`, `JwtAccessTokenAdapter`, `SecurityConfiguration`, `AccountAccessController`, `AccountAccessJpaAdapter`, `UserAccountJpaEntity`, `Login.jsx`, `App.jsx` e `CustomerModal.jsx`. O código atual confirma emissão de JWT normal para todo login válido, sem estado de troca; `firstAccessPending` distingue primeiro acesso, e a emissão de reset depende de pedido público pendente. O `CustomerModal` só mostra o token inicial no cadastro.

Não rodei testes porque esta tarefa é revisão sem implementação. Não foi necessária pesquisa externa. Não consegui executar a CLI Noventa: `tsx` não está instalado nesta cópia do worktree, e `npm ci --offline` falhou porque `undici-types@6.21.0` não está no cache. Registrei o checkpoint em SDD; o Planner deve sincronizar o status/mensagem pela CLI disponível na sessão principal.

## Liberação

T2 concluída como checkpoint de arquitetura/UX, com ajustes requeridos registrados em `spec.md` e `plan.md`. Não há Builder nesta execução de avaliação. A implementação deve ser planejada em tarefa própria, depender deste parecer, incluir testes backend/frontend e receber revisão independente de Fixer.
