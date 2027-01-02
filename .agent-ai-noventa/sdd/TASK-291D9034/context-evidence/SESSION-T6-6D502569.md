# Retrieved project context

- Provider: local-lexical
- Workspace: C:\Users\pilpa\OneDrive\Documentos\GitHub\previx-platform\.worktrees\customer-first-access
- Git revision: 23e7acd
- Workspace dirty: true
- Retrieved at: 2027-01-02T01:18:26.928Z
- Query: Auth: primeiro acesso com validação prévia do login; conta desabilita… — Consolidar auth e abrir PR Atualizar SDD com a revisão do Fixer, commit Conventional, push branch feature/customer-first-access e abrir PR para main; sem merge.
- Truncated: true

## frontend/src/themes/auth/Login.jsx:77-79 (score 24.728)

```
    } catch (failure) {
      const fallback = mode === LOGIN ? "Usuário ou senha inválidos." : mode === AUTH_MODE.REQUIRED_PASSWORD_CHANGE ? "Não foi possível atualizar a senha. Entre novamente para repetir o processo." : firstAccessEligible ? "Não foi possível concluir o primeiro acesso. Confira e tente novamente." : "Não foi possível verificar o login. Tente novamente.";
      const message = failure.message || fallback;
```

## AGENTS.md:11-13 (score 20.648)

```
- **Classifique antes de iniciar agentes ou artefatos.** Pergunta, análise ou pesquisa somente de leitura não cria branch, worktree, execução Noventa ou SDD. Responda com evidências e fontes quando aplicável.
- Para ajuste pequeno e isolado, use branch e PR conforme o fluxo Git, mas registre contexto, critério de pronto e validação no próprio PR/tarefa; não exija pacote completo de SDD, Planner e Designer. Acione Fixer quando houver impacto comportamental relevante, risco, ou quando o autor não puder validar independentemente.
- Para feature, mudança de fluxo, bug de escopo médio ou débito técnico com impacto, use Planner e SDD enxuto (spec/plan/tasks). Faça checkpoint do Designer quando houver UX, arquitetura, segurança, contrato/API, migração ou risco material. Para mudança trivial, o Planner registra que o checkpoint não se aplica, sem abrir uma tarefa de Designer apenas por formalidade.
```

## frontend/src/themes/auth/Login.jsx:104-106 (score 20.443)

```
    </form>
    {mode !== AUTH_MODE.REQUIRED_PASSWORD_CHANGE && <div className="auth-mode-links">{mode !== LOGIN && <button className="auth-mode-link" type="button" onClick={() => switchMode(LOGIN)}>Voltar para o login</button>}{mode === LOGIN && <button className="auth-mode-link" type="button" onClick={() => switchMode(FIRST_ACCESS)}>Primeiro acesso</button>}</div>}
    <p className="auth-footnote">No primeiro acesso, informe o login definido pelo administrador e escolha sua senha.</p>
```

## AGENTS.md:22-24 (score 14.704)

```
- Mantenha os status e resultados da execução no Noventa usando a CLI quando houver uma execução criada. Registre mensagens e dependências relevantes. O acompanhamento no chat deve refletir o trabalho real dos subagents.
- Para Builders liberados em features, fluxos e mudanças de risco/impacto material, mantenha a tarefa em `review` e acione Fixer independente para validar critérios, contrato e validação pertinente. O Builder corrige e o Fixer revalida. Não exija sessão de Fixer para pesquisa somente de leitura ou alteração trivial já coberta por revisão/CI; registre a validação proporcional.
- Após o Planner fechar uma feature ou mudança de risco, inicie Designer antes do Builder. O Designer registra questões de fluxo, arquitetura, contrato, UX e riscos ou `sem revisão de design necessária` com justificativa. Para ajuste trivial, registre por que checkpoint não se aplica e não abra uma etapa pendente sem trabalho.
```

## frontend/src/themes/customers/CustomerModal.jsx:71-73 (score 13.969)

```
      <Field label="Endereço / unidade" className="field-wide"><input maxLength="300" value={form.address} onChange={update("address")} placeholder="Rua, número, cidade" /></Field>
      {editing && isAdmin && <section className="customer-access-panel field-wide" aria-label="Acesso da conta"><div><strong>Acesso da conta</strong><p>{!accountAccess ? "Nenhuma conta vinculada a esta empresa." : accountAccess.firstAccessPending ? "Primeiro acesso pendente. O usuário ainda não definiu uma senha." : accountAccess.mustChangePassword ? "Troca de senha obrigatória pendente." : "Senha definida."}</p>{accountAccess?.username && <small>Login: {accountAccess.username}</small>}</div>{accountAccess && !accountAccess.firstAccessPending && <Button variant="secondary" type="button" disabled={saving || accountAccess.mustChangePassword} onClick={requirePasswordChange}>{accountAccess.mustChangePassword ? "Troca já exigida" : saving ? "Salvando…" : "Exigir troca de senha no próximo acesso"}</Button>}</section>}
      {!editing && isAdmin && <><Field label="Login do usuário interno" required className="field-wide"><input autoComplete="username" required maxLength="120" value={form.username} onChange={upd
```

## backend/src/main/java/com/previx/platform/extinguisher/application/auth/LoginApplicationService.java:11-13 (score 12.006)

```

    public LoginApplicationService(AuthenticatedUserPort credentials, AccessTokenPort accessTokens) {
        this.credentials = credentials;
```

## backend/src/main/java/com/previx/platform/extinguisher/adapter/in/rest/AuthExceptionHandler.java:50-52 (score 11.234)

```
        return ResponseEntity.status(HttpStatus.CONFLICT).header("Cache-Control", "no-store")
                .body(Map.of("message", "O primeiro acesso já foi concluído. Volte ao login e entre com sua senha."));
    }
```

## frontend/src/themes/customers/CustomerModal.jsx:44-46 (score 11.234)

```
      onClose();
      onSuccess(customer ? "Cliente atualizado." : `Cliente cadastrado. O login ${response?.userAccount?.username || username} já pode iniciar o primeiro acesso.`);
      await onSaved();
```

## README.md:8-10 (score 9.977)

```

Noventa oferece os papéis Planner, Designer, Builder e Fixer, acompanha tarefas e dependências, registra mensagens e mantém artefatos SDD. Nesta versão, ela organiza o trabalho e prepara prompts; não executa modelos de IA.

```

## docs/product/retention-feature-backlog.md:62-64 (score 9.754)

```
- **Problema:** cadastrar todo o histórico antes de começar pode exigir tempo e habilidade que empresas pequenas não têm.
- **Proposta:** implantação em etapas: entrada rápida com dados novos, ativos e demandas próximas; depois, importação do histórico por planilha, com mapeamento de colunas, prévia, validação, identificação de duplicados, progresso e prazo combinado para a migração.
- **Hipótese de valor/retenção:** obter valor antes de concluir uma migração completa deve aumentar a ativação e reduzir abandono no começo.
```

## README.md:14-16 (score 9.572)

```

Toda entrega de Builder fica em revisão até um Fixer independente validar o código, os contratos e os comandos relevantes. Se houver correções, o Fixer revalida antes de concluir a tarefa.

```

## frontend/src/themes/customers/Customers.jsx:67-69 (score 9.322)

```
        const active = isActiveCustomer(item);
        return <tr key={item.id} className={active ? "" : "customer-inactive-row"}><td><b className="cell-main">{item.companyName}</b>{item.document && <small className="cell-sub">{formatCnpj(item.document)}</small>}</td><td>{item.contactName || "—"}</td><td>{item.phone ? formatPhone(item.phone) : "—"}</td><td>{item.email || "—"}</td><td>{item.address || "—"}</td><td><StatusBadge status={active ? "ACTIVE" : "INACTIVE"} label={active ? "Ativo" : "Inativo"} /></td><td><div className="customer-row-actions"><button className="row-action" type="button" onClick={() => { setEditingCustomer(item); setModalOpen(true); }} aria-label={`Editar ${item.companyName}`}><Pencil size={14} aria-hidden="true" /> Editar</button><button className="row-action" type="button" onClick={() => changeStatus(item)} aria-label={`${active ? "Desabilitar" : "Reativar"} ${item.companyName}`}>{active ? <><UserX size={14} aria-hidden="true" /> Desabilitar</> : <><UserCheck size={14} aria-hidden="true" /> Reativar</>}</button></div></td></tr>;
      })}</tbody></table>{!rows.length && <div className="no-results">Nenhum cliente corresponde aos filtros.</div>}</div> : <Empt
```
