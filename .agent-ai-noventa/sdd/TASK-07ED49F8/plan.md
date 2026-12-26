# Plan

## Estado
Plano v1 para a branch feature/update-noventa.

Na revisão v2, o Designer identificou que o pacote oficial distribui protocolo e guia em `templates/noventa`. A CLI local deve aceitar esse formato e o formato direto. Preservar configuração e contexto do projeto quando ausentes na distribuição.

Na revisão v3, o Fixer reproduziu o bloqueio de T4 com T3 em revisão. Adaptar a validação para aceitar a entrega vinculada em `review` e concluir essa entrega após aprovação. Preservar o modo e as datas das execuções anteriores com tarefas sincronizadas. Registrar o resultado na própria execução.

## Estratégia
Conferir a distribuição com o Designer. Sincronizar o pacote e os arquivos gerenciados compatíveis, preservando configurações locais. Exigir revisão independente do Fixer com compilação, testes da CLI e comparação dos arquivos antes do PR para main.
