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
6. Pedir a outro integrante para revisar código, teste em dispositivo e este registro; anotar nome, data e observações. A revisão não deve ser presumida.

## Estado observado nesta sessão

| Critério | Evidência atual |
| --- | --- |
| Correções da MM-11 | `develop` limpo em `5625c78`, merge do PR #24 |
| Configuração de endereço | Implementada no botão Servidor. `ConfiguracaoServidor.java` compilou com `javac` do JDK 17 e uma verificação direta confirmou normalização de `http://10.0.2.2:8080/` e rejeição de URL com credenciais/caminho. Interface, persistência libGDX e Android ainda não executados |
| Build e testes do cliente | Wrapper tentou baixar Gradle 9.8.2 e recebeu `Permission denied: getsockopt`. Gradle local 9.8.2 em modo offline falhou ao resolver `foojay-resolver-convention:1.0.0`; tentativa temporária apenas com `core`/`desktop` falhou ao resolver libGDX 1.12.1 no cache. `settings.gradle` e `build.gradle` foram restaurados integralmente após a tentativa. Suíte e APK não validados nesta sessão |
| SDK, `adb` e emulador | `ANDROID_HOME` e `ANDROID_SDK_ROOT` ausentes; não foi encontrado SDK em `%LOCALAPPDATA%/Android/Sdk` nem `adb` no PATH. Instalação e toque em Android pendentes |
| API Android → servidor | Pendente de dispositivo/emulador; não inferida dos testes HTTP do desktop |
| Revisão de outro integrante | Pendente |
| Publicação em nuvem | Não solicitada pelo professor nesta sessão; nenhuma publicação realizada |

O servidor já documenta `MISSAOMARTE_ENDERECO`, `PORT`, `MISSAOMARTE_DADOS`, `MISSAOMARTE_JWT_SEGREDO`, `GET /api/saude`, persistência H2, Wi-Fi local e HTTPS de publicação em [DEPLOY.md](../../fase-05-servidor-ranking/servidor/DEPLOY.md). Para manter dados após reinício, `MISSAOMARTE_DADOS` deve apontar para um diretório persistente. O segredo deve ficar fora do repositório; sem segredo estável, sessões expiram ao reiniciar. Esta issue não autoriza afirmar que houve execução em celular, revisão humana ou publicação real sem as respectivas evidências.

## Repasse para Emerson: #11 e #12 (conferência em 02/12/2026)

- A [issue #11](https://github.com/paulo-edvandro/missao-marte-unifor/issues/11) permanece **aberta** no GitHub, embora seus cinco itens estejam marcados. O [PR #23](https://github.com/paulo-edvandro/missao-marte-unifor/pull/23) e o [PR #24](https://github.com/paulo-edvandro/missao-marte-unifor/pull/24) estão **mesclados**; o #24 levou as correções da `TelaConta` para `develop` no commit `5625c78`. A descrição do #24 ainda indicava revisão formal pendente, e a consulta aos reviews dos dois PRs retornou lista vazia. É preciso conferir a revisão de outro integrante, registrar a evidência e então decidir com o grupo se a #11 pode ser fechada. Não foi encontrado nesta conferência um novo defeito confirmado da #11.
- A validação visual/tátil em emulador ou aparelho, a rotação real, o teclado virtual real e a conexão Android → API foram explicitamente deixados para a [issue #12](https://github.com/paulo-edvandro/missao-marte-unifor/issues/12). O checklist da #11 usa testes headless em tamanhos simulados; isso não equivale a um teste físico.
- Na #12, a configuração da URL foi implementada **localmente** na branch `feat/mm-12-validacao-android` (`db14766`), ainda sem publicação/PR. A suíte, o build Android e a instalação não rodaram nesta sessão: a rede recusou o download do wrapper (`Permission denied: getsockopt`), o Gradle offline não resolveu plugins/libGDX e este ambiente não apresentou Android SDK nem `adb`. Por isso falta gerar e instalar o APK desta branch, testar toque/rotação/IME e executar cadastro → login → partida → histórico/ranking contra o servidor a partir do Android. A revisão de outro integrante da #12 também falta.
- Para avançar, Emerson pode registrar na #11 a revisão/limite da entrega já mesclada e, como responsável pelo APK na #12, gerar o APK **desta branch após receber as alterações**, testá-lo em aparelho/emulador com Paulo e registrar resultados reais. Corrigir código da #11 só se esses testes revelarem um defeito pertencente à #11; não atribuir automaticamente à #11 os bloqueios do ambiente desta sessão.
