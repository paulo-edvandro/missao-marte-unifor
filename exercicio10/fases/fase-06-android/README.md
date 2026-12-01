# Missão Marte — Fase 6 (Android — `[MM-10]`)

Evolução multiplataforma do cliente libGDX da Fase 5 (`../fase-05-servidor-ranking/cliente/`), adicionando o módulo `:android` mantendo o núcleo compartilhado (`:core`) e o cliente desktop (`:desktop`) integralmente preservados. As fases anteriores permanecem intactas no repositório; `ASSETS.md` conserva o crédito e a descrição dos recursos procedurais originais.

---

## Arquitetura Multi-Módulo

```text
fase-06-android/
├── core/      # Núcleo compartilhado: domínio, aplicação, ranking, telas libGDX e integração online
├── desktop/   # Launcher desktop (LWJGL3) preservado — "Missão Marte — Fase 6 (Desktop)"
└── android/   # Launcher Android (AndroidApplication) reutilizando :core sem duplicação de regras
```

- **Reutilização total do `:core`:** `AndroidLauncher` estende `AndroidApplication` e inicializa diretamente `MissaoMarteGame` do módulo `:core`, sem duplicar regras de negócio, telas ou comunicação HTTP.
- **Isolamento arquitetural preservado:** verificado que existem **zero imports** de `com.badlogic.*` ou `android.*` nos pacotes `missaomarte.dominio`, `missaomarte.aplicacao` (incluindo `aplicacao.online`) e `missaomarte.ranking`.
- **Separação de plugins Gradle:** o `build.gradle` raiz restringe `java-library` e `java.toolchain` (Java 17) aos módulos JVM (`:core` e `:desktop`), permitindo que `:android` aplique `com.android.application` sem conflito.
- **Bibliotecas nativas libGDX:** a tarefa `:android:copyAndroidNatives` extrai automaticamente `libgdx.so` para as 4 ABIs (`armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`) em `android/build/generated/jniLibs` (fora do controle de versão).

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

Verificações executadas na branch `feat/mm-10-fase-06-android` com JDK 21 (toolchain Java 17), Gradle `9.8.2`, AGP `9.0.1` e Android SDK local (`platforms/android-35`, `build-tools/36.0.0`):

- **`:android:assembleDebug`:** `BUILD SUCCESSFUL` — APK gerado em `android/build/outputs/apk/debug/android-debug.apk` (**2.702.136 bytes / ~2,58 MB**), com `libgdx.so` extraído e empacotado para as 4 ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`).
- **`:core:test`:** `BUILD SUCCESSFUL` — **69 testes aprovados**, **1 pulado** (`ServidorRealTest`, opt-in mediante `MISSAOMARTE_TEST_API`), **0 falhas / 0 erros**.
- **`:desktop:build`:** `BUILD SUCCESSFUL` — build desktop preservado sem regressões.
- **Isolamento de domínio:** confirmados **0 imports** de `com.badlogic.*` ou `android.*` em `dominio/`, `aplicacao/` e `ranking/`.

---

## Limitações Conhecidas da `[MM-10]`

Esta entrega cobre a estrutura multi-módulo, reutilização do núcleo, preservação do desktop e geração do APK de debug (`[MM-10]`). Os seguintes pontos pertencem à próxima issue (**`[MM-11]`**) e **ainda não foram implementados**:

- **Controles por toque na tela** (D-pad / botões táteis para movimentação, coleta/embarque, menu e ações de conta — atualmente as telas respondem apenas a teclado).
- **Adaptação responsiva de layout e HUD** para diferentes proporções, densidades e tamanhos de telas móveis.
- **Tratamento explícito de ciclo de vida Android (`pause` / `resume`)** para pausar estado/áudio e retomar a partida com segurança ao alternar de aplicativo ou bloquear a tela.
- **Execução visual completa em emulador ou dispositivo físico** (prevista junto à validação interativa da `[MM-11]`).
