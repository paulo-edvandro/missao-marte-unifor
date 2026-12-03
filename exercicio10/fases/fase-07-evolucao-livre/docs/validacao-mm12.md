# MM-12 — validação Android e configuração do servidor

Data de trabalho: 02/12/2026. Branch: `feat/mm-12-validacao-android`, criada de `develop` em `5625c78` após a incorporação das correções da MM-11. Este registro distingue execução observada de roteiro pendente.

## Configuração disponível no cliente

Em **Conta / Ranking → Servidor**, o jogador informa a URL base da API. O campo inicia com o endereço efetivo atual. A escolha válida é salva nas preferências locais da instalação. Alterar o destino encerra a sessão online em memória e abre uma nova tela de conta; o jogador precisa entrar novamente. O ranking local permanece no mesmo arquivo. O modo convidado continua sem depender da API. O campo rejeita credenciais na URL, caminhos, consultas e fragmentos. Uma URL aceita não prova que o servidor esteja acessível; isso é verificado ao cadastrar, entrar ou consultar.

Padrão Android: `http://10.0.2.2:8080` para o emulador padrão. Em um aparelho físico na mesma rede, use `http://IP-DO-PC:8080` e inicie o servidor ouvindo em `0.0.0.0`. `127.0.0.1` no celular aponta para o próprio celular. O extra de Intent `MISSAOMARTE_API_URL` e a variável de ambiente continuam disponíveis como padrões iniciais; uma escolha salva no app tem prioridade. Para usar outro padrão, informe a nova URL no botão Servidor. HTTP é apenas para desenvolvimento em rede de confiança; para publicação, use HTTPS.

## Roteiro de validação em aparelho ou emulador

1. Confirmar JDK 17+, Android SDK com plataforma 35 e `adb`. Na pasta desta fase, executar `./gradlew.bat :core:test :desktop:build :android:assembleDebug --console=plain` no PowerShell. Registrar versão do JDK/SDK, resultado e tamanho do APK.
2. Executar `adb devices`. Se houver dispositivo autorizado, instalar com `adb install -r android/build/outputs/apk/debug/android-debug.apk`; registrar retorno e modelo/API (`adb shell getprop ro.product.model` e `adb shell getprop ro.build.version.sdk`). Não tomar um build como prova de instalação.
3. Abrir o aplicativo. Testar menu, movimento, embarque, fim de partida, formulário de conta, teclado virtual, ranking/histórico e botão Voltar com toques reais. Girar o dispositivo para retrato e paisagem durante o menu, formulário e partida; registrar cortes, sobreposições e eventuais travamentos.
4. Iniciar o servidor em outro terminal e confirmar `Invoke-RestMethod http://127.0.0.1:8080/api/saude`. No emulador, configurar `http://10.0.2.2:8080` no botão Servidor. No aparelho físico, configurar o IP local do PC e usar a mesma rede; conferir alcance de `/api/saude` no aparelho. Uma resposta de saúde comprova apenas alcance de rede.
5. Com credenciais fictícias, cadastrar, entrar, concluir uma partida, abrir histórico e ranking. Confirmar que o resultado aparece uma vez e que o app continua jogável ao desligar a API. Trocar de servidor e verificar que a conta anterior pede novo login. Registrar horário, dispositivo, resultado visível e resposta da API sem salvar senha nem token.
6. Registrar resultados, falhas e correções observados pela IA e pelo grupo. O grupo mescla o PR para `develop` após conferir a entrega; revisão formal por outro integrante não faz parte do processo atual informado por Paulo.

## Estado observado antes das execuções do CI

| Critério | Evidência atual |
| --- | --- |
| Correções da MM-11 | `develop` limpo em `5625c78`, merge do PR #24 |
| Configuração de endereço | Implementada no botão Servidor. `ConfiguracaoServidor.java` compilou com `javac` do JDK 17 e uma verificação direta confirmou normalização de `http://10.0.2.2:8080/` e rejeição de URL com credenciais/caminho. Interface, persistência libGDX e Android ainda não executados |
| Build e testes do cliente | Wrapper tentou baixar Gradle 9.8.2 e recebeu `Permission denied: getsockopt`. Gradle local 9.8.2 em modo offline falhou ao resolver `foojay-resolver-convention:1.0.0`; tentativa temporária apenas com `core`/`desktop` falhou ao resolver libGDX 1.12.1 no cache. `settings.gradle` e `build.gradle` foram restaurados integralmente após a tentativa. Suíte e APK não validados nesta sessão |
| SDK, `adb` e emulador | `ANDROID_HOME` e `ANDROID_SDK_ROOT` ausentes; não foi encontrado SDK em `%LOCALAPPDATA%/Android/Sdk` nem `adb` no PATH. Instalação e toque em Android pendentes |
| API Android → servidor | Pendente de dispositivo/emulador; não inferida dos testes HTTP do desktop |
| Processo da equipe | Paulo informou que a IA implementa, corrige e testa; o grupo mescla o PR para `develop`. Revisão formal não é pendência desta etapa |
| Publicação em nuvem | Não solicitada pelo professor nesta sessão; nenhuma publicação realizada |

O servidor já documenta `MISSAOMARTE_ENDERECO`, `PORT`, `MISSAOMARTE_DADOS`, `MISSAOMARTE_JWT_SEGREDO`, `GET /api/saude`, persistência H2, Wi-Fi local e HTTPS de publicação em [DEPLOY.md](../../fase-05-servidor-ranking/servidor/DEPLOY.md). Para manter dados após reinício, `MISSAOMARTE_DADOS` deve apontar para um diretório persistente. O segredo deve ficar fora do repositório; sem segredo estável, sessões expiram ao reiniciar. Esta issue não autoriza afirmar que houve execução em celular ou publicação real sem as respectivas evidências.

## Correção do repasse: #11 e #12 (02/12/2026)

- A [issue #11](https://github.com/paulo-edvandro/missao-marte-unifor/issues/11) permanece **aberta** no GitHub, embora seus cinco itens estejam marcados. O [PR #23](https://github.com/paulo-edvandro/missao-marte-unifor/pull/23) e o [PR #24](https://github.com/paulo-edvandro/missao-marte-unifor/pull/24) estão **mesclados**; o #24 levou as correções da `TelaConta` para `develop` no commit `5625c78`. O texto antigo dos PRs/issues mencionava revisão formal; Paulo esclareceu que a equipe não usa mais essa etapa. Não foi encontrado nesta conferência um novo defeito confirmado da #11, nem dependência técnica dela que impeça iniciar a #12.
- A validação visual/tátil em emulador ou aparelho, a rotação real, o teclado virtual real e a conexão Android → API foram explicitamente deixados para a [issue #12](https://github.com/paulo-edvandro/missao-marte-unifor/issues/12). O checklist da #11 usa testes headless em tamanhos simulados; isso não equivale a um teste físico.
- Na #12, a configuração da URL foi implementada **localmente** na branch `feat/mm-12-validacao-android` (`db14766`), ainda sem publicação/PR. A suíte, o build Android e a instalação não rodaram nesta sessão: a rede recusou o download do wrapper (`Permission denied: getsockopt`), o Gradle offline não resolveu plugins/libGDX e este ambiente não apresentou Android SDK nem `adb`. Isso é uma limitação do ambiente disponível para esta execução da IA; não demonstra erro de Paulo ou Emerson nem prova que as ferramentas estejam ausentes no computador do usuário. Falta gerar e instalar o APK desta branch, testar toque/rotação/IME e executar cadastro → login → partida → histórico/ranking contra o servidor a partir do Android.
- O próximo passo é validar a #12 em um ambiente com acesso às dependências e Android SDK/dispositivo. Emerson só precisaria voltar ao código da #11 se um teste da #12 revelasse um defeito específico de toque, layout ou ciclo de vida. Revisão formal da #11 e da #12 não é um bloqueio no processo atual.

## Continuação da #12 (02/12/2026)

- Foi acrescentado `.github/workflows/mm12-android.yml` à branch local. Quando publicado e executado pelo GitHub Actions, ele deverá rodar `:core:test`, `:desktop:build` e `:android:assembleDebug`, disponibilizar o APK de debug e tentar instalar, abrir e girar o app em um emulador API 35. A existência do workflow ainda não constitui resultado de CI, validação visual/tátil, nem integração Android → API.
- A publicação desta branch não ocorreu: `git push` não conseguiu conectar a `github.com:443`; a integração GitHub retornou HTTP 403 (`Resource not accessible by integration`) ao tentar criar os objetos Git; a sessão de navegador não ficou acessível à automação. Nenhum PR da #12 foi criado. A branch local e os commits continuam preservados.
- Para concluir os critérios pendentes, é necessário executar o workflow em um GitHub com permissão de escrita e testar o fluxo Android → servidor, incluindo formulário, toque e API. Se o CI revelar uma falha de compilação ou execução, corrigir na própria branch da #12 e repetir a validação antes de mesclar.

## Primeira execução do CI (02/12/2026)

- Paulo publicou a branch no commit `201e8ad`. A execução [MM-12 Android #46905698733](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/46905698733) concluiu `:core:test`, `:desktop:build`, `:android:assembleDebug` e o upload do artefato `mm12-debug-apk` com sucesso. O ZIP do artefato tem 2.293.692 bytes; isso confirma o APK gerado, sem comprovar instalação.
- A etapa de emulador falhou antes de executar `adb install`: o log registra que a VM Linux estava sem aceleração de hardware, tentou iniciar com `-accel off` e o Android Emulator 37.3.10 encerrou com `Software CPU emulation (-accel off) is not supported`. O job terminou com `Timeout waiting for emulator to boot`. Portanto, instalação, abertura e rotação **não foram testadas** nessa execução.
- O workflow local foi corrigido para habilitar KVM no runner Ubuntu antes de iniciar o emulador, conforme o exemplo do próprio `reactivecircus/android-emulator-runner`. A correção ainda depende de novo push e nova execução; seu sucesso não é presumido.

## Segunda execução do CI (02/12/2026)

- A execução [MM-12 Android #46909828318](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/46909828318), no commit `7fe9ba9`, terminou com sucesso. O log confirma `BUILD SUCCESSFUL`, testes de `:core`, build de `:desktop`, `:android:assembleDebug`, upload de `mm12-debug-apk` (ZIP de 2.293.693 bytes), boot do emulador API 35, `adb install` com resposta `Success` e abertura de `missaomarte.android/.AndroidLauncher`. O PID do aplicativo estava presente antes e depois do comando de rotação.
- Essa automação verifica instalação e continuidade do processo, mas ainda não comprova que a tela foi desenhada corretamente, que toques abriram as opções nem que o cliente se conectou à API. Esses pontos permanecem em validação.

## Terceira execução do CI (02/12/2026)

- A execução [MM-12 Android #46925335772](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/46925335772), no commit `390304f`, terminou com sucesso. Além do build, testes, APK e instalação, o emulador produziu capturas do menu, da tela de conta após toque e da tela após o comando de rotação.
- O toque no menu abriu **Conta e Resultados**, confirmado visualmente. Um aviso do Android sobre o modo de tela cheia cobriu parte superior das capturas. As imagens antes e depois de `settings put system user_rotation 1` são idênticas: **rotação real não foi comprovada**. A atividade pede `fullSensor`, então o próximo teste usa `adb emu rotate`, dispensa o aviso e verifica se a captura fica em paisagem.
- O diálogo **Servidor**, o teclado virtual, a persistência da URL e o caminho Android → API ainda não têm evidência nesta execução. O workflow da branch foi ajustado para capturar o diálogo e exigir uma captura em paisagem; o resultado depende de nova execução.

## Quarta execução do CI (02/12/2026)

- A execução [MM-12 Android #46927982590](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/46927982590), no commit `1c29e3c`, passou no build, testes, APK, instalação e abertura do aplicativo no emulador API 35. As capturas mostram o menu em retrato, a tela **Conta e Resultados** após o toque e o diálogo nativo **Endereço do servidor** com `http://10.0.2.2:8080`.
- O comando `adb emu rotate` realmente mudou a orientação: o log registrou captura de `640 × 320` e a imagem mostra a tela de Conta em paisagem, com os botões reorganizados em três linhas. O processo do app continuou ativo. Isso verifica as telas observadas no emulador, sem afirmar que toda a partida ou um aparelho físico foram testados.
- A interação com a API ainda não foi executada nessa rodada. O workflow foi ampliado para iniciar o servidor real com banco isolado no runner, cadastrar uma conta fictícia pelo app Android e conferir o cadastro por login HTTP no servidor. A nova rodada também captura formulário, resposta ao cadastro e ranking; sucesso não é presumido antes do resultado.

## Quinta execução do CI (02/12/2026)

- A execução [MM-12 Android #46929462167](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/46929462167), no commit `6df9c61`, terminou com sucesso. O CI compilou o cliente e o servidor real, iniciou a API com banco isolado, confirmou `/api/saude`, instalou e abriu o APK no emulador API 35.
- As capturas mostram o formulário de cadastro com teclado virtual, a mensagem **Cadastro realizado** após o envio pelo app, a conta `mm12ci` conectada e a mensagem **Ranking global - Top 10**. O login HTTP no servidor com a mesma conta retornou 200 depois do cadastro pelo Android; o banco começou vazio nesta execução. A tela continuou funcional após a rotação para `640 × 320`.
- A nova URL já aparece no diálogo e é gravada por `Preferences.flush()` no código, mas esta execução ainda não alterou o campo nem verificou a persistência em Android. O workflow foi ampliado para alterar a URL pelo diálogo e conferir o valor após reiniciar o app. Não houve teste em aparelho físico nem publicação em nuvem; o professor não exigiu publicação nesta sessão.

## Sexta execução do CI (02/12/2026)

- A execução [MM-12 Android #46931994357](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/46931994357), no commit `19dd905`, terminou com sucesso. O job `build-and-emulator-smoke` passou em todas as etapas: testes de `core`, builds desktop e Android, build e inicialização da API real, instalação e interação com o APK no emulador API 35 e upload das capturas.
- O teste abriu o diálogo **Endereço do servidor**, substituiu `http://10.0.2.2:8080` por `http://10.0.2.2:8081` e confirmou a nova URL na captura. Após tocar em **OK**, o log leu `shared_prefs/missao-marte-servidor.xml` pelo `run-as` e encontrou `<string name="endereco-api">http://10.0.2.2:8081</string>`. Depois de encerrar e abrir o processo do app, a captura do diálogo ainda mostrou `http://10.0.2.2:8081`. A captura final em paisagem mostrou a tela **Conta e Resultados** reorganizada, e o processo permaneceu ativo.
- A conexão Android → API validada na quinta execução usou o servidor real em `http://10.0.2.2:8080`. A URL `:8081` foi usada somente para verificar edição e persistência; não havia servidor nesse destino. O CI não executou uma partida completa, não verificou histórico após uma partida, nem testou aparelho físico. Não houve publicação em nuvem, pois ela não foi exigida pelo professor. Esses limites não impedem registrar os critérios efetivamente exercitados no emulador.

## Repetição do CI e ajuste do toque (02/12/2026)

- A execução [#46934493764](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/46934493764), no commit de documentação `2691242`, falhou apenas na etapa de interação do emulador. Os testes e builds passaram. A captura mostrou a URL `http://10.0.2.2:8081` digitada, mas o botão **OK** do diálogo estava mais estreito nessa rodada: o toque automatizado em `x=463` atingiu **Cancelar**. Por isso o arquivo de preferências ainda não existia quando o teste tentou lê-lo. Não foi observada falha de persistência do aplicativo nessa execução.
- O toque foi movido para o centro de **OK** (`x=415`). A execução [#46934830438](https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/46934830438), no commit `31e0a9b`, concluiu com sucesso o job completo `build-and-emulator-smoke`, incluindo instalação, interação Android, API real, confirmação da preferência e rotação. As limitações de aparelho físico e de partida completa descritas acima permanecem.
