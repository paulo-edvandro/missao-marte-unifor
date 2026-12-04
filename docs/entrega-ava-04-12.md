# Entrega final - 04/12/2026

A branch `main` integra o conteúdo de `develop` em `7737147`, preservando o histórico. As árvores de código de `7737147` e `e53b659` são idênticas; este último é o commit validado pelo [CI 47276840171](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/47276840171).

## Arquivos e links para o AVA

- Repositório: https://github.com/paulo-edvandro/missao-marte-unifor
- Project: https://github.com/users/paulo-edvandro/projects/4
- [Relatório PDF de quatro páginas](../output/pdf/relatorio-final.pdf) ou [Markdown](relatorio-final.md).
- [Downloads desktop e Android](https://github.com/paulo-edvandro/missao-marte-unifor/releases/tag/entrega-2026-12-04).

O Project estava **privado** na consulta de 04/12. O proprietário precisa garantir acesso ao professor ou definir sua visibilidade pública. A issue #15 continuava aberta. A preparação técnica não comprova envio ao AVA nem apresentação; esses atos devem ser registrados após ocorrerem. O prazo do enunciado já venceu, portanto o recebimento tardio depende da orientação do professor.

## Versão atual e evidências

O CI citado concluiu testes/build desktop e Android, testes/build da API, instalação e abertura no emulador API 35. O APK publicado vem desse CI. Testes headless, abertura em emulador e integração real são evidências distintas. Não há nesta preparação comprovação de partida Android completa, aparelho físico ou publicação em nuvem.

O relatório foi atualizado para incluir passageiros por profissão, movimento autônomo dos perigos, projéteis no difícil e preparação Render/PostgreSQL. O comportamento atual não é exclusivamente por turnos. Os documentos de fechamento de 03/12 permanecem como registros históricos, com suas datas e limites.

Para jogar, extraia a distribuição desktop da release e abra `bin/desktop.bat` com Java 17. Para compilar ou iniciar cliente e API, siga o README raiz e os guias das Fases 7 e 5. Conta/ranking exigem a API; modo convidado funciona sem servidor. Não há versão web jogável publicada.
