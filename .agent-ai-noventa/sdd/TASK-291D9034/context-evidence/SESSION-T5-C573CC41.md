# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\customer-first-access
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:16:01.373Z
- Query: Auth: primeiro acesso com validação prévia do login; conta desabilita… — Validar primeiro acesso Revisar independente da TASK-291D9034 T3: elegibilidade por login, estados de conta desabilitada/ativada, revalidação e isolamento de tenant; executar compileJava e frontend build. T4 automática pode estar presa na dependência do Builder em review. Primeiro acesso revela senha só após login elegível Conta desabilitada tem motivo claro após senha correta Conclusão revalida sob lock Rate limit e no-store preservados Tenant e respostas genéricas preservados Backend e frontend compilam backend/gradlew.bat compileJava; frontend npm run build
- Truncated: true

## README.md:40-42 (score 33.915)

```

Em Bash/Git Bash, também é possível executar `bash ./run.sh`. Os scripts iniciam frontend e backend e encerram ambos com Ctrl+C. Para teste local, os padrões são usuário `admin` e senha `123`; você pode sobrescrevê-los pelas variáveis `APP_AUTH_USERNAME`, `APP_AUTH_PASSWORD`, `APP_JWT_SECRET` e `APP_JWT_EXPIRATION_SECONDS`. Os scripts prendem o backend e o frontend a `127.0.0.1`; o proxy local encaminha `/api` para o backend nesse endereço. As credenciais padrão são somente para desenvolvimento local e não devem ser usadas em implantação. Em produção, configure credenciais e chave seguras e defina explicitamente a interface de rede conforme o ambiente. Acesse o frontend em `http://127.0.0.1:5173` e o backend em `http://127.0.0.1:8080`. O token fica em memória no navegador; atualizar a página exige novo login.

```

## AGENTS.md:22-24 (score 25.661)

```
- Mantenha os status e resultados da execução no Noventa usando a CLI quando houver uma execução criada. Registre mensagens e dependências relevantes. O acompanhamento no chat deve refletir o trabalho real dos subagents.
- Para Builders liberados em features, fluxos e mudanças de risco/impacto material, mantenha a tarefa em `review` e acione Fixer independente para validar critérios, contrato e validação pertinente. O Builder corrige e o Fixer revalida. Não exija sessão de Fixer para pesquisa somente de leitura ou alteração trivial já coberta por revisão/CI; registre a validação proporcional.
- Após o Planner fechar uma feature ou mudança de risco, inicie Designer antes do Builder. O Designer registra questões de fluxo, arquitetura, contrato, UX e riscos ou `sem revisão de design necessária` com justificativa. Para ajuste trivial, registre por que checkpoint não se aplica e não abra uma etapa pendente sem trabalho.
```

## frontend/src/themes/auth/Login.jsx:77-79 (score 24.728)

```
    } catch (failure) {
      const fallback = mode === LOGIN ? "Usuário ou senha inválidos." : mode === AUTH_MODE.REQUIRED_PASSWORD_CHANGE ? "Não foi possível atualizar a senha. Entre novamente para repetir o processo." : firstAccessEligible ? "Não foi possível concluir o primeiro acesso. Confira e tente novamente." : "Não foi possível verificar o login. Tente novamente.";
      const message = failure.message || fallback;
```

## frontend/src/themes/auth/Login.jsx:105-107 (score 24.728)

```
    {mode !== AUTH_MODE.REQUIRED_PASSWORD_CHANGE && <div className="auth-mode-links">{mode !== LOGIN && <button className="auth-mode-link" type="button" onClick={() => switchMode(LOGIN)}>Voltar para o login</button>}{mode === LOGIN && <button className="auth-mode-link" type="button" onClick={() => switchMode(FIRST_ACCESS)}>Primeiro acesso</button>}</div>}
    <p className="auth-footnote">No primeiro acesso, informe o login definido pelo administrador e escolha sua senha.</p>
  </section><div className="auth-orbit orbit-one"/><div className="auth-orbit orbit-two"/></main>;
```

## docs/product/retention-feature-backlog.md:66-68 (score 24.046)

```
- **Como provar:** medir tempo até primeiro valor, conclusão da configuração, erros/duplicados por importação e uso continuado após 30/60/90 dias.
- **Dependências e questões:** definir entidades/campos importáveis, regras para conflitos, validação e desfazer importação, limites de arquivo, proteção de dados e como o prazo de migração aparece para empresa e suporte. Decisão confirmada: criar entidade própria da prestadora assinante e manter Clientes como carteira atendida; antes de implementar, planejar a transição de `customerId`, contas e dados existentes para esse tenant. O catálogo de grupos, formato, prazo e tratamento de erros continuam pendentes. Integração com sistemas externos não está assumida.

```

## frontend/src/themes/imports/ImportData.jsx:91-93 (score 22.274)

```
    {result?.groups && <section className="surface import-result"><h2>Resultado da importação</h2>{Object.entries(result.groups).map(([group, rows]) => <div key={group}><h3>{groups.find((item) => item.id === group)?.label || group}</h3><p>{rows.filter((row) => row.status === "imported").length} importadas · {rows.filter((row) => row.status === "error").length} com erro</p>{rows.filter((row) => row.issue).map((row) => <p className="import-result-error" key={`${group}-${row.line}`}>Linha {row.line}: {row.issue}</p>)}</div>)}<button className="import-template" type="button" onClick={async () => { try { const { blob, fileName } = await apiBlob(`/api/imports/${encodeURIComponent(result.batchId)}/report`); const url = URL.createObjectURL(blob); const anchor = document.createElement("a"); anchor.href = url; anchor.download = fileName; anchor.click(); URL.revokeObjectURL(url); } catch (error) { onError(error.message || "Não foi possível baixar o relatório."); } }}><Download size={14} /> Baixar relatório CSV</button></section>}
    <div className="import-actions"><p>Clientes precisam existir antes de importar equipamentos, ordens ou vendas. Ordens também podem precisar de equipamentos já ca
```

## frontend/src/themes/customers/CustomerModal.jsx:71-73 (score 21.846)

```
      <Field label="Endereço / unidade" className="field-wide"><input maxLength="300" value={form.address} onChange={update("address")} placeholder="Rua, número, cidade" /></Field>
      {editing && isAdmin && <section className="customer-access-panel field-wide" aria-label="Acesso da conta"><div><strong>Acesso da conta</strong><p>{!accountAccess ? "Nenhuma conta vinculada a esta empresa." : accountAccess.firstAccessPending ? "Primeiro acesso pendente. O usuário ainda não definiu uma senha." : accountAccess.mustChangePassword ? "Troca de senha obrigatória pendente." : "Senha definida."}</p>{accountAccess?.username && <small>Login: {accountAccess.username}</small>}</div>{accountAccess && !accountAccess.firstAccessPending && <Button variant="secondary" type="button" disabled={saving || accountAccess.mustChangePassword} onClick={requirePasswordChange}>{accountAccess.mustChangePassword ? "Troca já exigida" : saving ? "Salvando…" : "Exigir troca de senha no próximo acesso"}</Button>}</section>}
      {!editing && isAdmin && <><Field label="Login do usuário interno" required className="field-wide"><input autoComplete="username" required maxLength="120" value={form.username} onChange={upd
```

## README.md:74-76 (score 21.213)

```

A carga é idempotente e pode ser repetida a cada inicialização. Os registros são fictícios e identificados pelo prefixo `DEMO-T7CFF5345`. São criados clientes, equipamentos, grupos, vendas, ordens e itens para todos os tipos, estados, etapas, modos de execução, resultados e faixas de datas suportados. Nenhum usuário ou senha padrão é criado. Use a conta admin configurada pelo ambiente; contas de cliente para testes de isolamento devem ser provisionadas separadamente.

```

## backend/src/test/java/com/previx/platform/extinguisher/adapter/config/AuthenticationRateLimitFilterTest.java:15-17 (score 19.653)

```

        assertEquals("/api/auth/login", AuthenticationRateLimitFilter.requestPath(request));
        assertTrue(AuthenticationRateLimitFilter.isLimitedRequest(request));
```

## backend/src/test/java/com/previx/platform/extinguisher/adapter/config/AuthenticationRateLimitFilterTest.java:52-54 (score 19.653)

```
        assertTrue(AuthenticationRateLimitFilter.isLimitedRequest(firstAccess));
        assertTrue(AuthenticationRateLimitFilter.isLimitedRequest(login));
        assertFalse(AuthenticationRateLimitFilter.isLimitedRequest(passwordReset));
```

## docs/product/retention-feature-backlog.md:124-126 (score 18.366)

```

O objetivo final é retenção. Para conectar cada iniciativa a esse resultado, estabelecer baseline e coortes antes/depois; acompanhar retenção em 30/60/90 dias, retorno semanal por empresa, tempo até primeiro valor, conclusão de tarefas e uso por papel. Esses indicadores são sugestões para validar, não telemetria cuja existência foi confirmada.

```

## backend/src/main/java/com/previx/platform/extinguisher/adapter/config/AuthenticationRateLimitFilter.java:18-20 (score 16.855)

```
/** Limits public login and first-access endpoints, using the peer address. */
public final class AuthenticationRateLimitFilter extends OncePerRequestFilter {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationRateLimitFilter.class);
```
