# Designer review — validação de entrada e erros seguros

Data: 2026-12-26  
Execução: TASK-CF2ABB17, T2

## Parecer

**Approved with adjustments; no user decision blocks this task.** Há um gap objetivo de cascata de Bean Validation em ServiceOrderRequest.items: o record aninhado tem constraints, mas o elemento/lista não declara @Valid. O @Valid no parâmetro do controller valida o record externo, mas sem cascade não executa as constraints internas do item. Builder deve primeiro demonstrar por Validator/HTTP que entrada inválida chega ao use case; corrigir com @Valid por elemento ou property cascade e teste para ID nulo/não positivo e activity type fora do padrão.

## Bounds aprovados

- Máximo 500 itens em uma OS.
- Máximo 500 IDs em EquipmentGroupRequest e EquipmentGroupMembersRequest. 1000 foi proposto, mas 500 mantém um batch grande suficiente e reduz tamanho de consulta IN/memória sem evidência de um fluxo normal acima de 500.
- Máximo 32 chaves no mapa EquipmentRequest.details; validar chaves e values conforme schema da família. O limite de cardinalidade evita map arbitrariamente grande, sem substituir allowlists por família.
- Esses limites são por request, não quota de cadastro: são confortáveis para operações comuns do produto observado, que não oferece import/bulk workflow documentado. Se produto ganhar importação em massa, rever junto do fluxo antes de subir o limite.
- Para dinheiro/medidas, alinhar @Digits a V1 DECIMAL(19,2) (integer 19/fraction 2) para dar 400 de validação antes da persistência, sem alterar o schema.
- Não impor limite geral de body nesta tarefa: nenhum request body cap existente foi confirmado, e a fonte/servidor de deploy não foi especificada. Bounds explícitos de campos e coleções são verificáveis agora; cap geral requer medir requests válidos e o container/proxy que recebe o body.

## Erros e privacidade

- Os handlers esperados retornam mensagens curtas; ApiExceptionHandler não tem handler catch-all. Isso não comprova vazamento: Spring Boot normalmente omite stack/details, mas o projeto deve testar a resposta para exceção inesperada no profile usado pelo backend.
- Não adicione catch-all só por padrão. Primeiro testar resposta real. Se stack, SQL, datasource/secret, classe interna ou PII aparecer, adicionar resposta genérica 500 no adapter sem exception message/cause; manter diagnóstico no servidor sem payload, token ou dado pessoal de request. Se a configuração padrão já é genérica, não alterar handler desnecessariamente.
- Mensagens de validação devem identificar campo/regra sem ecoar valor enviado. Preservar status/body de erros conhecidos e validação atual salvo evidência clara de leak.

## Ownership e acceptance para T3

- T3 pode editar ApiDtos.java, ApiExceptionHandler.java e testes dedicados de DTO/REST. Não tocar security/JWT/filter/rate-limit, frontend, domínio ou persistência.
- Provar que nested items inválido é recusado antes do caso de uso; 500/501 elementos e 32/33 chaves têm comportamento exato de limite e limite+1; grupos reprovam 501 IDs.
- Preservar payloads válidos e details allowlist por família. Testar role/active contra mass assignment.
- Exercitar unknown exception no MockMvc e confirmar body não contém stack, class name, SQL, secrets, token ou PII além do necessário. Somente adicionar handler genérico se o teste mostrar vazamento.
- Fixer independente deve executar novamente e guardar XML/resultado observado. P0 e API6 têm limitação de pipe do worker Windows; se um teste não retornar, deixar validação bloqueada, não como pass.

## Referências

- OWASP ASVS 5.0: https://asvs.owasp.org/
- OWASP Input Validation Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html
- OWASP Error Handling Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Error_Handling_Cheat_Sheet.html
- Migration local V1 é a origem observável dos limites DECIMAL(19,2); não alterar schema nesta feature.

## Resultado Noventa

T2 aprovado com os ajustes acima. Sem decisão de produto necessária para os bounds propostos, dado que não há bulk import conhecido. Nenhum código alterado.
