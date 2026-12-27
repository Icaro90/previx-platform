# T4 — Implementação backend de evidências

## Entrega

- Criado subpacote Java `com.example.icaro.demo.test.extinguisher.evidence`, sem editar domínio/entidades, repositórios ou controladores compartilhados de OS.
- Criada a tabela `service_order_item_evidence` na migração V9, com FK para `service_order_items`, metadados de autor, instante UTC, descrição, tipo, tamanho, nome sanitizado e chave opaca.
- Criadas portas separadas para catálogo, binário, readiness e resolução do tenant pelo item/OS.
- Criado adapter JPA para metadados e adapter somente de leitura para conferir item → OS → cliente, reutilizando o repositório comum sem modificá-lo.
- Criadas rotas autenticadas de capability, listagem, upload e download em `/api/service-orders/{orderId}/items/{itemId}/evidences...`.
- O adapter de storage padrão permanece não configurado. Capability retorna `uploadAvailable=false`; listagem/upload/download falham fechados com HTTP 503 e `EVIDENCE_STORAGE_UNAVAILABLE`. Nenhum fallback usa H2 ou filesystem.
- Quando um adapter persistente for configurado, o caso de uso limita o conteúdo pelo valor `app.evidence.max-file-size-bytes` (default 10 MiB), identifica PDF/JPEG/PNG pelos bytes e não confia no MIME enviado. Não há expiração automática nem endpoint de remoção.

## Autorização e integridade

- Cada operação resolve o item dentro da OS da rota e compara o cliente dessa OS ao tenant autenticado. IDs de rota não concedem acesso; IDs de outro tenant retornam 404. ADMIN segue o escopo global já usado pelo projeto.
- Metadados não incluem a chave opaca de storage na resposta. Download exige autorização novamente e só lê binário pelo adapter após readiness.
- Upload não altera outcome, status ou datas de resultado técnico do item.

## Validação observada

- `backend/gradlew.bat compileJava` passou.
- Testes automatizados não foram executados nesta etapa.
- Não há provider persistente configurado, então o caminho real de upload/download continua indisponível por decisão de produto até definição do alvo de deploy.

## Arquivos criados

- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/domain/EvidenceType.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/domain/InvalidEvidenceException.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/domain/EvidenceNotFoundException.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/domain/EvidenceStorageUnavailableException.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/domain/EvidenceMetadata.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/application/EvidenceApplicationService.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/application/port/EvidenceCatalogPort.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/application/port/EvidenceBinaryStorePort.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/application/port/EvidenceStorageReadinessPort.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/application/port/ServiceOrderItemOwnershipPort.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/adapter/persistence/ServiceOrderEvidenceJpaEntity.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/adapter/persistence/ServiceOrderEvidenceJpaRepository.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/adapter/persistence/EvidenceCatalogJpaAdapter.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/adapter/persistence/EvidenceItemOwnershipJpaAdapter.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/adapter/config/EvidenceConfiguration.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/adapter/config/EvidenceMultipartConfiguration.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/adapter/in/rest/ServiceOrderEvidenceController.java`
- `backend/src/main/java/com/example/icaro/demo/test/extinguisher/evidence/adapter/in/rest/EvidenceExceptionHandler.java`
- `backend/src/main/resources/db/migration/V9__service_order_item_evidence.sql`
