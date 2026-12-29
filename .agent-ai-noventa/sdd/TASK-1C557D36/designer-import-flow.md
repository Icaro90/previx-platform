# Designer checkpoint — importação faseada

## Resultado

**O escopo de produto é suficientemente claro para implementação depois da confirmação operacional no Noventa.** Não lançar Builder antes de o usuário confirmar as decisões já dadas no chat. A confirmação operacional não substitui nem muda as decisões abaixo.

## Escopo confirmado

- Formatos iniciais: Excel `.xlsx` e CSV.
- Grupos selecionáveis: clientes, equipamentos, ordens de serviço e vendas.
- Prévia e resultado com erros por linha.
- Nenhum registro existente pode ser sobrescrito automaticamente.
- Evidências/anexos não integram o catálogo inicial.
- Tenant vem do usuário autenticado. Não aceitar `ProviderId`, customer IDs ou autorização provenientes do arquivo.

## UX e dependências

- Apresentar um passo por grupo: arquivo, detecção do formato/colunas, prévia e resultado.
- Disponibilizar templates CSV/XLSX versionados para cada grupo; aceitar arquivo próprio com mapeamento de cabeçalhos na prévia em vez de exigir que o usuário altere seus dados imediatamente.
- Mostrar a cadeia de dependências antes de importar: equipamentos, OS e vendas precisam de clientes; OS que referenciam equipamentos precisam de equipamentos.
- Permitir seleção dos grupos. Se um grupo dependente for selecionado sem o pré-requisito, oferecer a seleção do pré-requisito e explicar por quê; não importar filhos com vínculos ausentes.
- Não usar matching aproximado silencioso. Match único pode ser sugerido como candidato; duplicado, ambíguo ou inexistente deve ser marcado e resolvido explicitamente na prévia. Se não resolvido, a linha não entra.
- Mostrar totais por grupo, linhas válidas, inválidas, duplicadas e com vínculo pendente. Disponibilizar relatório de erro baixável com número da linha e motivo, sem copiar fórmulas executáveis.
- A importação em massa inicial deve ser exclusiva para ADMIN tenant-scoped; USER mantém o escopo atual de Customer. Reutilizar o contrato de autorização existente, sem novo papel.

## Contrato e segurança recomendados

1. API de preflight recebe os arquivos e grupos selecionados e deriva `ProviderId` exclusivamente do contexto autenticado.
2. Responder com `batchId` opaco, resumo por grupo/linha, erros e candidatos de vínculo. Uma segunda chamada confirma o batch; validar novamente tenant, versão e relações antes de gravar.
3. Isolar o batch ao `ProviderId` e ao criador. Uma conta de outro tenant não pode consultar, confirmar ou baixar seu preview/relatório.
4. Persistir payload estruturado da prévia com prazo de expiração; não guardar o arquivo original além do necessário. Apagar staging após confirmação/expiração. O prazo exato deve ser configurável e definido pelo Builder/Planner sem exigir decisão de produto se não alterar a experiência visível.
5. Processar cada grupo como uma unidade independente, na ordem de dependências. Linhas válidas podem ser aplicadas; erros permanecem no relatório. Uma retry não duplica linhas já aplicadas: usar chave idempotente de batch/linha e registrar o resultado por linha.
6. Nunca atualizar registros existentes durante importação. Suspeita de duplicidade bloqueia a linha até resolução explícita, ou exige que o usuário corrija o arquivo e faça nova prévia.
7. Limitar tamanho, quantidade de linhas e tempo de parsing por configuração; fazer parsing streaming quando suportado. Rejeitar arquivos vazios, tipo/mime inconsistente, fórmulas não confiáveis, arquivos corrompidos e conteúdo que exceda os limites. Não avaliar fórmula de planilha.
8. Reutilizar casos de uso/validações de domínio nas portas da arquitetura hexagonal; não gravar diretamente em repositórios JPA nem permitir que dados do arquivo definam tenant.

## Riscos e decisões técnicas

- CSV/XLSX precisa de biblioteca de parsing mantida; validar licença, limite de memória e parsing de datas/valores antes de escolher dependência.
- Cabeçalhos, tipo de equipamento e campos obrigatórios devem ser derivados dos DTOs/validações de domínio atuais; gerar templates pela mesma fonte quando possível.
- Vendas e OS têm dependências de Customer; OS ainda pode depender do equipamento. Resolver relações pela prévia e validar no commit.
- Relatórios de erro devem neutralizar fórmulas (CSV/Excel formula injection) e limitar dados pessoais expostos.
- A decisão de permitir linhas válidas em um grupo mesmo se outras falharem é recomendação de Designer, coerente com relatório por linha; cada grupo deve ser confirmado e idempotente separadamente.
- Não há decisão de produto material adicional para o fluxo proposto. Limites numéricos, TTL de staging e implementação de idempotência são defaults técnicos revisáveis por Builder/Fixer; perguntar ao usuário só se uma descoberta de código mostrar impacto perceptível no uso ou nos dados.

## Próximos passos

- T17 registra este checkpoint e fica concluída como review de design.
- Builder só pode ser lançado depois da confirmação operacional Noventa das três respostas do chat.
- Após confirmação, Planner deve abrir Builder backend/import batch e Builder frontend/import UX com dependência explícita frontend → contrato backend; Fixer independente cobre parsing, tenant, idempotência, prévia, erros e ausência de overwrite.

