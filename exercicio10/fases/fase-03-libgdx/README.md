# Fase 3, estrutura inicial com libGDX

Implementa a issue #4 (MM-04). O projeto passa a ser multi-módulo no Gradle, separando o lançador desktop do núcleo compartilhado e preservando as regras do jogo sem dependência da libGDX.

## Papel dos módulos

```
core/
  src/main/java/missaomarte/
    dominio/      Missao, Nave, Passageiro, Perigo, Dificuldade
    aplicacao/    SessaoPartida, Acao, Aviso, Situacao, FabricaMissao
    ranking/      RepositorioRanking, RankingArquivo, RegistroRanking
    gdx/          MissaoMarteGame
  src/test/java/missaomarte/
    dominio/, aplicacao/, ranking/
desktop/
  src/main/java/missaomarte/desktop/
    DesktopLauncher
```

- **`:core`**: concentra o código independente de plataforma. Os pacotes `dominio`, `aplicacao` e `ranking` vieram da Fase 2 sem nenhum `import com.badlogic.*`, permitindo testar todas as regras sem abrir janela nem inicializar OpenGL. O pacote `missaomarte.gdx` contém `MissaoMarteGame`, ponto de entrada gráfico da libGDX.
- **`:desktop`**: depende de `:core` e do backend `gdx-backend-lwjgl3`. Contém apenas o `DesktopLauncher`, responsável por configurar título (`"Missão Marte — Fase 3"`), dimensões iniciais (`800x600`), VSync/FPS e iniciar a janela no sistema operacional.

## Ciclo de vida da libGDX (`MissaoMarteGame`)

`MissaoMarteGame` estende `ApplicationAdapter` e implementa os quatro métodos principais do ciclo de vida:

- **`create()`**: chamado uma única vez quando a aplicação gráfica é iniciada e o contexto OpenGL já está pronto. Registra as dimensões iniciais da tela (`Gdx.graphics.getWidth()` e `Gdx.graphics.getHeight()`).
- **`render()`**: chamado continuamente a cada quadro (laço principal de renderização). Nesta fase inicial, limpa o buffer de vídeo com a cor azul escuro espacial (`ScreenUtils.clear(0.05f, 0.07f, 0.16f, 1.0f)`).
- **`resize(int width, int height)`**: chamado logo após `create()` e sempre que a janela muda de tamanho. Atualiza os atributos de largura e altura da área de desenho.
- **`dispose()`**: chamado quando a janela é encerrada, servindo para liberar recursos nativos alocados pela aplicação gráfica.

## Requisitos e comandos

Java 17 (toolchain configurada no Gradle) e Gradle Wrapper 9.8.2 versionado na pasta da fase.

No Windows (PowerShell ou CMD):

```powershell
.\gradlew.bat build --console=plain
.\gradlew.bat :core:test --console=plain
.\gradlew.bat :desktop:run --console=plain
```

No Linux ou macOS:

```bash
./gradlew build --console=plain
./gradlew :core:test --console=plain
./gradlew :desktop:run --console=plain
```

## Resultados observados (30/11/2026)

- **`.\gradlew.bat build --console=plain`**: `BUILD SUCCESSFUL`, compilando e empacotando `:core` e `:desktop` com libGDX `1.12.1`.
- **`.\gradlew.bat :core:test --console=plain`**: `BUILD SUCCESSFUL`, **16/16 testes unitários** aprovados em JUnit 5 (`5.11.4`) sem abrir janela nem inicializar contexto OpenGL (`SessaoPartidaTest`: 5, `MissaoTest`: 5, `NaveTest`: 3, `RankingArquivoTest`: 3).
- **`.\gradlew.bat :desktop:run --console=plain`**: abertura confirmada da janela desktop `"Missão Marte — Fase 3"` (`800x600`, fundo azul escuro espacial) via LWJGL3.

## Limitações de ambiente registradas

- A máquina local possuía apenas o JDK 21 instalado em `C:\Program Files\Java\jdk-21`; para atender à exigência da toolchain do Java 17 sem instalar manualmente outro JDK no sistema, foi adicionado o plugin `org.gradle.toolchains.foojay-resolver-convention` (`1.0.0`) no `settings.gradle`, permitindo o provisionamento automático do JDK 17 pelo Gradle.
- A tarefa `:desktop:run` exige sessão gráfica ativa e terminal interativo no Windows (não deve ser executada em ambiente headless ou sessão em segundo plano sem display), pois o backend LWJGL3 mantém o processo bloqueado enquanto a janela OpenGL permanece aberta.

