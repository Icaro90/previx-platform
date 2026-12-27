# Designer checkpoint pós-decisão — Evidências técnicas por item

## Resultado

**Ajustes de arquitetura definidos; Builders podem iniciar somente nos limites e contratos abaixo.** A decisão humana mantém o storage desconfigurado até o destino de deploy ser definido. O fluxo de upload permanece indisponível até um adapter persistente ser configurado e sua prontidão validada. Não há pergunta adicional necessária neste checkpoint.

## Decisão humana aplicada

- Evidências ficam associadas ao item da OS e herdam o escopo/tenant da OS.
- O upload fica bloqueado até storage persistente estar configurado e validado. Não usar H2, filesystem temporário ou diretório público como fallback.
- O adapter futuro será um volume privado persistente para deploy single-host ou storage S3-compatible para deploy distribuído. O alvo concreto não foi escolhido ainda.
- Não há expiração automática no MVP.
- A UI e API não oferecem remoção/retificação neste MVP. Não permitir remoção direta no bucket/volume como procedimento de rotina, pois isso deixaria metadados divergentes. A política de exclusão manual e o procedimento de operação devem ser definidos antes de habilitar storage em produção.

## Arquitetura e contrato

1. Manter o domínio de OS independente de Spring/JPA. Criar uma porta de aplicação para persistir/ler binários privados e outra consulta de prontidão. Adapters concretos são selecionados por configuração; ausência de adapter significa `NOT_CONFIGURED`, nunca um fallback local.
2. Associar metadados a `ServiceOrderItem`: autor autenticado, instante UTC do servidor, descrição opcional, tipo validado, tamanho, nome original sanitizado e chave opaca gerada pelo servidor. A chave do storage não deriva do nome enviado pelo cliente.
3. Expor listagem e upload autenticados por item, por exemplo `GET/POST /api/service-orders/{orderId}/items/{itemId}/evidence`. Não emitir URL pública permanente ou URL pré-assinada sem autorização equivalente. Resolver item, OS e tenant em todas as operações; não confiar em IDs de tenant enviados pelo cliente. Para outro tenant, manter o comportamento de ocultação já usado pela API.
4. Incluir no DTO de leitura do item um estado de capacidade (`evidenceUploadAvailable`) calculado no backend. A UI mantém o botão de anexar desabilitado e mostra “Armazenamento de anexos ainda não configurado” quando falso. A API também falha fechada para chamadas diretas, com resposta estável `503` e código `EVIDENCE_STORAGE_UNAVAILABLE` enquanto o adapter não estiver pronto.
5. Aceitar PDF, JPEG e PNG. Validar conteúdo real no servidor, além de tamanho; não confiar em MIME/extensão do cliente. Tornar o limite configurável via ambiente, com default de 10 MiB. Normalizar nome e descrição; não inserir HTML nem expor caminhos físicos.
6. Toda escrita de binário deve completar antes de publicar metadados acessíveis. Falhas de storage não alteram resultado técnico, estado, datas ou histórico da OS/item. Downloads são lidos pelo adapter apenas depois de autenticação e autorização.
7. A habilitação do botão exige configuração persistente válida e health/readiness positivo do adapter. O estado de prontidão não deve expor credenciais, bucket, caminho físico ou detalhes internos ao usuário.

## UX e limites

- Mostrar evidências dentro do item correspondente, sem atribuí-las apenas à OS ou cliente.
- Desabilitado: botão e texto explicam a indisponibilidade sem sugerir que o arquivo foi salvo.
- Habilitado: permitir anexar e listar; erros de validação identificam formato/tamanho permitido. Indisponibilidade posterior do storage apresenta erro e mantém o resultado técnico intacto.
- Não adicionar exclusão, substituição, checklist normativo ou inferência de aprovação/conformidade.
- Retenção indefinida no MVP implica crescimento de storage. Antes do rollout de produção, o Planner/owner deve definir procedimento e autoridade de exclusão manual; até lá, não habilitar storage real em produção.

## Ownership para Builders e Fixers

- **Backend Builder:** somente `backend/` (migração, domínio/aplicação/porta, REST, adapter/configuração e testes). Não alterar frontend. O adapter provider-specific deve continuar ausente/desabilitado até existir configuração de deploy; cobrir estado `NOT_CONFIGURED`.
- **Frontend Builder:** dono de `frontend/src/themes/service-orders/` e testes do tema. O client compartilhado atual `frontend/src/shared/api/client.js` sempre acrescenta JSON `Content-Type` quando há body e sempre consome `response.text()`, então não pode transportar upload multipart nem download binário diretamente.
- Para evitar duplicar token/session/401 logic ou expor credenciais, o Builder frontend pode fazer uma alteração pequena e aditiva em `frontend/src/shared/api/client.js` e seus testes: adicionar métodos autenticados `apiFormData(path, formData, options?)` (não definir `Content-Type`, deixar o browser gerar boundary; não passar por JSON parser) e `apiBlob(path, options?)` (retornar Blob/nome de arquivo validado a partir de headers seguros). Ambos devem reutilizar token, versionamento de sessão e tratamento 401 existentes. Não alterar comportamento de `api()`.
- O Builder frontend continua dono exclusivo do tema service-orders, seu módulo de integração específico e testes; a alteração no client compartilhado é a exceção explícita e limitada a esses dois helpers e cobertura. O Backend Builder mantém ownership exclusivo de `backend/`. Não deve haver outras mudanças compartilhadas.
- **Fixers independentes:** Backend verifica tenant/IDOR, conteúdo, limite, falhas e integridade do domínio; Frontend verifica estado desabilitado, mensagem, associação visual ao item e erros. Cada Builder permanece `review` até aprovação do Fixer correspondente.

## Evidências e riscos observados

- `ServiceOrderItem` já é a unidade de resultado técnico e possui ID persistido, adequada para associação das evidências.
- O backend usa H2 local para desenvolvimento e não contém adapter de arquivos persistentes ou infraestrutura de deploy. Isso confirma que readiness deve começar falsa/desconfigurada.
- O contrato D9 foi liberado pelo closeout Fixer T22. Os resultados históricos T3/T4 e a suíte integral inconclusiva por indisponibilidade de `javatool` permanecem como contexto, sem bloquear este checkpoint.
- Risco residual: com retenção indefinida, política de exclusão, backup e capacidade operacional precisam existir antes de storage real em produção.

## Pesquisa

Pesquisa externa não é necessária para este checkpoint: a seleção do provider depende do destino de deploy ainda não definido, e os critérios de autorização/privacidade são resolvidos pelo contrato local do projeto. Nenhuma conformidade normativa é inferida.

## Gate

T3 Designer aprovado. T4 backend e T5 frontend podem começar em branches dedicadas baseadas na `main` atual, respeitando a separação de arquivos acima. Upload não poderá ser habilitado nem tratado como funcional até um adapter persistente aprovado/configurado e validado.
