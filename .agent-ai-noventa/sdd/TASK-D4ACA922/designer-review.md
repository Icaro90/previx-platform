# Designer review — Equipamentos

## Resultado

**Sem decisão humana necessária para a proposta atual.** Recomendo manter Equipamentos como entrada transversal de inventário e cadastro, selecionar a família antes de apresentar o formulário específico e preservar as páginas especializadas para consulta, prazos, histórico e serviços. O CTA atual, restrito a extintores, é inconsistente com o papel transversal da tela.

## Evidência técnica

- `EquipmentJpaEntity` é o registro comum (`equipment`). `ExtinguisherJpaEntity` aponta para ele por `@OneToOne`, `@MapsId` e a coluna `id`; portanto, o extintor e sua projeção comum compartilham a identidade.
- O adaptador de persistência de extintores salva/atualiza o registro `equipment` e depois a extensão `extinguishers` no mesmo ID. A validação pós migração V2 compara as contagens, IDs e clientes dos dois lados; `EquipmentSchemaMigrationTest` cobre a preservação de IDs existentes.
- Os contratos de criação continuam diferentes. `/api/extinguishers` recebe os campos de serial, tipo, capacidade, fabricante e prazos. `/api/equipment` recebe família, rótulo, localização e `details`, e chama `requireFamilyExtension`. Não existe hoje extensão `EXTINGUISHER` registrada nesse mecanismo genérico; portanto, criar extintores diretamente pelo POST genérico falharia por falta do family extension.
- As páginas especializadas usam fluxos próprios e devem continuar como superfícies operacionais. A tela central pode encaminhar para esses fluxos com a família pré-selecionada.

## Direção para Builder

1. Na carteira Equipamentos, oferecer “Novo equipamento” e escolher a família antes do formulário.
2. Para `EXTINGUISHER`, reutilizar o formulário/contrato atual de `/api/extinguishers` enquanto mantém a projeção de ID compartilhada. Para as demais famílias, usar o contrato `/api/equipment` e seus detalhes específicos.
3. Manter filtros, agrupamentos e navegação operacional por família. Não criar um segundo registro para o mesmo extintor nem migrar dados nesta mudança de interface.
4. Cobrir em validação os cadastros por família, reconsulta da carteira, detalhes operacionais e identidade compartilhada dos extintores.

## Limites e riscos

- A integração dos registros de extintor com a carteira comum está sustentada pelo mapeamento e pelas validações V2; não há necessidade de uma migração nova para esta proposta.
- A entrada central ainda precisa respeitar os dois contratos de escrita. Unificar a API ou introduzir um `EquipmentFamilyExtensionPort` de extintores é uma mudança separada, desnecessária para centralizar a entrada na UI.
- Se o objetivo for remover páginas especializadas, isso altera os fluxos de histórico, prazos e OS e exige decisão de produto à parte. A proposta atual mantém essas páginas.

## Follow-up de contrato

Revisão do inventário de adapters mostra que os arquivos `HydrantFamilyExtensionAdapter`, `FireHoseFamilyExtensionAdapter` e `ValveFamilyExtensionAdapter` existem, mas a busca não encontrou configuração/beans que os registrem como `EquipmentFamilyExtensionPort`. O registro explícito encontrado cobre detectores, sensores e painéis de alarme e iluminação de emergência. Assim, os tipos hidráulicos também não devem ser encaminhados ao POST genérico até que seus adapters sejam efetivamente registrados e cobertos por teste de integração. Além disso, `frontend/src/themes/equipment/Equipment.test.jsx` não existe; critérios dos fluxos por família precisam ser adicionados a uma suíte existente ou a um arquivo de teste novo.

**Separação de escopo recomendada:** o CTA único, seletor de família e preservação das páginas especializadas podem ser centralizados na UI. Para funcionar fim a fim, extintores podem continuar usando `/api/extinguishers`; alarmes e iluminação podem usar `/api/equipment` somente após validar beans/contratos atuais. Hidrante, mangueira e válvula precisam de uma frente de contrato/backend para registrar adapters (e cobertura de integração) antes de habilitar criação nesses tipos pela rota genérica. Não simular sucesso nem esconder a indisponibilidade desses tipos. A ausência de adapter registrado é questão técnica resolvível pela equipe; não exige decisão de produto do usuário.

Pesquisa externa não foi necessária; as evidências são do código e testes do repositório.
