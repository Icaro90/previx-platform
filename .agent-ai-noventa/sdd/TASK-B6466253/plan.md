# Plan

## Estado
Checkpoint do Designer concluído: sem mudança de arquitetura necessária. Builder liberado apenas para testes backend; produção permanece fora de escopo.

## Estratégia
1. Atualizar helpers HTTP para criar/ativar conta pelo contrato atual, obter JWT real via `/api/auth/login` e não ler `created.token` ou `firstAccessToken`.
2. Atualizar testes HTTP/service de primeiro acesso para `{username,password}` sem token e resposta 204, mantendo casos de desconhecido, conta desabilitada, tamanho/normalização e limite de tentativas.
3. Substituir testes de reset por token removido pela semântica de reset administrativo: JWT limitado com `mustChangePassword=true`, acesso restrito até concluir a troca e login normal depois.
4. Corrigir filtros e testes de rate limit para os endpoints atuais: login e `POST /api/auth/first-access/complete` com método/path exatos.
5. Corrigir o helper `ServiceOrderWorkflowApi` e os 6 helpers de `ApiAuthorizationMatrix`; não alterar expectativas de domínio de ordem de serviço sem reproduzir uma falha independente.
6. Fixer roda os 16 casos categorizados e valida a suíte backend relevante; registrar quais falhas eram cascata e quais exigiram ajuste de teste.

## Ordem e risco
Uma mudança em helpers de autenticação pode resolver em cascata testes de ordem de serviço; Builder corrige o setup comum antes de alterar asserts de domínio. Nenhum código de produção neste escopo.

## Resultado
Os helpers agora concluem primeiro acesso por username e senha e autenticam por JWT. A suíte direcionada e a suíte backend completa passaram com ambiente de autenticação isolado. Não houve alteração em produção.

## Revisão
O Builder observou inicialmente 401 depois de first-access 204, mas rastreou o problema a credenciais herdadas do ambiente da máquina: a suíte passou ao usar credenciais de teste isoladas. O helper agora também verifica persistência do hash e vínculo/estado ativo do cliente. Não foi reproduzido defeito de produção. Fixer deve revisar contrato e evidências antes de concluir T3.
