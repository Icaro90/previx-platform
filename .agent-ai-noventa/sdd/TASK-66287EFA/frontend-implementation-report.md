# Builder report — hidrantes, mangueiras e válvulas (interface)

## Entrega

Foi criado o módulo isolado `frontend/src/themes/hydrants/HydrantFamilyPanel.jsx` e seu stylesheet. O painel cobre as famílias `HYDRANT`, `FIRE_HOSE` e `VALVE`, com lista e filtro, ficha técnica editável por família, histórico recente apresentado por item, e formulário de resultado por equipamento. O resultado diferencia `APPROVED`, `FAILED`, `NOT_TESTED` e `UNAVAILABLE`. A seleção de atividade e a próxima data são informações da prestadora; o módulo não calcula cadências ou declara conformidade legal.

## Contrato esperado pelo módulo

```ts
type Family = "HYDRANT" | "FIRE_HOSE" | "VALVE";
type EquipmentSave = {
  equipmentId?: number; // omitido na criação
  customerId: number;
  family: Family;
  displayLabel: string;
  locationDescription: string;
  details: Record<string, string>;
};
type ServiceResult = {
  equipmentId: number;
  activityType: string;
  outcome: "APPROVED" | "FAILED" | "NOT_TESTED" | "UNAVAILABLE";
  completedAt: string;
  result: string;
  nextDate: string | null;
  evidenceFiles: File[];
};
```

Props: `equipment`, `customers`, `detailsByEquipmentId`, `historyByEquipmentId`, `onSaveEquipment`, `onRecordService`, `onError` e `onSuccess`. O painel não chama APIs diretamente.

## Integração pendente

O contrato comum D9 oferece leitura do equipamento e itens de OS, mas não define operações de criação/edição de extensão não-extintor nem transporte/persistência de anexos. Por isso, os callbacks são uma fronteira explícita, sem URLs inventadas. O painel ainda não está ligado à navegação nem ao módulo compartilhado de equipamentos, para evitar edição concorrente em `App.jsx`, `Equipment.jsx` e `shared/`.

O Planner recebeu a pergunta de arquitetura Noventa `b4f884ba-4523-4e7c-8443-42a89d5b0390`, solicitando contrato de persistência e ownership da integração. Após resolução, integrar os callbacks ao adaptador comum e registrar a revisão independente do Fixer. O checkpoint comum D9 aprova `EquipmentId`, extensões por família e resultados por item; o antigo checkpoint T2 da execução de hidrantes ainda aparece como bloqueado no CLI e deve ser consolidado pelo Planner.

## Verificação

Não foi executado build nem suíte de testes nesta etapa. O Fixer deve validar o módulo e sua integração depois que o contrato da API e o ponto de composição forem aprovados.
