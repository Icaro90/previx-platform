# T12 — Correção da revisão backend

## Alterações

- Adicionada cobertura automatizada em `EvidenceApplicationServiceTest` para ocultação de item de outro tenant (404), storage não pronto (503 e código estável), identificação de PDF/JPEG/PNG, limite de tamanho, e fluxo autorizado de upload/lista/download com catálogo e storage em memória.
- Nomes de arquivo agora removem diretórios e controles e recebem extensão canônica derivada do conteúdo detectado (`.pdf`, `.jpg`, `.png`), sem confiar na extensão/MIME enviados pelo cliente.
- O controlador retorna erro 413 `EVIDENCE_TOO_LARGE` quando o limite multipart é ultrapassado.

## Validação

- Comando: `backend/gradlew.bat -x buildFrontend test --tests com.example.icaro.demo.test.extinguisher.evidence.application.EvidenceApplicationServiceTest`
- Resultado: **BUILD SUCCESSFUL; 4 testes focados passaram**.
- O teste inicial de tenant falhou por uma expectativa incorreta da fixture (a readiness do caso era verdadeira); a asserção foi corrigida para verificar que nenhum metadado foi criado e o teste focado passou na execução seguinte.

## Estado

T12 permanece em `review` para revalidação independente por T13. Nenhum commit/push foi feito.
