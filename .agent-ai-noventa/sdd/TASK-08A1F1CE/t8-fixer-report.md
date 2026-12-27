# Fixer report — T8 frontend evidências

## Resultado

**PASS.** A implementação T7 atende ao checkpoint Designer v5 e aos critérios da UI de evidências por item.

## Revisão independente

- `ServiceOrderEvidencePanel` recebe `orderId` e `itemId` e é montado dentro do item persistido correspondente em `ServiceOrders.jsx`.
- A UI consulta capability por item. O botão e o input permanecem desabilitados quando readiness é falsa, ausente ou quando a consulta falha; o estado indisponível usa a mensagem aprovada pelo Designer.
- A listagem só é carregada quando o backend informa readiness positiva. Upload usa `apiFormData`; download usa `apiBlob` sem converter o conteúdo binário para texto. Não há exclusão ou substituição de arquivos.
- Os helpers novos preservam bearer auth, versionamento de sessão e comportamento 401. Multipart não define `Content-Type`, permitindo que o browser gere o boundary. O nome de download vindo de `Content-Disposition` é sanitizado.
- Os testes cobrem o multipart sem header manual, auth/401, bytes de download, sanitização de nome, rotas por OS/item e upload. Componente visual foi inspecionado diretamente; não há dependência de teste React no pacote.

## Validação executada pelo Fixer

- `npm test` — **29/29 passou**.
- `npm run build` — **passou**, Vite transformou 1.622 módulos.
- `git diff --check` — **passou**, sem erros de whitespace. O Git mostrou somente aviso de normalização LF/CRLF no estado Noventa.

## Integração

`ServiceOrders.jsx` também foi alterado pela branch do fluxo operacional da OS. A alteração T7 aqui se limita a importar/montar o painel de evidências por item e passar `orderId`; o conflito de integração entre branches deve ser reconciliado pelo root após as revisões.

## Estado

T7 permanece em `review` até o veredito T8 ser gravado no Noventa; após este PASS, o Planner pode marcar T7 como concluída.
