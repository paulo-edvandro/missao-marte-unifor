## O que entrega

- Atualiza README raiz e guias das Fases 1, 5 e 7, com comandos, API e configuração atuais.
- Corrige a contagem de turnos ao tentar embarcar sem passageiro e cobre o caso em teste.
- Ajusta o timeout do smoke HTTP da API para 180 s configuráveis.
- Inclui relatório final em Markdown e PDF de 2 páginas, roteiro de demonstração e matriz de evidências/retrospectiva.
- Adiciona CI Ubuntu para testes/builds do cliente e servidor, APK e instalação/navegação em emulador Android.

## Verificações

- Fase 7 no Windows/JDK 17: `:core:test :desktop:build` passou; 107 testes, 0 falhas, 1 ignorado opt-in.
- Servidor no Windows/JDK 17: `clean build` passou; 69 testes, 0 falhas. `scripts/smoke.ps1` passou, inclusive persistência após reinício.
- [CI Ubuntu #47041129263](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/47041129263): testes/builds da Fase 7 e da API, APK, instalação, abertura e navegação por toque no emulador passaram. Capturas do menu e da tela de conta/resultados incluídas em `docs/evidencias-mm15/`.
- PDF renderizado e conferido em 2 páginas.

## Fechamento

O Project mostra #1–#14 em Concluído; a automação fechou essas issues. A #15 permanece aberta e em andamento até a apresentação da equipe e o envio ao AVA serem confirmados. Revisão formal por outro integrante foi dispensada no processo informado por Paulo; a equipe faz o merge para `develop`.

Relacionado à #15. Este PR entrega a parte técnica e documental da issue; a apresentação e o envio ao AVA ainda precisam de confirmação antes de fechar a issue.
