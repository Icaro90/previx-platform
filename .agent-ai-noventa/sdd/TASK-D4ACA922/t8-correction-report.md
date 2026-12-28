# Relatório Builder — T8

## Correções

- CTAs de alarmes e iluminação agora navegam à carteira Equipamentos passando uma família inicial; o CTA de hidrantes/mangueiras/válvulas passa o filtro selecionado ou HYDRANT como padrão.
- App preserva a família e um identificador da solicitação de navegação. A carteira abre o modal central e o modal inicializa o seletor com essa família.
- Adicionada cobertura de mapeamento para as cinco rotas de família especializadas possíveis (alarme, iluminação, hidrante padrão, mangueira e válvula).
- Adicionado teste de integração Spring que confirma discovery dos três adapters pela porta `EquipmentFamilyExtensionPort` e executa `POST /api/equipment` seguido de `GET /api/equipment/{id}`, conferindo a persistência dos detalhes HYDRANT.

## Validação

- `frontend`: `npm test` — 38 testes passaram, 0 falharam.
- `backend`: `gradlew.bat test --tests ...EquipmentFamilyPersistenceIntegrationTest --tests ...EquipmentFamilyExtensionTest` — bloqueado antes de iniciar testes; Gradle Wrapper não conseguiu abrir `C:\Users\pilpa\.gradle\wrapper\dists\gradle-9.9.4-bin\...zip.lck` (Acesso negado).
- `git diff --check` — exit code 0, sem erros de whitespace. Git apenas informou conversão LF/CRLF para arquivos Noventa já modificados.

## Limite da evidência

O teste de integração foi adicionado mas não executou devido ao bloqueio local de acesso ao lock do Gradle. A prova de runtime Spring discovery e POST/GET persistence permanece pendente da execução do Fixer T9 em ambiente com Gradle acessível. T8 segue em review; não foi aprovada pelo Builder.
