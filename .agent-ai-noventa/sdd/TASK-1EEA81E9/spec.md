# Segurança da aplicação — limites locais contra abuso (API6)

## Escopo
Mitigar brute force e spam em endpoints públicos de autenticação com um limite local e bounded por instalação, sem depender de gateway, Redis ou serviço externo. Preservar login JWT e reset genérico; não adicionar conta bloqueada, captcha, e-mail, multi-instance semantics ou lockout de usuário.

## Superfícies alvo
- `POST /api/auth/login`: proteger a verificação de credenciais e BCrypt contra tentativas repetidas.
- `POST /api/auth/password-reset-requests`: reduzir spam que enfileira pedidos. A resposta genérica existente permanece igual para pedidos processados dentro do limite.
- Fluxo de conclusão first-access/reset usa segredo aleatório de 256 bits e já é one-time/expiry; não limitar sem finding de consumo real ou requisito mensurável. Endpoints admin de emissão de token são autenticados e sem brute-force surface, reavaliar apenas se Designer encontrar razão.

## Recomendação para Designer revisar
- Chave: `HttpServletRequest.getRemoteAddr()` (peer IP) normalizado; não confiar em `X-Forwarded-For` sem proxy conhecido/configuração de trusted proxies.
- Rate limit de janela fixa por IP, configuração por endpoint, default proposto: login 10 requests/60s; reset request 5 requests/600s. Quota conta todas as requests (não pode usar credencial inexistente para escapar); reset permitido ainda retorna a mensagem genérica existente. Excesso responde HTTP 429 com `Retry-After`; não incluir username/account status.
- Estado em memória e local à instância. Limitar mapa, sugestão max 10.000 chaves ativas e expulsar slots expirados, para requests com IPs variados não causarem crescimento ilimitado.
- Limites/janelas e capacidade são settings env/properties com defaults não nulos, positivos e bounded. Não criar lockout por username; reinício zera counters, e distributed brute force exige outra etapa/infra não assumida.

## Acceptance criteria
1. Uma execução sob limite recebe o resultado normal; depois do limite, login e reset request respondem 429 com `Retry-After` numérico.
2. Reset não revela se username existe: dentro da quota, resposta/body permanecem idênticos; 429 depende da quota por source, não da conta.
3. Testes determinísticos de janela/limite/limpeza/capacity (Clock injetável ou componente testável), sem sleeps e sem network.
4. IPs diferentes têm quotas independentes; mudar XFF de caller não troca source key quando nenhum trusted proxy é configurado.
5. Armazenamento de counters tem teto comprovável/evicção; não vaza username/password/token para log, cache key ou response.
6. Controllers, login/reset, JWT payload and status for under-quota traffic unchanged; malformed/settings invalid ranges fail startup.
7. Builder/Fixer dono de arquivos isolados e Fixer repete teste com execução observada. No produção deploy claims; endpoint proxy caveat documentada.

## Limitações e tradeoffs
Rate limiting single-instance em memória é defesa contra abuso local, não controle distribuído; restart resets it. Peer-IP quotas can group legitimate NAT users and do not stop a distributed attacker. This is acceptable only for current one-installation/local scope; revisit if hosting topology changes.

## Decisão pendente
Designer deve aprovar key, limites default, endpoints e maximum entries; se a política for muito restritiva para usuários legítimos em NAT, sugerir alternativa. Nenhum Builder até esse checkpoint.

## Resultado do Designer
T2 aprovou a proposta sem decisão de usuário: peer `getRemoteAddr()` only, 10 requests/60s login, 5 requests/600s reset, max 10,000 keys, expirations/eviction, 429/`Retry-After`, count all, no lockout. As limitações NAT/restart/distributed/eviction constam em [designer-review.md](designer-review.md).

## Defeito confirmado de fixture de teste

O `DemoTestApplicationTests.contextLoads` do Fixer gerou XML e falhou porque `backend/src/test/resources/application.properties` não declara `app.security.rate-limit.*`; `RateLimitSettings` vincula `maximumEntries` como zero. É uma falha de configuração de teste, sem necessidade de alterar defaults de produção. T7 adicionará os valores aprovados em T2 somente ao fixture; T8 repetirá `contextLoads` e testes API6 relevantes.
