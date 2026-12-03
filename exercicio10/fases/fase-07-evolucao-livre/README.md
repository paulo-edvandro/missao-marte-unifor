# Missão Marte — Fase 7 (evolução livre — `[MM-13]` e `[MM-14]`)

Evolução multiplataforma do cliente libGDX da Fase 5 (`../fase-05-servidor-ranking/cliente/`), adicionando o módulo `:android` e as adaptações de toque, layout responsivo e ciclo de vida móvel, mantendo o núcleo compartilhado (`:core`) e o cliente desktop (`:desktop`) integralmente preservados. As fases anteriores permanecem intactas no repositório; `ASSETS.md` conserva o crédito e a descrição dos recursos procedurais originais.

---

## Melhoria da Fase 7

O cliente desta pasta é a Fase 6 copiada, sem mudança de estrutura: `core`, `desktop` e `android`. A melhoria desta fase é o **ritmo progressivo dos perigos**, uma regra de domínio: a cada turno os inimigos se movem, e o número de passos cresce a cada 8 turnos, até o teto de 3.

- [Planejamento e escopo fechado](docs/fase-07-planejamento.md)
- [Resultado, testes e limitações](docs/fase-07-melhoria.md)

---

## Arquitetura Multi-Módulo

```text
fase-06-android/
├── core/      # Núcleo compartilhado: domínio, aplicação, ranking, telas libGDX, toque, layout e integração online
├── desktop/   # Launcher desktop (LWJGL3) preservado — "Missão Marte — Fase 6 (Desktop)"
└── android/   # Launcher Android (AndroidApplication) reutilizando :core sem duplicação de regras
```

- **Reutilização total do `:core`:** `AndroidLauncher` estende `AndroidApplication` e inicializa diretamente `MissaoMarteGame` do módulo `:core`, sem duplicar regras de negócio, telas ou comunicação HTTP.
- **Isolamento arquitetural preservado:** verificado que existem **zero imports** de `com.badlogic.*` ou `android.*` nos pacotes `missaomarte.dominio`, `missaomarte.aplicacao` (incluindo `aplicacao.online`) e `missaomarte.ranking`.
- **Separação de plugins Gradle:** o `build.gradle` raiz restringe `java-library` e `java.toolchain` (Java 17) aos módulos JVM (`:core` e `:desktop`), permitindo que `:android` aplique `com.android.application` sem conflito.
- **Bibliotecas nativas libGDX:** a tarefa `:android:copyAndroidNatives` extrai automaticamente `libgdx.so` para as 4 ABIs (`armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`) em `android/build/generated/jniLibs` (fora do controle de versão).

---

## Adaptações Móveis (`[MM-11]`)

### 1. Controles por Toque sem Duplicar Regras de Negócio
- `PainelToque<T>` e `ControleToque<T>` (no pacote `missaomarte.gdx`) traduzem coordenadas de toque/clique na tela para as mesmas ações já existentes (`Acao`, ações de menu, fim de partida e conta), sem nenhuma validação de colisão, vida, pontuação ou vitória na interface.
- Integrados via `InputMultiplexer` nas 4 telas (`TelaInicio`, `TelaPartida`, `TelaFimPartida` e `TelaConta`), com D-pad direcional (`^`, `v`, `<`, `>`) e botões `EMBARCAR` / `SAIR` na partida, preservando 100% o `ControleTeclado` no `:desktop`.
- **Formulário `LOGIN`/`CADASTRO` por toque e teclado virtual na `TelaConta`:**
  - Ações dedicadas em `AcaoConta` (`CAMPO_NOME`, `CAMPO_SENHA`, `CONFIRMAR_FORMULARIO`, `CANCELAR_FORMULARIO`) renderizadas no `PainelToque` somente no modo formulário, com destaque visual no campo focado e senha mascarada com `*`, mantendo integralmente o contrato de `ContaOnline.entrar(...)` e `ContaOnline.cadastrar(...)`.
  - Controle explícito de teclado virtual via `Gdx.input.setOnscreenKeyboardVisible(true/false)` (protegido contra `Gdx.input == null` para testes headless e consultável via `isTecladoVirtualVisivel()`), abrindo ao entrar em `LOGIN`/`CADASTRO` ou tocar nos campos e fechando ao cancelar, trocar de aba, voltar ao menu e nos ciclos de vida `pause()`, `hide()` e `dispose()`.
  - Despacho por toque (`executarAcao(AcaoConta)`) separado do teclado físico (`pressionar(int tecla)`): a flag `ignorarDigitacao` fica restrita a atalhos físicos (`L`/`C`), garantindo aceitação imediata do primeiro caractere via toque/IME sem `keyUp`, enquanto os botões da barra superior/inferior permitem alternar `LOGIN`/`CADASTRO` ou sair do formulário normalmente.

### 2. Layout Responsivo (Retrato e Paisagem)
- `android/src/main/AndroidManifest.xml` libera a rotação com `android:screenOrientation="fullSensor"` e `android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize"`, delegando rotações ao `resize(width, height)` do libGDX sem destruir a partida.
- Em `TelaPartida` (`LayoutPartida`):
  - **Paisagem (`width >= height`):** tabuleiro à esquerda e HUD + controles de toque à direita.
  - **Retrato (`height > width`):** HUD compacto no topo, tabuleiro centralizado no meio e controles de toque na parte inferior.
- `TelaInicio`, `TelaFimPartida` e `TelaConta` recalculam margens, projeções ortográficas e botões (quebrando em 2 linhas em telas estreitas) a cada `resize(width, height)`.
- **Lista dinâmica e rolagem local na `TelaConta`:**
  - Substituído o avanço vertical fixo pelo cálculo real de altura com quebra de linha (`MedidorTexto` usando `GlyphLayout` real do libGDX em runtime e estimador determinístico calibrado em modo headless) encapsulado em `LayoutListaConta` (`ItemListaVisivel`), compartilhando a mesma matemática entre `render()` e os testes.
  - Rolagem vertical local (`indiceTopoLista`) acionável por botões táteis (`ROLAR_CIMA` `^` e `ROLAR_BAIXO` `v` na barra inferior), arraste vertical na área da lista, roda do mouse (`scrolled`) e setas `UP`/`DOWN`, com indicador discreto (`"Exibindo X-Y de N"`) quando a lista excede a área visível — eliminando o corte do 10º registro em `800x360` e a sobreposição vertical de linhas quebradas em `360x800`, com reset automático ao trocar de aba/página e clamp seguro em `resize()`.
- Validado matematicamente em testes headless (`LayoutResponsivoTest`) nas resoluções **`360x800`** (celular retrato), **`800x360`** (celular paisagem), **`768x1024`** (tablet), **`800x600`** e **`1280x720`** (desktop), incluindo modos `MENU`, `LOGIN`, `CADASTRO` e lista de 10 registros de histórico, comprovando **zero cortes** e **zero sobreposição**.

### 3. Ciclo de Vida (`pause`, `resume` e Botão Voltar)
- `MissaoMarteGame` ativa `Gdx.input.setCatchKey(Input.Keys.BACK, true)` em `create()` e `resume()`, e propaga `pause()` / `resume()` para a tela ativa, mantendo `dispose()` liberando todos os recursos.
- Em `TelaPartida`, `pause()` durante uma partida em andamento marca a tela como pausada (preservando integralmente a `SessaoPartida` e bloqueando entradas de movimento), exibindo a sobreposição `PARTIDA PAUSADA` com `RETOMAR PARTIDA` e `ABANDONAR MISSAO`; `resume()` restaura o `InputMultiplexer` para retomada segura.
- Em `TelaConta`, `pause()`, `hide()` e `dispose()` encerram qualquer arraste ativo e fecham o teclado virtual (`setOnscreenKeyboardVisible(false)`).
- Botão Voltar (`Input.Keys.BACK`) consistente em todas as telas:
  - `TelaConta` e `TelaFimPartida`: retornam para `TelaInicio` (fechando o teclado virtual na `TelaConta`).
  - `TelaPartida`: alterna o estado de pausa sem encerrar a partida abruptamente.
  - `TelaInicio`: encerra o aplicativo com `Gdx.app.exit()`.

---

## Requisitos de Ambiente (Build Android)

| Componente | Versão / Requisito |
| :--- | :--- |
| **JDK** | JDK 17+ (testado com JDK 21 LTS e Gradle toolchain alvo Java 17) |
| **Gradle Wrapper** | `9.8.2` (versionado na pasta do projeto) |
| **Android Gradle Plugin (AGP)** | `9.0.1` |
| **libGDX** | `1.12.1` |
| **Android SDK** | `compileSdk = 35`, `targetSdk = 35`, `minSdk = 24`, `build-tools 36.0.0` |

### Configuração do caminho do Android SDK

Escolha uma das duas opções (nunca versione caminhos locais da sua máquina):

1. **Variável de ambiente `ANDROID_HOME`** (PowerShell):
   ```powershell
   $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
   ```
2. **Arquivo `local.properties`** na raiz de `exercicio10/fases/fase-06-android/` (já ignorado pelo `.gitignore`):
   ```properties
   sdk.dir=C\:\\Users\\<seu-usuario>\\AppData\\Local\\Android\\Sdk
   ```

---

## Comandos Oficiais

Execute a partir da pasta `exercicio10/fases/fase-06-android/`:

### Windows (PowerShell)

```powershell
# 1. Testes automatizados headless do núcleo compartilhado (:core)
.\gradlew.bat :core:test --console=plain

# 2. Build e execução do cliente desktop preservado (:desktop)
.\gradlew.bat :desktop:build --console=plain
.\gradlew.bat :desktop:run --console=plain

# 3. Geração do APK de debug (:android)
.\gradlew.bat :android:assembleDebug --console=plain
```

### Linux / macOS

```bash
# 1. Testes automatizados headless do núcleo compartilhado (:core)
./gradlew :core:test --console=plain

# 2. Build e execução do cliente desktop preservado (:desktop)
./gradlew :desktop:build --console=plain
./gradlew :desktop:run --console=plain

# 3. Geração do APK de debug (:android)
./gradlew :android:assembleDebug --console=plain
```

- **Saída do APK gerado:** `android/build/outputs/apk/debug/android-debug.apk`
- **Servidor da Fase 5 (opcional para modo online):** o jogo continua totalmente jogável offline/convidado. Caso queira testar o ranking/histórico online, inicie o servidor independente em `../fase-05-servidor-ranking/servidor/`.

---

## Configuração de Rede e Arquivos no Android

- **URL base da API:** abra **Conta / Ranking → Servidor** e informe a URL base completa, por exemplo `http://10.0.2.2:8080` no emulador ou `http://IP-DO-PC:8080` no celular na mesma rede. A escolha é salva nas preferências locais do app e prevalece sobre o extra de `Intent` (`MISSAOMARTE_API_URL`) e a variável de ambiente. Trocar o endereço encerra a sessão online atual; entre novamente no novo servidor. O botão também funciona no desktop. Se nenhuma escolha foi salva, `AndroidLauncher` usa `http://10.0.2.2:8080` ou o extra/variável; no desktop, `MissaoMarteGame` usa `http://127.0.0.1:8080` ou a variável. A URL aceita `http://` ou `https://` com host e porta opcional, sem usuário, senha, caminho, consulta ou fragmento. O manifesto inclui permissão `android.permission.INTERNET` e `android:usesCleartextTraffic="true"` para desenvolvimento local via HTTP.
- **Ranking local:** no Android, o arquivo `ranking-local.txt` é gravado no diretório privado gravável da aplicação (`getFilesDir()/ranking-local.txt`), evitando falhas de escrita na raiz do sistema de arquivos.

O roteiro e os limites de validação da issue `[MM-12]` estão em [docs/validacao-mm12.md](docs/validacao-mm12.md). A configuração do servidor, porta, saúde e persistência está em [DEPLOY.md](../fase-05-servidor-ranking/servidor/DEPLOY.md).

---

## Resultados Observados (02/12/2026)

Verificações executadas na branch `fix/mm-11-fase-06-toque-layout` com JDK 21 (toolchain Java 17), Gradle `9.8.2`, AGP `9.0.1` e Android SDK local (`platforms/android-35`, `build-tools/36.0.0`):

- **`:core:test --rerun-tasks`:** `BUILD SUCCESSFUL` — **93 testes no total**: **92 aprovados**, **1 ignorado** (`ServidorRealTest`, opt-in mediante `MISSAOMARTE_TEST_API`), **0 falhas / 0 erros** (incluindo `ControleToqueTest` [8], `LayoutResponsivoTest` [13] e `CicloDeVidaTest` [2]).
- **`:desktop:build --rerun-tasks`:** `BUILD SUCCESSFUL` — build desktop preservado sem regressões.
- **`:android:assembleDebug`:** `BUILD SUCCESSFUL` — APK de debug regerado em `android/build/outputs/apk/debug/android-debug.apk` (**2.750.536 bytes / ~2,62 MB**), com `libgdx.so` empacotado para as 4 ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`).
- **Isolamento de domínio:** confirmados **0 imports** de `com.badlogic.*` ou `android.*` em `dominio/`, `aplicacao/` e `ranking/`.

---

## Limitações Conhecidas Restantes

Com o fechamento dos ajustes da `[MM-11]`, os controles por toque (incluindo o formulário de `TelaConta` e a rolagem local do histórico/ranking), o layout responsivo retrato/paisagem e o tratamento de ciclo de vida (`pause`/`resume`/botão Voltar e teclado virtual) foram entregues e validados via testes automatizados headless. Permanecem como próximos passos/limitações:

- **Validação visual e tátil em dispositivo ou emulador Android real** — incluindo comportamento real do IME/teclado virtual Android, rotação física do aparelho e integração ponta a ponta de rede Android → servidor Spring Boot — pertence à issue **`[MM-12]`**.
- **Teste de integração real (`ServidorRealTest`)** continua opt-in (ativado mediante `MISSAOMARTE_TEST_API`) para manter a suíte `:core:test` determinística e executável offline.
