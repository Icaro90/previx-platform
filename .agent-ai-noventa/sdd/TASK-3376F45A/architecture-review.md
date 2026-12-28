# Designer checkpoint — Identidade e arquitetura do backend

**Execução:** `TASK-3376F45A`  
**Tarefa:** `T2`  
**Status do checkpoint:** aprovado com ajustes de estrutura; sem decisão humana pendente  
**Base revisada:** `spec.md`, `plan.md`, `tasks.md` e código atual em `backend/src/main/java` e `backend/src/test/java`.

## Decisões de arquitetura

1. **Identidade Java:** adotar `com.previx.platform` como pacote raiz e `PrevixPlatformApplication` como classe principal. O nome escrito pelo usuário como `previx-plataform` é uma variação da grafia já adotada no repositório (`previx-platform`), então não requer pergunta humana. Renomear `rootProject.name` e `spring.application.name` para `previx-platform`.
2. **Gradle `group`:** manter `com.example.icaro` nesta refatoração. Esse campo define coordenadas Maven do artefato, não o pacote Java; alterá-lo pode afetar consumidores e publicação sem ser necessário para trocar a base de pacotes. Não há evidência no build atual de publicação remota. Uma eventual mudança de coordenada deve ser uma decisão separada, com verificação de consumidores.
3. **Migrações Flyway:** manter `db.migration.V5__equipment_identity` e as demais migrações Java em `src/main/java/db/migration`. Elas não pertencem ao namespace da aplicação; mover ou renomear essas classes pode alterar a descoberta e o histórico Flyway.

## Mapa de camadas recomendado

| Área atual | Destino recomendado | Observação |
|---|---|---|
| `extinguisher.equipment.hydrants.{HydrantDetails,FireHoseDetails,ValveDetails}` | Mesmo contexto de família, dentro de `domain` | São records de dados/regra sem Spring/JPA. |
| `extinguisher.equipment.firealarm.FireAlarmEquipmentDetails` | `extinguisher.equipment.firealarm.domain` | Manter validações puras no domínio. |
| `extinguisher.equipment.emergencylighting.EmergencyLightingEquipmentDetails` | `extinguisher.equipment.emergencylighting.domain` | Atualmente depende de `FireAlarmEquipmentDetails.validateKeys`; remover o acoplamento entre famílias movendo essa validação genérica para um utilitário puro compartilhado do contexto `equipment.domain` ou para um helper apropriado, sem alterar chaves/validações. |
| `*DetailsJpaEntity`, `*DetailsJpaRepository` e `*FamilyExtensionAdapter` de todas as famílias | `extinguisher.equipment.<familia>.adapter.out.persistence` | O conjunto de hydrants já segue esse padrão. Aplicá-lo a firealarm e emergencylighting. |
| `FireAlarmEquipmentConfiguration` | `extinguisher.equipment.firealarm.adapter.config` ou configuração de composição equivalente | Manter montagem de beans fora de `domain` e `application`; não colocar `@Configuration` junto dos value objects. |
| `evidence.domain.*` | Permanecer em `extinguisher.evidence.domain` | Classes atuais são tipos/exceções Java puros. Confirmar que não importam Spring ou Jakarta Persistence. |
| `EvidenceApplicationService` | Permanecer em `extinguisher.evidence.application` | Caso de uso, sem anotação ou dependência de framework introduzida pela mudança. |
| `evidence.application.port.*` | `extinguisher.evidence.application.port.out.*` | Todos os quatro contratos atuais são dependências que o caso de uso chama: catálogo, armazenamento binário, prontidão de armazenamento e propriedade do item. Atualizar imports/implementações/testes juntos. |
| `evidence.adapter.persistence.*` | `extinguisher.evidence.adapter.out.persistence.*` | Entidade JPA, repositório e implementações de catálogo/propriedade são adaptadores de saída. |
| `evidence.adapter.in.rest.*` | Permanecer em `extinguisher.evidence.adapter.in.rest` | Adaptadores de entrada HTTP. |
| `evidence.adapter.config.*` | `extinguisher.evidence.adapter.config` | Montagem/configuração; não deve entrar em domínio nem aplicação. |

O contrato `EquipmentFamilyExtensionPort` é parte da aplicação principal de equipamentos e pode permanecer em `extinguisher.application.port.out`; os adaptadores por família o implementam. A reorganização não deve mover a extensão para um pacote de persistência nem adicionar framework ao domínio. O adaptador de propriedade de item de evidência atualmente usa o repositório JPA de ordem de serviço; preservar essa integração durante esta refatoração, mantendo-a exclusivamente no adaptador de saída.

## Riscos e controles para o Builder

- O pacote raiz da classe Spring deve permanecer acima de todos os componentes da aplicação (`com.previx.platform` com os módulos abaixo de `extinguisher`) para manter o component scan padrão. Verificar também entity/repository scanning, inclusive beans declarados por configuração.
- A troca da base antiga atravessa fontes principais, testes, referências qualificadas em JPQL e possivelmente arquivos de configuração/documentação. Fazer busca residual no repositório; exceções intencionais devem ser justificadas. Não alterar nomes de tabelas, colunas, conteúdo nem ordem de migrations.
- Renomear/mover a classe principal e arquivos deve ser feito como movimentação real com package declarations alinhadas, sem classes duplicadas no namespace anterior.
- `backend/src/test/resources/application.properties` usa `jdbc:h2:mem:demo-test`; atualizar para um nome de banco de teste derivado de `previx-platform` é apropriado como metadado de teste, sem alterar configuração de dados locais de execução.
- Preservar contratos HTTP e formatos de JSON de `details`; os records de família continuam os mesmos tipos de domínio após a movimentação.
- Nenhuma pesquisa externa é necessária: as decisões são sustentadas pelo código local, pelas convenções Java/Gradle e pela estrutura já existente de hydrants/evidence. A validação de comportamento fica para Builder/Fixer com build e testes.

## Resultado

O plano pode avançar para implementação após o Planner registrar este checkpoint no Noventa. Não há escolha de produto/arquitetura pendente do usuário. Ajustar `spec.md`/`plan.md` para refletir o destino `application.port.out` para portas de evidência e explicitar o helper puro compartilhado da validação de detalhes. O Builder deve executar a mudança em branch exclusiva conforme o protocolo; este checkpoint não constitui validação de build nem aprovação da implementação.
