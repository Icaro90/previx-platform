# Plano — Identidade visual abrangente

## Decisão humana registrada
- Ícone: trocar a chama por um escudo.
- Subtítulo: “Gestão de equipamentos de segurança”.

## Estratégia de implementação
1. Preservar a marca principal **Previx**.
2. Atualizar o símbolo e subtítulo em login e aplicação com consistência visual.
3. Ajustar o título e a descrição HTML para refletir o texto aprovado.
4. Preservar identificadores técnicos e o issuer JWT.
5. Fixer valida independentemente a implementação antes de concluir.

## Resultado do Builder T4
- `frontend/src/app/App.jsx` e `frontend/src/themes/auth/Login.jsx` usam o ícone `Shield` do lucide-react e exibem `GESTÃO DE EQUIPAMENTOS DE SEGURANÇA`.
- `frontend/index.html` usa o mesmo posicionamento no título e na descrição da página.
- Preservada a marca principal Previx.
- Build do frontend pendente/registrado no relatório de implementação; revisão independente pelo Fixer T5 permanece necessária.

## Dependências e ownership
- T4 Builder depende do checkpoint Designer T2 e da decisão do usuário T3.
- T4 possui somente `frontend/src/app/App.jsx`, `frontend/src/themes/auth/Login.jsx` e `frontend/index.html`.
- T5 Fixer revisa T4 e recebe os mesmos arquivos como escopo de validação.
- Não iniciar T4 enquanto T2 ou T3 não estiverem concluídas.
