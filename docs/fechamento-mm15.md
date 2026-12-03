# MM-15 — estabilização e fechamento

Registro iniciado em **03/12/2026**, na branch `feat/mm-15-fechamento` criada do `develop` após o merge do [PR #26](https://github.com/paulo-edvandro/missao-marte-unifor/pull/26). O [enunciado do AVA](https://github.com/marcelobezerra-dotcom/T200-ProjArqSist/blob/d16cdaad47f0a5aad6a133fea2444bd91417801d/missaoMarteUnifor/projetoExtensaoFinal/ENUNCIADO_AVA.md) pede relatório de 2–4 páginas, demonstração de 10–15 minutos, links do repositório e Project e envio ao AVA. A apresentação e o envio são atos externos; só serão registrados como concluídos com evidência.

## Estado da entrega

| Critério | Evidência em 03/12/2026 | Limite |
| --- | --- | --- |
| README, fases, API e configuração | README raiz, Fases 5 e 7 atualizados; fases anteriores preservadas; contrato HTTP e `DEPLOY.md` ligados a partir da entrada principal | Guias históricos descrevem a fase da época, não a versão atual |
| Build/testes Fase 7 | Windows, JDK 17, `:core:test :desktop:build`: **BUILD SUCCESSFUL**; XML: **107 testes, 0 falhas, 0 erros, 1 ignorado** | O ignorado é `ServidorRealTest`, opt-in; testes headless não abrem janela |
| Servidor | Windows, JDK 17, `clean build`: **BUILD SUCCESSFUL**; XML: **69 testes, 0 falhas, 0 erros, 0 ignorados**. `scripts/smoke.ps1`: **SMOKE OK**, cadastro, login, partida, histórico, ranking, erro HTTP e persistência após reinício | Usa banco temporário; não testa carga nem publicação |
| Emulador e outra máquina | Workflow `.github/workflows/mm15-final.yml` criado para Ubuntu, SDK 35, build/testes e instalação/abertura em emulador | Resultado depende da execução do GitHub Actions; não inferir aprovação do arquivo YAML |
| Relatório | [Markdown](relatorio-final.md) e PDF paginado em `output/pdf/relatorio-final.pdf` | Verificar páginas e renderização antes de enviar |
| Demonstração | [Roteiro de 10–15 minutos](demonstracao.md) com jogo, API, melhoria e compatibilidade | Roteiro não prova apresentação oral |
| Projeto/Kanban | [Project #4](https://github.com/users/paulo-edvandro/projects/4) consultado via `gh project item-list`; os PRs #16–26 estão em `Concluído`, mas as issues #1–14 aparecem em `Backlog`/`Em revisão` e a #15 em `Em revisão` | As 15 issues continuam abertas; estados precisam ser conciliados com os PRs e o trabalho final |
| AVA | Texto e links podem ser preparados a partir do PR e do PDF | URL do curso e comprovação de envio/apresentação ainda não fornecidas |

## Correção de estabilização

O planejamento da Fase 7 declara que uma tentativa de embarcar sem passageiro não consome turno. `SessaoPartida.executar` incrementava antes de verificar o embarque. O incremento foi movido para o movimento ou embarque efetivo; `SessaoPartidaRitmoTest` ganhou um caso para o embarque sem passageiro. A suíte completa do cliente passou após a correção.

O primeiro smoke HTTP excedeu 60 segundos enquanto a API ainda inicializava, com Gradle concorrente. O log mostrava Spring/JPA avançando, sem erro de aplicação. O prazo do script passou a ser configurável (`StartupTimeoutSeconds`) e 180 segundos por padrão. A repetição passou por todas as rotas esperadas, confirmou histórico após reinício e terminou com `SMOKE OK`; o script encerrou seus processos e verificou ausência de senha/token nos logs.

## Limites declarados

No Windows local não há Android SDK/`adb` configurado; por isso o APK da Fase 7 não foi compilado nem aberto localmente. A MM-12 validou a Fase 6 em emulador Android e API real, com capturas, mas isso não valida automaticamente a Fase 7. Também não há evidência de celular físico, partida Android completa, instalação em máquina de colega, publicação em nuvem ou teste de carga. O servidor usa H2 em arquivo e não dispõe de antifraude/idempotência global. O upload ao AVA e a apresentação oral só poderão ser marcados como feitos quando realmente ocorrerem.

## Datas reais e retrospectiva

- 30/11/2026: integração desktop da Fase 5 documentada.
- 02/12/2026: [PR #25](https://github.com/paulo-edvandro/missao-marte-unifor/pull/25) da MM-12 mesclado após CI em emulador.
- 03/12/2026: [PR #26](https://github.com/paulo-edvandro/missao-marte-unifor/pull/26) das MM-13/MM-14 mesclado; MM-15 iniciada. A meta original de encerrar funcionalidades até 29/11 não foi atingida.

**Funcionou:** fases isoladas deixam visível a evolução; o domínio sem dependência gráfica foi testável; a API independente manteve o modo convidado; o CI da MM-12 forneceu evidência Android que faltava localmente. **A melhorar:** cada fase precisa atualizar a entrada principal quando se torna atual; documentação histórica não deve se passar por estado presente; validação de emulador e Project deve ser planejada antes da data de entrega. **Ação concreta:** manter README raiz apontando para a fase corrente e publicar o relatório junto de uma matriz de evidências datada. O processo de equipe informado por Paulo é IA implementar, corrigir e testar, com merge para `develop` feito pela equipe; revisão formal não é tratada como pendência.
