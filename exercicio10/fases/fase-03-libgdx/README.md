# Fase 3, estrutura inicial e controles com libGDX

Implementa as issues #4 (MM-04) e #5 (MM-05). O projeto é multi-módulo no Gradle, separando o lançador desktop do núcleo compartilhado, preservando as regras do jogo sem dependência da libGDX e conectando `SessaoPartida` às telas gráficas e ao controle de teclado.

## Papel dos módulos

```
core/
  src/main/java/missaomarte/
    dominio/      Missao, Nave, Passageiro, Perigo, Dificuldade
    aplicacao/    SessaoPartida, Acao, Aviso, Situacao, FabricaMissao
    ranking/      RepositorioRanking, RankingArquivo, RegistroRanking
    gdx/          MissaoMarteGame, TelaInicio, TelaPartida, TelaFimPartida, ControleTeclado
  src/test/java/missaomarte/
    dominio/, aplicacao/, ranking/, gdx/
desktop/
  src/main/java/missaomarte/desktop/
    DesktopLauncher
```

- **`:core`**: concentra o código independente de plataforma. Os pacotes `dominio`, `aplicacao` e `ranking` permanecem com zero `import com.badlogic.*`, permitindo testar todas as regras sem abrir janela nem inicializar OpenGL. O pacote `missaomarte.gdx` contém `MissaoMarteGame`, as telas (`TelaInicio`, `TelaPartida`, `TelaFimPartida`) e o adaptador de entrada (`ControleTeclado`).
- **`:desktop`**: depende de `:core` e do backend `gdx-backend-lwjgl3`. Contém apenas o `DesktopLauncher`, responsável por configurar título (`"Missão Marte — Fase 3"`), dimensões iniciais (`800x600`), VSync/FPS e iniciar a janela no sistema operacional.

## Arquitetura da integração libGDX e fluxo de telas (MM-05)

- **`MissaoMarteGame` (estende `com.badlogic.gdx.Game`)**:
  - Centraliza a criação de partidas via `FabricaMissao` e `SessaoPartida` com a `Dificuldade` selecionada.
  - Gerencia a transição segura entre telas no método `trocarTela(Screen novaTela)`, que armazena a tela anterior, ativa a nova via `setScreen(novaTela)` (invocando `hide()` na anterior e `show()` na nova) e executa `anterior.dispose()`, garantindo que recursos gráficos e `InputProcessor` não fiquem ativos após a troca.
  - No método `dispose()`, garante que a tela ativa atual seja ocultada (`hide()`) e descartada (`dispose()`).
- **`TelaInicio` (implementa `Screen`)**:
  - Exibe o título `"MISSAO MARTE"`, o resumo dos comandos da partida e a dificuldade selecionada (`FACIL`, `MEDIO` ou `DIFICIL`, com seus pontos iniciais).
  - Ao confirmar o início, solicita ao `MissaoMarteGame` a criação de uma nova `SessaoPartida` e a transição para `TelaPartida`.
  - Libera `SpriteBatch`, `BitmapFont` e remove seu `InputProcessor` em `hide()`/`dispose()`.
- **`TelaPartida` (implementa `Screen`)**:
  - Recebe a `SessaoPartida` e apenas lê seu estado para desenhar na tela: grade do mapa, base `(0,0)`, passageiros, perigos e nave com cores distintas via `ShapeRenderer`, além de um painel lateral textual via `SpriteBatch` + `BitmapFont` com pontos, vidas, movimentos, coordenadas da nave, passageiros a bordo/entregues, `Situacao` e último `Aviso`.
  - Expõe `encaminharAcao(Acao acao)`, que repassa a ação diretamente para `sessao.executar(acao)` sem nenhuma regra de negócio na tela.
  - Quando `sessao.getSituacao()` deixa de ser `Situacao.EM_ANDAMENTO` (`VITORIA`, `DERROTA` ou `ABANDONO`), aciona automaticamente a troca para `TelaFimPartida`.
  - Libera `ShapeRenderer`, `SpriteBatch`, `BitmapFont` e limpa o `InputProcessor` em `hide()`/`dispose()`.
- **`ControleTeclado` (estende `InputAdapter`)**:
  - Tradutor puro de eventos `keyDown(int keycode)` para constantes do enum `Acao`. Não contém nenhuma regra de negócio (não valida limites do mapa, vidas, pontos, capacidade da nave ou fim de partida) — apenas traduz a tecla e invoca o callback `TelaPartida::encaminharAcao`.
- **`TelaFimPartida` (implementa `Screen`)**:
  - Exibe o resultado final da missão (`VITORIA`, `DERROTA` ou `ABANDONO` / Abandonada), pontuação final, total de movimentos e passageiros entregues.
  - Permite iniciar imediatamente uma nova partida ou retornar à `TelaInicio`. Libera `SpriteBatch`, `BitmapFont` e limpa seu `InputProcessor` em `hide()`/`dispose()`.

## Controles por tela

| Tela | Teclas | Ação |
| :--- | :--- | :--- |
| **`TelaInicio`** | `1` / `2` / `3` (ou Numpad) | Seleciona dificuldade: `1` = Fácil (30 pts), `2` = Médio (20 pts), `3` = Difícil (15 pts) |
| **`TelaInicio`** | `Enter` / `Espaço` | Inicia nova partida e abre a `TelaPartida` |
| **`TelaPartida`** | `W` / `Seta Cima` | `Acao.CIMA` (`dy = -1`) |
| **`TelaPartida`** | `S` / `Seta Baixo` | `Acao.BAIXO` (`dy = +1`) |
| **`TelaPartida`** | `A` / `Seta Esquerda` | `Acao.ESQUERDA` (`dx = -1`) |
| **`TelaPartida`** | `D` / `Seta Direita` | `Acao.DIREITA` (`dx = +1`) |
| **`TelaPartida`** | `C` / `Espaço` / `Enter` | `Acao.EMBARCAR` (embarca passageiro na posição atual da nave) |
| **`TelaPartida`** | `Q` / `Esc` | `Acao.ABANDONAR` (abandona a missão e vai para `TelaFimPartida`) |
| **`TelaFimPartida`** | `Enter` | Inicia nova partida com a dificuldade atual (`TelaPartida`) |
| **`TelaFimPartida`** | `Esc` | Retorna para a `TelaInicio` |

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

- **`.\gradlew.bat build --console=plain`**: `BUILD SUCCESSFUL`, compilando, testando e empacotando `:core` e `:desktop` com libGDX `1.12.1` e zero imports de `com.badlogic.*` em `dominio`, `aplicacao` e `ranking`.
- **`.\gradlew.bat :core:test --console=plain`**: `BUILD SUCCESSFUL`, **24/24 testes unitários** aprovados em JUnit 5 (`5.11.4`) sem abrir janela nem inicializar contexto OpenGL:
  - Domínio, aplicação e ranking (16 testes): `SessaoPartidaTest` (5), `MissaoTest` (5), `NaveTest` (3), `RankingArquivoTest` (3).
  - Interface e controles libGDX em modo headless (8 testes): `ControleTecladoTest` (3), `TelaPartidaTest` (2), `TrocaTelasTest` (3).
- **`.\gradlew.bat :desktop:run --console=plain`**: validado o fluxo interativo completo na janela desktop `"Missão Marte — Fase 3"` (`800x600`), incluindo seleção de dificuldade na `TelaInicio`, movimentação/embarque/entrega e abandono na `TelaPartida`, e reinício ou retorno ao menu na `TelaFimPartida`.

## Limitações conhecidas

- **Limitações visuais da Fase 3**: a representação visual da partida utiliza formas geométricas básicas (`ShapeRenderer`) e fonte bitmap padrão (`BitmapFont`), sem texturas/sprites dedicados, efeitos sonoros, animações ou HUD estilizado (previstos para a Fase 4).
- **Limitações de ambiente**:
  - A máquina local possuía apenas o JDK 21 instalado em `C:\Program Files\Java\jdk-21`; o plugin `org.gradle.toolchains.foojay-resolver-convention` (`1.0.0`) no `settings.gradle` garante o provisionamento automático do JDK 17 pelo Gradle.
  - A tarefa `:desktop:run` exige sessão gráfica ativa e terminal interativo (não deve ser executada em ambiente headless sem display), pois o backend LWJGL3 mantém o processo bloqueado enquanto a janela OpenGL permanece aberta.
