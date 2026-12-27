# Plano — Arquitetura hexagonal do backend

## Método
1. Ler as regras do repositório e mapear pacotes/camadas do backend.
2. Conferir imports, anotações de framework e limites transacionais em pontos representativos.
3. Separar violações verificadas de oportunidades de evolução, com impacto e confiança.
4. Solicitar checkpoint do Designer sobre os achados e recomendações.
5. Consolidar evidência, referências e próximos passos sem implementar mudanças.

## Ordem de prioridade
1. Reduzir dependências de Spring na camada de aplicação e clarificar transações por caso de uso.
2. Adicionar uma verificação automatizada de limites de dependência para impedir regressões.
3. Deixar a fronteira REST/DTO semântica e transacionalmente explícita.

## Referências técnicas a avaliar
- Spring Modulith — verificação de módulos: https://docs.spring.io/spring-modulith/reference/verification.html
- Documentação do Spring Framework sobre transações declarativas: https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html

As referências são apoio para os mecanismos recomendados; não determinam que o projeto deva adotar Spring Modulith.

## Validação
Revisão estática dos fontes e confirmação independente pelo Designer. Não executar testes ou benchmarks nesta tarefa de análise.
