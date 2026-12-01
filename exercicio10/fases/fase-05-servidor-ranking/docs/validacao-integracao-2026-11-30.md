# Integração MM-09 — registro de 30/11/2026

## Origem e limites

Issues #7, #8 e #9 consultadas no GitHub em 30/11/2026, abertas. Branch local inicial `develop` em `8f1e78c`, limpa. `origin/develop` em `e6c1072` continha somente o primeiro estado libGDX. PR #18 havia sido incorporado antes dos PRs #19/#20 nas branches intermediárias; a Fase 4 completa estava em `6c09e69`, de EmsRibeiro. Servidor em `b607e68`, já no histórico dessa base.

Criada `feat/mm-09-integracao-api` a partir de `5ea0374` (`origin/feat/mm-04-fase-03-libgdx`), que contém os dois trabalhos. Nenhum merge novo foi feito. A branch não acompanha a branch do colega como upstream. A Fase 4 foi copiada dos arquivos versionados da equipe para `cliente/`; fases anteriores foram preservadas. Código novo de integração preparado por Paulo com auxílio de IA. Isso não constitui revisão por colega.

## Evidências por critério

| Issue / critério | Arquivos/evidências | Situação |
| --- | --- | --- |
| #7 Java 17, Boot independente, JPA/H2 | `servidor/build.gradle`, `ServidorApplication`, propriedades e 69 testes reexecutados | atendido nos testes; servidor sem alteração |
| #7 cadastro/login, validação/DTO/erros | `usuario/`, `auth/`, `erro/`, `CadastroTest`, `AutenticacaoTest` | atendido e revalidado |
| #7 hash/token/segredos | `SegurancaConfig`, serviços e testes; cliente não registra credenciais | atendido nos cenários automatizados |
| #7 documentação + revisão | documentação existente e este registro | documentos disponíveis; revisão humana pendente |
| #8 dono/persistência/histórico | `PartidaService`, `PartidasTest` (32 casos) | revalidado; persistência por reinício é evidência histórica do smoke anterior, não repetida aqui |
| #8 Top 10/melhor partida/desempates | `PartidaRepository`, `RankingTest` (5 casos) | revalidado |
| #8 regras/antifraude | servidor independente; contrato preservado | atendido; pontuação declarada sem antifraude |
| #8 documentação + revisão | contrato e matriz anteriores, este registro | revisão humana pendente |
| #9 cadastro/login/histórico/ranking no cliente | `TelaConta`, `ContaOnline`, `ApiHttp`, testes | implementado; visual completo pendente |
| #9 envio com token sem bloquear UI | `TransporteGdx`, porta com futuros, executor em `MissaoMarteGame`, `ContaOnlineTest` | verificado por testes; desempenho visual não medido |
| #9 convidado/ranking local | `ContaOnline`, `RankingArquivo`, tela `O`, testes | verificado sem janela; visual pendente |
| #9 falhas/respostas inválidas | `ApiHttpTest`, `ContaOnlineTest`, `TransporteGdxTest` | cenários simulados; erros não alteram a partida |
| #9 adaptador simulado/domínio sem servidor | testes em `online/`, testes herdados de domínio/aplicação | suíte independente do servidor |
| #9 documentação/revisão | README do cliente e registro atual | documentação preparada; revisão de outro integrante pendente |

## Verificações e limitações

Os resultados abaixo foram observados nesta execução. Registros intermediários foram preservados para explicar correções e limitações.

- Terminal configurado explicitamente com Temurin **17.0.21**, `JAVA_HOME` e `Path`; `java --version` conferido. Wrapper 9.8.2 da equipe.
- A primeira tentativa Gradle no sandbox falhou em download com `Permission denied: getsockopt`. Reexecução com acesso ao cache/dependências autorizado passou.
- `gradlew.bat :core:test :desktop:classes --console=plain`: sucesso inicial, 1m49s. Não é a verificação final após todos os testes novos.
- `gradlew.bat build :desktop:installDist --rerun-tasks --console=plain`: sucesso em 41s; XML confirmou **67 aprovados, 1 pulado** (teste real opt-in). Houve ajustes posteriores de alinhamento visual e fixture headless.
- Servidor: `gradlew.bat test assemble --rerun-tasks --console=plain`: sucesso em 3m53s, **69 testes**, sem falhas/erros. Servidor não foi reescrito.
- Primeira integração real: falhou no fixture por `Gdx.app` nulo ao configurar redirects; nenhum cadastro enviado. Corrigido com inicialização de `HeadlessApplication` real, sem janela/áudio.
- Segunda tentativa: servidor não subiu em 60 s; script encerrou o processo próprio. Espera de inicialização aumentada para 180 s devido à lentidão observada, sem mudar timeout HTTP de 8 s nem asserções.
- Inspeção visual: processo desktop foi iniciado, mas a skill computer-use retornou timeout em `list_apps` duas vezes; recuperação/reset também expirou. Log OpenAL registrou `WaitForSingleObjectEx error: 0x102`. Não há evidência de navegação visual nem ponta a ponta pela janela. Os PIDs iniciais do teste e do desktop já não estavam ativos na conferência posterior.

- Terceira tentativa real: cadastro atingiu o timeout de 8 s e libGDX retornou status `-1`. O cliente passou a classificar esse retorno como falha de rede, com teste específico. Não foi aumentado o timeout HTTP.
- Execução real final: `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verificar-integracao.ps1` passou. O script passou a compilar antes de iniciar o servidor, e executa `:core:cleanTest :core:test --tests missaomarte.online.ServidorRealTest --console=plain --max-workers=2`. Compilação: 10 s; teste: 9 s; XML: **1 teste, zero falhas/erros/ignorados**, execução em 2,927 s. Confirmados cadastro, login, vitória do domínio (28 pontos), envio via transporte libGDX, histórico e ranking. Isso é integração HTTP real sem janela, não um teste visual ponta a ponta.
- Servidor temporário final encerrado pelo script; logs em `%TEMP%/marte-integracao-3c5012fcf2974a19b78aaddb1e7cd6d2`. Sem alteração dos dados de desenvolvimento.
- Revisão por hash: **zero diferenças** nos arquivos originais de `dominio/`, `aplicacao/` e `ranking/` entre Fase 4 e cliente Fase 5. Os arquivos novos `aplicacao/online` não importam HTTP nem libGDX. `anterior/` limpo; nenhum diff nas fases 1–4 ou no servidor.
- `.gitignore`: `ranking-local.txt` e saídas de build ignorados; Wrapper completo e `.env.example` permitidos. Testes que usam telas têm diretório de trabalho isolado em `core/build/ambiente-testes`, evitando gravar ranking nos dados do jogo.

- Build final apos revisao: `gradlew.bat build :desktop:installDist --rerun-tasks --console=plain --max-workers=2` passou em **21 s**, com **69 testes aprovados**, **1 teste real opt-in pulado**, **0 falhas/erros**. O teste real aprovado esta registrado separadamente acima. Gradle avisou sobre APIs depreciadas para Gradle 10; nao houve erro no Gradle 9.8.2 usado.

## Roteiro humano que falta

1. Com servidor ligado, cadastrar conta fictícia, testar erro de validação/login, entrar e consultar histórico/ranking vazio.
2. Jogar vitória e derrota reais; observar a interface responsiva, confirmar uma única linha nova no histórico por partida. Abandonar e confirmar ausência de envio.
3. Sair da conta, jogar como convidado, conferir ranking local. Desligar servidor, repetir consultas e confirmar erro/retry sem encerrar jogo.
4. Conferir legibilidade, foco, teclado, redimensionamento e feedback de carregamento. Validar sessão expirada no cliente.
5. Outro integrante revisar o diff e registrar sua revisão. IA não substitui isso.

Publicação futura: primeiro conferir a incorporação da Fase 4 em `develop`, atualizar a branch de integração preservando o histórico, publicar a branch e abrir PR para `develop`; após revisão da equipe, seguir o fluxo combinado até `main`. Nada foi publicado/mesclado nesta execução. Nenhuma issue foi fechada ou marcada como revisada.
Commit de implementacao: `548a603`. `git diff --cached --check` aprovado apos remover linhas vazias extras no fim de dois arquivos Gradle da copia. Wrapper Unix registrado como executavel (100755), com LF. Os commits desta etapa sao locais; publicacao depende de autorizacao posterior.
