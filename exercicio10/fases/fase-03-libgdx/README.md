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
