# Missão Marte — Fase 6 (Android — `[MM-10]` e `[MM-11]`)

Evolução multiplataforma do cliente libGDX da Fase 5 (`../fase-05-servidor-ranking/cliente/`), adicionando o módulo `:android` e as adaptações de toque, layout responsivo e ciclo de vida móvel, mantendo o núcleo compartilhado (`:core`) e o cliente desktop (`:desktop`) integralmente preservados. As fases anteriores permanecem intactas no repositório; `ASSETS.md` conserva o crédito e a descrição dos recursos procedurais originais.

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

### 2. Layout Responsivo (Retrato e Paisagem)
- `android/src/main/AndroidManifest.xml` libera a rotação com `android:screenOrientation="fullSensor"` e `android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize"`, delegando rotações ao `resize(width, height)` do libGDX sem destruir a partida.
- Em `TelaPartida` (`LayoutPartida`):
  - **Paisagem (`width >= height`):** tabuleiro à esquerda e HUD + controles de toque à direita.
  - **Retrato (`height > width`):** HUD compacto no topo, tabuleiro centralizado no meio e controles de toque na parte inferior.
- `TelaInicio`, `TelaFimPartida` e `TelaConta` recalculam margens, projeções ortográficas e botões (quebrando em 2 linhas em telas estreitas) a cada `resize(width, height)`.
- Validado matematicamente em testes headless (`LayoutResponsivoTest`) nas resoluções **`360x800`** (celular retrato), **`800x360`** (celular paisagem), **`768x1024`** (tablet), **`800x600`** e **`1280x720`** (desktop), comprovando **zero cortes** e **zero sobreposição**.

### 3. Ciclo de Vida (`pause`, `resume` e Botão Voltar)
- `MissaoMarteGame` ativa `Gdx.input.setCatchKey(Input.Keys.BACK, true)` em `create()` e `resume()`, e propaga `pause()` / `resume()` para a tela ativa, mantendo `dispose()` liberando todos os recursos.
- Em `TelaPartida`, `pause()` durante uma partida em andamento marca a tela como pausada (preservando integralmente a `SessaoPartida` e bloqueando entradas de movimento), exibindo a sobreposição `PARTIDA PAUSADA` com `RETOMAR PARTIDA` e `ABANDONAR MISSAO`; `resume()` restaura o `InputMultiplexer` para retomada segura.
- Botão Voltar (`Input.Keys.BACK`) consistente em todas as telas:
  - `TelaConta` e `TelaFimPartida`: retornam para `TelaInicio`.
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

- **URL base da API:** `AndroidLauncher` configura por padrão `http://10.0.2.2:8080` (endereço padrão do host local a partir do emulador Android), permitindo sobrescrita via extra de `Intent` (`MISSAOMARTE_API_URL`) ou variável de ambiente `MISSAOMARTE_API_URL`. O manifesto inclui permissão `android.permission.INTERNET` e `android:usesCleartextTraffic="true"` para desenvolvimento local via HTTP.
- **Ranking local:** no Android, o arquivo `ranking-local.txt` é gravado no diretório privado gravável da aplicação (`getFilesDir()/ranking-local.txt`), evitando falhas de escrita na raiz do sistema de arquivos.

---

## Resultados Observados (01/12/2026)

Verificações executadas na branch `feat/mm-11-fase-06-toque-layout` com JDK 21 (toolchain Java 17), Gradle `9.8.2`, AGP `9.0.1` e Android SDK local (`platforms/android-35`, `build-tools/36.0.0`):

- **`:core:test --rerun-tasks`:** `BUILD SUCCESSFUL` — **85 testes aprovados**, **1 pulado** (`ServidorRealTest`, opt-in mediante `MISSAOMARTE_TEST_API`), **0 falhas / 0 erros** (86 no total, incluindo `ControleToqueTest` [3], `LayoutResponsivoTest` [11] e `CicloDeVidaTest` [2]).
- **`:desktop:build --rerun-tasks`:** `BUILD SUCCESSFUL` — build desktop preservado sem regressões.
- **`:android:assembleDebug`:** `BUILD SUCCESSFUL` — APK regerado em `android/build/outputs/apk/debug/android-debug.apk` (**2.741.627 bytes / ~2,61 MB**), com `libgdx.so` empacotado para as 4 ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`).
- **Isolamento de domínio:** confirmados **0 imports** de `com.badlogic.*` ou `android.*` em `dominio/`, `aplicacao/` e `ranking/`.

---

## Limitações Conhecidas Restantes

Com a conclusão da `[MM-11]`, os controles por toque, o layout responsivo retrato/paisagem e o tratamento de ciclo de vida (`pause`/`resume`/botão Voltar) foram entregues e validados via testes headless. Permanecem como próximos passos/limitações:

- **Validação interativa em emulador ou dispositivo Android físico** e teste ponta a ponta da integração com o servidor Spring Boot a partir do ambiente Android ficam previstos para a issue **`[MM-12]`**.
- **Teste de integração real (`ServidorRealTest`)** permanece opt-in (ativado mediante `MISSAOMARTE_TEST_API`) para manter a suíte `:core:test` determinística e executável offline.
- **Entrada de texto na `TelaConta` no Android:** os botões virtuais de navegação/consulta estão disponíveis por toque, mas a digitação nos campos de login/cadastro ainda depende de teclado físico ou software (a abertura explícita do teclado virtual Android ao tocar nos campos pode ser refinada na validação em dispositivo na `[MM-12]`).
