# Especificação — Arquitetura hexagonal do backend

## Solicitação
Analisar limites e dependências entre domínio, aplicação e adaptadores do backend Previx e propor melhorias arquiteturais fundamentadas, sem alterar código de produto.

## Escopo
- Verificar dependências de framework nas camadas de domínio/aplicação.
- Avaliar localização de transações e fronteiras de entrada/saída.
- Identificar riscos de acoplamento de contrato entre casos de uso e adaptadores.
- Recomendar verificações automatizadas de regras arquiteturais proporcionais ao projeto.

## Fora de escopo
Retry, segurança, desempenho, observabilidade, organização geral de pacotes e implementação. Esses temas são analisados em execuções separadas.

## Critérios de análise
- Todo achado deve apontar evidência verificável do repositório e classificar fato, risco e recomendação.
- Não inferir escala, incidentes ou requisitos operacionais sem dados.
- Priorizar mudanças incrementais e compatíveis com a arquitetura hexagonal já definida pelo projeto.
- Nenhuma alteração de código de produto.

## Hipóteses e limites
- O relatório é uma inspeção estática da revisão atual do backend; não mede comportamento de runtime.
- Não foi executada suíte de testes nesta análise.
