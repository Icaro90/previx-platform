# Contrato de campos de contato

## Inventário existente

Somente `Customer` possui os campos deste escopo: `document` (rótulo CNPJ), `phone`, `email`. Eles aparecem em `CustomerModal.jsx`, são campos de `CustomerInput`/`CustomerView` na API, passam pelo `MvpApplicationService` e são persistidos por `CustomerJpaEntity`. Todos são opcionais hoje e persistidos como `String`. `email` tem `@Email`; CNPJ e telefone têm somente limite de tamanho.

## Contrato recomendado

- **CNPJ:** entrada e exibição com máscara `00.000.000/0000-00` para o formato numérico; aceitar também o CNPJ alfanumérico nacional em 14 posições. API/DB usam valor canônico uppercase sem pontuação. Validar comprimento/alfabeto e dígitos verificadores conforme algoritmos oficiais; no formato alfanumérico, converter cada caractere pela tabela ASCII menos 48 antes do cálculo. A máscara de edição e exibição deve permitir letras e números.
- **Telefone BR:** UI formata `(DD) NNNN-NNNN` ou `(DD) NNNNN-NNNN`; API/DB guardam apenas 10 ou 11 dígitos (DDD + 8/9 dígitos locais). Não persistir máscara. Rejeitar caracteres não telefônicos após remover formatação; permitir apenas máscara que resulte num formato BR válido.
- **E-mail:** UI valida formato e usa `type=email`; backend valida o contrato para clientes HTTP não-browser. Canonicalizar com trim e lowercase; exibir esse valor canonicalizado. Campo continua opcional.
- API continua recebendo e retornando `String` para compatibilidade do contrato JSON, mas os valores de `document`/`phone` passam a ser canônicos. Respostas não devolvem a máscara.
- Máscaras são UX, não validação de segurança/integridade. Backend/domain boundary deve validar formatos e normalizar antes de persistir, mantendo o domínio sem dependência de Spring/JPA.

## Testes e aceitação

- Frontend: edição gradual de CNPJ numérico/alfanumérico, telefone com 10/11 dígitos, e-mail válido/inválido e campos vazios; apresentação com máscaras adequadas e submissão canonicalizada.
- Backend: API cria/atualiza com valores formatados ou sem máscara e persiste/retorna canonical; recusa CNPJ/telefone/email inválidos; aceita campos vazios; testa CNPJ numérico e alfanumérico usando vetores oficiais confiáveis.
- Garantir que busca/lista e atualização preservam e exibem corretamente os valores.
- Não alterar obrigatoriedade, unicidade, país ou regras de produto fora deste contrato.

## Nota temporal de CNPJ

A Receita Federal informa a geração do primeiro CNPJ alfanumérico em 31/07/2026. O campo não deve ser tratado como numérico-only. A regra de validação deve seguir a fonte oficial vigente e usar vetores de teste autorizados. Fontes: [Receita Federal — CNPJ alfanumérico](https://www.gov.br/receitafederal/pt-br/acesso-a-informacao/acoes-e-programas/programas-e-atividades/cnpj-alfanumerico), [manual técnico oficial de DV](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/documentos-tecnicos/cnpj/manual-dv-cnpj.pdf).
