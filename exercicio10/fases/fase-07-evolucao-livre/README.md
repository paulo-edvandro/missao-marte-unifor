# Missão Marte — Fase 7

Esta é a versão atual do jogo. Ela preserva a Fase 6 e acrescenta o **ritmo progressivo dos perigos**: 1 passo por turno até o turno 7, 2 passos nos turnos 8–15 e 3 passos do turno 16 em diante. `RitmoDosPerigos` define a regra, `RitmoProgressivo` a implementa, `SessaoPartida` conta os turnos, `Missao` movimenta os perigos e `TelaPartida` mostra o ritmo. Tentativas de embarque sem passageiro não contam como turno. Veja [planejamento](docs/fase-07-planejamento.md) e [implementação](docs/fase-07-melhoria.md).

## Estrutura

```text
fase-07-evolucao-livre/
├── core/      domínio, aplicação, telas libGDX, conta e integração HTTP
├── desktop/   inicializador LWJGL3
└── android/   inicializador Android e empacotamento do mesmo core
```

O domínio e a aplicação não dependem de libGDX ou Android. A API Spring Boot é um projeto independente em `../fase-05-servidor-ranking/servidor/`. As pastas das Fases 1–6 permanecem no repositório para mostrar a evolução; `ASSETS.md` registra os recursos visuais.

## Preparar e executar

Use JDK 17. O wrapper usa Gradle 9.8.2; o Android usa AGP 9.0.1, `compileSdk` e `targetSdk` 35, `minSdk` 24. Para gerar o APK, configure o Android SDK pelo `ANDROID_HOME` ou por `local.properties` **nesta pasta**. Não versione caminhos locais.

No PowerShell, execute a partir de `exercicio10/fases/fase-07-evolucao-livre/`:

```powershell
java --version
.\gradlew.bat :core:test :desktop:build --console=plain
.\gradlew.bat :desktop:run --console=plain
.\gradlew.bat :android:assembleDebug --console=plain
```

Em Linux/macOS, use `bash gradlew` com os mesmos argumentos. O APK de debug fica em `android/build/outputs/apk/debug/android-debug.apk`. Instale com `adb install -r android/build/outputs/apk/debug/android-debug.apk` depois de confirmar `adb devices`. O build testa compilação; a instalação e a interface exigem emulador ou aparelho. A [validação da Fase 6](docs/validacao-mm12.md) registra o que foi observado em emulador naquela fase.

## Controles e rede

- No desktop, escolha a dificuldade no menu com `1`, `2` ou `3` e inicie com `Enter`. Mova a nave com setas ou `WASD`; use `C`, espaço ou `Enter` para embarcar; `Q` ou `Esc` abandona. `F1` abre Conta / Ranking.
- No Android, use os botões de toque para menu, nave e conta. O botão Voltar pausa/retoma a partida ou retorna à tela anterior, conforme a tela.
- O modo convidado funciona sem servidor. Para conta, histórico e ranking online, inicie a [API da Fase 5](../fase-05-servidor-ranking/servidor/README.md). A URL inicial é `http://127.0.0.1:8080` no desktop e `http://10.0.2.2:8080` no emulador. Em **Conta / Ranking → Servidor**, escolha outro endereço; a escolha é salva no aplicativo e encerra a sessão online anterior. `MISSAOMARTE_API_URL` define apenas o padrão inicial, se não houver escolha salva. Para celular físico, veja [DEPLOY.md](../fase-05-servidor-ranking/servidor/DEPLOY.md).

## Testes e limites

Os testes de `:core:test` verificam regras, integração cliente simulada, telas e layout sem janela. `ServidorRealTest` é opt-in com `MISSAOMARTE_TEST_API`; uma execução padrão o ignora. A API tem testes próprios e um [smoke HTTP](../fase-05-servidor-ranking/servidor/README.md). O [fechamento da MM-15](../../../docs/fechamento-mm15.md) registra resultados atuais, execução em outra máquina e o que não foi verificado. O teste da interface em dispositivo físico e uma partida Android completa continuam separados da compilação e dos testes headless.


## Evolucao visual 2D - Ares-07

A fase 7 recebeu menu com paisagem marciana, terreno continuo com crateras, nave
com rotacao e interpolacao visual, sinalizadores de resgate, particulas de eventos,
botoes com destaque ao passar o mouse e um painel centrado no objetivo da missao.
As regras de pontuacao, capacidade e resgate continuam sendo as do dominio Java.

- WASD/setas: mover; Espaco/C/Enter: embarcar; **P: pausar ou retomar**.
- O painel indica quando embarcar e quando retornar a base central.
- A partida funciona como convidado, sem exigir servidor; conta e ranking online exigem a API.
- Desktop inicia em 1200x800; as telas se adaptam ao redimensionamento.

Na pasta desta fase, execute `gradlew.bat :core:test :desktop:installDist`.
O jogo fica em `desktop/build/install/desktop/bin/desktop.bat` (Java 17).
Para gerar capturas reais do framebuffer e exercitar as telas em 1200x720 e
320x640, depois do build:

```powershell
java -cp "desktop/build/install/desktop/lib/*" missaomarte.desktop.VisualSmokeLauncher "C:/temp/marte-capturas"
```

Validacao local desta evolucao: 111 testes, 110 aprovados, 1 teste opcional de API
ignorado; distribuicao desktop gerada; oito capturas de menu, partida, pausa,
resultado e conta inspecionadas. O formato retrato foi exercitado no backend
desktop, e nao equivale a teste em aparelho Android. O SDK Android nao esta
instalado neste computador; o workflow do PR realiza o build e smoke no emulador.


### Abrir pelo PowerShell

Depois de gerar a distribuicao, estando na pasta desta fase:

```powershell
& ".\desktop\build\install\desktop\bin\desktop.bat"
```

Execute o arquivo pelo caminho acima ou com dois cliques no Explorador.
Nao cole o conteudo do `.bat`/`.cmd` no PowerShell ou Git Bash: comandos como
`@echo off`, `setlocal` e `call` pertencem ao interpretador de arquivos batch.

O objetivo contextual agora mostra a distancia em celulas ao astronauta mais
proximo, ou a base quando a cabine esta cheia ou nao ha mais astronautas fora.
A distancia nao considera a movimentacao futura dos perigos e nao promete uma rota segura.


### Pausa e orientacao no mapa

O botao **PAUSAR**, P ou Esc abre as instrucoes de resgate e permite retomar.
Q tambem abre essa tela; abandonar exige tocar/clicar em **ABANDONAR MISSAO**.
Assim, um toque no painel ou uma tecla acidental nao encerra o progresso.
A mira verde destaca o astronauta mais proximo ou a base quando e hora de entregar.
No formato retrato, avisos de embarque, entrega e colisao permanecem por 2,5 segundos.

### Interface do hangar Ares

O menu usa uma ilustracao local do hangar, tipografia Rajdhani, selecao de
dificuldade com descricao e acesso direto a partida, ajuda e conta. **H** ou
**COMO JOGAR** abre as instrucoes; Esc/Voltar retorna sem iniciar a partida.
A tela de resultado compartilha a identidade visual do menu. Os recursos ficam
no pacote e nao exigem conexao.

A ilustracao `core/src/main/resources/interface/hangar.png` foi gerada com IA
para este projeto. A fonte Rajdhani SemiBold vem do Google Fonts e acompanha
a licenca SIL Open Font License em `OFL-Rajdhani.txt`. Os atlas de fonte sao
pre-gerados, sem dependencia de FreeType em tempo de execucao. Para regenera-los:

```powershell
java '-Dfile.encoding=UTF-8' desktop/tools/GerarFonte.java core/src/main/resources/interface
```

O gerador de scripts desktop usa `lib/*` no classpath do Windows para evitar
o limite de tamanho de comando em caminhos longos. A verificacao visual com
`VisualSmokeLauncher` inclui agora ajuda e menu em 640x360, alem de 1200x720 e
320x640. Capturas em retrato no desktop nao substituem teste em aparelho Android.

## Ajustes pós-banca (04/12/2026)

Quatro melhorias estruturais foram adicionadas preservando a arquitetura GRASP e o isolamento total de `dominio/`, `aplicacao/` e `ranking/` (0 imports de `com.badlogic.*` ou `android.*` e 0 `Thread.sleep`):

1. **Sprites e visual distintos por profissão (`TipoPassageiro`):**
   - `TipoPassageiro` (`ASTRONAUTA`, `ENGENHEIRO`, `PROFESSOR`) adicionado ao domínio puro, com sobrecarga retrocompatível em `Passageiro` e tripulação tipada em `FabricaMissao`.
   - `VisualMarte` define cores de alto contraste por perfil, `GeradorSprites` gera 3 texturas procedurais 64×64 distintas em `EnumMap<TipoPassageiro, Texture>` e `TelaPartida` renderiza sprites/anéis por profissão, legenda visual responsiva no HUD/pausa e `objetivoAtual()` contextualizado.
2. **Movimento autônomo dos perigos em tempo real:**
   - `SessaoPartida.atualizar(float deltaSegundos)` avança os perigos periodicamente sem depender de o jogador mover a nave, detectando colisão/derrota com a nave parada e preservando `Aviso.EMBARQUE`/`Aviso.ENTREGA` em frames sem colisão.
   - `TelaPartida.atualizarSimulacao(float delta)` aplica trava de `0,1 s` contra saltos após pausa/background, congela a simulação em `PARTIDA PAUSADA`, alinha os anéis dos perigos às posições interpoladas e aciona `FeedbackPartida.reagirAposTick()`.
3. **Disparos mirados estilo *bullet hell* na dificuldade `DIFICIL`:**
   - `Projetil` no domínio puro com mira direcional sobre a `Nave` no instante do tiro, `Dificuldade.inimigosAtiram()` ativo apenas em `DIFICIL` e gestão em `Missao` (teto de 6 projéteis, remoção imediata ao sair do mapa ou impactar, e proteção da Base `(0,0)`).
   - `SessaoPartida` dispara em *round-robin* a cada `1,4 s` (`3,2` células/s) somente em `DIFICIL`; `TelaPartida` renderiza os projéteis com halo, núcleo brilhante e rastro direcional contidos em `areaTabuleiro`.
4. **Preparação para deploy no Render.com (PostgreSQL + *cold start*):**
   - Blueprint `render.yaml` na raiz do repositório apontando para o `Dockerfile` da Fase 5 com health check em `/api/saude`.
   - Driver `org.postgresql:postgresql` adicionado em `fase-05-servidor-ranking/servidor/build.gradle` e remoção do `driver-class-name` fixo do H2 em `application.properties` (auto-detecção H2 local / PostgreSQL no Render), documentado em `DEPLOY.md`.
   - Cliente ajustado para *cold start* do plano gratuito: timeout elevado para `60000` ms em `TransporteGdx`, normalização do esquema HTTP/HTTPS para minúsculo em `ConfiguracaoServidor` e dica `https://...onrender.com` no diálogo de servidor.

### Validação registrada em 04/12/2026

- **Servidor Spring Boot (`./gradlew test`):** `BUILD SUCCESSFUL` — **69 testes** (69 aprovados, 0 falhas, 0 erros).
- **Cliente (`:core:test :desktop:build --rerun-tasks`):** `BUILD SUCCESSFUL` — **134 testes** no total (**133 aprovados**, 0 falhas, 0 erros, 1 teste opt-in ignorado em `ServidorRealTest`).
- **Android APK (`:android:assembleDebug`):** `BUILD SUCCESSFUL` — `android/build/outputs/apk/debug/android-debug.apk` gerado com **7,26 MB** (`7.608.731` bytes).
