# Plan — onboarding de primeiro acesso

## Estado

Planner refinou o fluxo e registrou riscos. T1 será concluída após o Designer receber o checkpoint persistente. Nenhum código foi alterado.

## Fronteiras previstas

- **Frontend (`themes/auth`)**: representar estados `login`, `first-access-lookup`, `first-access-password` e `required-password-change`; iniciar o primeiro acesso com login; exibir respostas de lookup como status/form error acessível; conservar a troca administrativa obrigatória existente.
- **REST de entrada**: endpoint público de checagem POST com payload de login e resposta enum mínima. Endpoints públicos de auth continuam `permitAll`; o de conclusão permanece sob rate limiting.
- **Aplicação/portas**: introduzir um resultado de elegibilidade com estados explícitos, sem expor JPA/Spring no domínio; tratar conclusão que hoje retorna boolean silenciosamente como resultado/erro de aplicação.
- **JPA de saída**: procurar login normalizado; checar se é conta de cliente, primeiro acesso pendente e estado `customer.active`; revalidar e completar com lock na conclusão.
- **Login normal**: distinguir inativo somente após senha correta, por resultado/erro de aplicação apropriado; credenciais inválidas continuam genéricas.
- **Segurança/limites**: preflight novo coberto pelo rate limiter de autenticação antes do lookup, limite existente por IP e no-store; não fornecer detalhes de cliente/prestadora. Manter isolamentos atuais por prestadora para operações admin.

## Sequência

1. **Planner T1:** inventário atual, requisitos/contrato e riscos; enviar ao Designer uma pergunta persistida sobre semântica e fronteiras.
2. **Designer T2:** revisar segurança de enumeração/login-only aceito, autorização, tenant, contrato/status HTTP, rate limiting, atomicidade sob mudança de status e UX do primeiro acesso. Pode liberar sem mudança de arquitetura se justificar.
3. **Builder T3:** atualizar estados da tela e adaptar aplicação/porta/REST/adapter/security/rate limit para preflight e respostas claras; manter confirmação de senha no frontend e validação de comprimento 12–72 no backend.
4. **Fixer T4:** revisão independente de fluxos (elegível, inexistente, desabilitado, já ativado, inativado entre lookup e conclusão, login válido de cliente inativo, senha errada), rate limit, tenant, versão do token e builds/testes.
5. **Planner T5:** consolidar SDD/estado/artefatos, commit Conventional Commit, push e PR para `main`; merge somente mediante autorização explícita.

## Validação planejada

- Testes de aplicação/adapter: quatro estados no preflight e guarda de conclusão.
- Testes de controller/security: endpoint de lookup público e rate-limited; conclusão continua limitada; admin reset continua admin-only; respostas não contêm conta/empresa/tenant IDs.
- Testes de login: inativo + senha correta = disabled claro; inexistente ou senha errada = resposta genérica idêntica.
- Frontend auth flow tests: primeiro acesso começa em login único; elegível revela senha/confirm; respostas disabled/not-found/already-activated exibem estados certos; retorno ao login limpa estado transitório.
- Build/testes pertinentes de frontend e Gradle backend, com resultados reais anotados.

## Gate do Designer

Revisar: aceitação explícita de account enumeration no preflight; distinção entre estado de lookup e login comum; rate limit existente (campos `passwordReset*` são configurados mas não usados pelo filtro atual); como evitar que lookup exposto mostre dados não necessários; tratamento do caso “primeiro acesso já concluído”; mudança de estado entre checagem e conclusão; e se a política de login correto antes de mostrar “cliente desabilitado” é suficiente para a mensagem pedida.

O reset administrativo existente fica fora da implementação nesta execução. Análise de leitura mostrou que está dentro do modal de edição de cliente, mas o usuário não autorizou adicionar ação na linha; só a nota/recomendação deve acompanhar o contexto, sem introduzir essa mudança.
