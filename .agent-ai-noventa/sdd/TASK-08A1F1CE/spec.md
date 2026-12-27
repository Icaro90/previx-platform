# Specification

## Solicitação original
Evidências técnicas por item

## Contexto observado
- O comprovante imprimível da OS já existe e apresenta os resultados atuais por item, sem anexos.
- `ServiceOrderItem` guarda tipo de atividade, status, resultado, texto de resultado, data de conclusão e próxima data.
- Não foi encontrado modelo para arquivos, checklist/medições ou retificação imutável.
- O contrato comum D9 foi liberado pelo closeout Fixer T22; os resultados históricos T3/T4 e a limitação da suíte Windows continuam registrados na execução D9.

## Recorte recomendado para planejamento
Adicionar evidências anexadas a um item de OS, com metadados de autor, momento, tipo e descrição. Manter evidências como registros associados ao evento técnico e sem sobrescrever o resultado do item. Primeiro corte não inclui checklist normativo nem cadência obrigatória, porque a região/UF, o nível de manutenção e as normas vigentes aplicáveis não foram definidos para esta prestadora.

Tipos genéricos candidatos: foto e documento PDF. O Designer deve validar armazenamento privado, autorização por tenant, limites de arquivo, acesso autenticado, retenção e estratégia de migração. A aplicação deve fornecer somente dados que já são capturados; não afirmar conformidade regulatória.

## Decisão humana registrada (T2)
- Storage permanece sem configuração até a infraestrutura de deploy ser definida.
- A aplicação deve manter o botão/fluxo de anexar bloqueado até haver storage persistente configurado e validado; não usar H2 nem diretório público como fallback.
- Quando a implantação for definida: volume privado persistente (A) para single-host; storage S3-compatible (B) para deploy distribuído.
- Retenção: sem expiração automática no MVP. Não apagar automaticamente. A regra e os limites operacionais de exclusão manual precisam ser explicitados pelo Designer; não presumir um endpoint de remoção nesta entrega.

## Dependências e limites
- A dependência de contrato comum D9 está satisfeita pelo closeout T22. O checkpoint de arquitetura pós-decisão T3 foi concluído pelo Designer; Builder T4 está `ready`, aguardando liberação do Planner.
- Reutilizar a ligação por item de OS para manter o contexto técnico. Não associar um arquivo apenas ao cliente ou à OS quando ele documentar um equipamento específico.
- O comprovante atual continua apresentando os dados existentes; incluir download/links de anexos só após contrato e autorização aprovados.
- Sem exclusão/retificação de evidência nesta primeira entrega; definir fluxo de correção com histórico antes de introduzi-lo.

## Dúvidas e hipóteses
1. Quais níveis/serviços da prestadora devem aceitar anexos no primeiro corte? Recomendação: todos os itens de OS existentes, com metadados genéricos, sem checklist técnico específico por família. Isso evita regras por serviço/nível, mas não elimina a integração com OS: a evidência precisa estar vinculada ao item e herdar sua autorização/tenant.
2. Tipos permitidos no MVP? Recomendação inicial: PDF e imagem (JPEG/PNG), com limite configurável definido depois da decisão de storage e capacidade de deploy.
3. Storage e retenção foram decididos em T2 conforme acima. Continua pendente apenas a infraestrutura de deploy concreta e, em consequência, qual adapter A/B será configurado.

## Escopo independente confirmado
Não há uma entrega de feature totalmente independente da integração com OS: upload, listagem, autorização e download precisam referenciar um item de OS, portanto o contrato de integração permanece necessário. O Designer deve fechar o contrato pós-decisão, incluindo storage não configurado, readiness/validação do storage e UI bloqueada enquanto indisponível. O recorte pode permanecer genérico para todos os itens existentes, sem regras por nível/serviço. O limite configurável de arquivo deve ser definido pelo Designer considerando infraestrutura, antes de Builder.

## Critérios de aceite (após desbloqueio)
1. Evidência associada a um item de OS e exibida somente a usuários autorizados do tenant da OS (ADMIN global conforme contrato existente).
2. Upload/listagem/download autenticados somente quando storage persistente estiver configurado e readiness estiver positiva; nenhum arquivo privado servido por URL pública permanente.
3. Conteúdo PDF/JPEG/PNG e tamanho máximo configurável (default 10 MiB) validados no servidor; storage indisponível/desconfigurado falha fechado com HTTP 503 e código `EVIDENCE_STORAGE_UNAVAILABLE`; falhas deixam OS e resultado técnico íntegros.
4. Evidências não alteram outcome/status nem implicam aprovação/conformidade.
5. Registro e consulta usam o contrato comum aprovado e têm cobertura de autorização e integração pelo Fixer.
