# Fase 4 — Interface Gráfica, Sprites Procedurais, HUD e Áudio com libGDX

Implementa a issue #6 (`[MM-06]`). Evolui a partida desktop em libGDX a partir da Fase 3, introduzindo sprites procedurais (`Pixmap` + `Texture`), painel lateral de telemetria (HUD) com medição de tempo decorrido via relógio injetável (`Relogio`), efeitos visuais (flash de borda e tremor de tela em colisões) e síntese sonora WAV PCM em tempo real (`AudioProceduralGdx`), preservando 100% do isolamento das regras de negócio no núcleo (`dominio`, `aplicacao` e `ranking` com zero `import com.badlogic.*`).

Para detalhes técnicos sobre como cada textura e efeito sonoro é gerado e descartado em memória, consulte o catálogo [ASSETS.md](./ASSETS.md).

---

## Papel dos módulos e estrutura de pacotes

```text
core/
  src/main/java/missaomarte/
    dominio/      Missao, Nave, Passageiro, Perigo, Dificuldade
    aplicacao/    SessaoPartida, Acao, Aviso, Situacao, FabricaMissao, Relogio
    ranking/      RepositorioRanking, RankingArquivo, RegistroRanking
    gdx/          MissaoMarteGame, TelaInicio, TelaPartida, TelaFimPartida,
                  ControleTeclado, GeradorSprites, FeedbackPartida,
                  ReprodutorAudio, AudioProceduralGdx, AudioSilencioso
  src/test/java/missaomarte/
    dominio/      MissaoTest, NaveTest
    aplicacao/    SessaoPartidaTest
    ranking/      RankingArquivoTest
    gdx/          ControleTecladoTest, TelaPartidaTest, TrocaTelasTest, FeedbackPartidaTest
desktop/
  src/main/java/missaomarte/desktop/
    DesktopLauncher
```

- **`:core`**: concentra o núcleo independente de plataforma (`dominio`, `aplicacao`, `ranking`) e a camada de apresentação libGDX (`missaomarte.gdx`). Os pacotes `dominio`, `aplicacao` e `ranking` não possuem nenhuma dependência de `com.badlogic.*`.
- **`:desktop`**: depende de `:core` e do backend `gdx-backend-lwjgl3`. Contém o `DesktopLauncher`, configurando a janela `"Missão Marte — Fase 4"` (`800x600`, 60 FPS, VSync).

---

## Evolução arquitetural da Fase 4 (`[MM-06]`)

1. **Medição de Tempo com Relógio Injetável (`Relogio` e `SessaoPartida`)**:
   - A interface funcional `missaomarte.aplicacao.Relogio` (`agoraMillis()`) abstrai a origem do tempo (`Relogio.sistema()` em produção ou relógio simulado nos testes).
   - `SessaoPartida.getDuracaoSegundos()` calcula o tempo decorrido da missão em segundos e congela automaticamente o instante final quando a partida encerra (`VITORIA`, `DERROTA` ou `ABANDONO`).
2. **Sprites Procedurais (`GeradorSprites`)**:
   - Substitui os retângulos e círculos provisórios da Fase 3 por 5 sprites `64x64` (`RGBA8888`) gerados via `Pixmap` e convertidos em `Texture`: terreno marciano, plataforma da base de resgate `(0,0)` com marcação `H`, nave espacial com cabine e chama de propulsor, astronauta com traje de alta visibilidade e perigo marciano (cratera/rocha incandescente).
   - Todos os `Pixmap` intermediários são descartados imediatamente após a criação da `Texture`, e `geradorSprites.dispose()` libera todas as texturas da GPU.
3. **HUD de Telemetria e Tela de Vitória/Derrota (`TelaPartida` e `TelaFimPartida`)**:
   - `TelaPartida` renderiza o mapa com `SpriteBatch` e exibe o painel lateral de telemetria refletindo diretamente `SessaoPartida`: dificuldade, pontuação, vidas restantes, movimentos, passageiros a bordo/entregues/total, posição da nave, tempo decorrido (`s`) e mensagem do último `Aviso` colorida conforme a criticidade.
   - `TelaFimPartida` apresenta cabeçalho destacado por cor conforme `Situacao` (`VITORIA`, `DERROTA` ou `ABANDONO`), exibindo desfecho, dificuldade jogada, pontuação final, movimentos realizados, passageiros salvos e duração total em segundos.
4. **Efeitos Visuais e Áudio Procedural Reativos ao Domínio (`FeedbackPartida`, `ReprodutorAudio`, `AudioProceduralGdx` e `AudioSilencioso`)**:
   - `FeedbackPartida` observa exclusivamente a transição de estado já calculada por `SessaoPartida` após cada ação (`Aviso`, `Situacao`, vidas e movimentos), **sem duplicar nenhuma regra de negócio** na interface gráfica:
     - **Colisão (`Aviso.COLISAO`)**: aciona borda de alerta vermelha, tremor temporário do tabuleiro (*screen shake*) e `tocarColisao()`.
     - **Embarque (`Aviso.EMBARQUE`)**: aciona destaque visual dourado e `tocarEmbarque()`.
     - **Resgate na Base (`Aviso.ENTREGA`)**: aciona destaque visual verde e `tocarResgate()`.
     - **Movimento normal**: aciona `tocarMovimento()`.
     - **Encerramento em `VITORIA` ou `DERROTA`**: aciona `tocarVitoria()` ou `tocarDerrota()`.
   - `AudioProceduralGdx` sintetiza buffers WAV RIFF PCM 16-bit Mono (`22.050 Hz`) em memória e carrega via `Gdx.audio.newSound(...)`, liberando todos os `Sound` em `dispose()`.
   - `AudioSilencioso` implementa `ReprodutorAudio` registrando os eventos sonoros em memória para execução de testes automatizados sem dispositivo de som.

---

## Controles por tela

| Tela | Teclas | Ação |
| :--- | :--- | :--- |
| **`TelaInicio`** | `1` / `2` / `3` (ou Numpad) | Seleciona dificuldade: `1` = Fácil (30 pts), `2` = Médio (20 pts), `3` = Difícil (15 pts) |
| **`TelaInicio`** | `Enter` / `Espaço` | Inicia nova partida e abre a `TelaPartida` |
| **`TelaPartida`** | `W` / `Seta Cima` | `Acao.CIMA` (`dy = -1`) |
| **`TelaPartida`** | `S` / `Seta Baixo` | `Acao.BAIXO` (`dy = +1`) |
| **`TelaPartida`** | `A` / `Seta Esquerda` | `Acao.ESQUERDA` (`dx = -1`) |
| **`TelaPartida`** | `D` / `Seta Direita` | `Acao.DIREITA` (`dx = +1`) |
| **`TelaPartida`** | `C` / `Espaço` / `Enter` | `Acao.EMBARCAR` (embarca passageiro na célula atual da nave) |
| **`TelaPartida`** | `Q` / `Esc` | `Acao.ABANDONAR` (aborta a missão e abre `TelaFimPartida`) |
| **`TelaFimPartida`** | `Enter` | Inicia nova partida na mesma dificuldade (`TelaPartida`) |
| **`TelaFimPartida`** | `Esc` | Retorna ao menu inicial (`TelaInicio`) |

---

## Requisitos e comandos

Java 17 (toolchain configurada no Gradle com provisionamento via Foojay Resolver) e Gradle Wrapper `9.8.2` incluído na pasta da fase.

No Windows (PowerShell ou CMD):

```powershell
.\gradlew.bat build --console=plain
.\gradlew.bat :core:test --rerun-tasks --console=plain
.\gradlew.bat :desktop:run --console=plain
```

No Linux ou macOS:

```bash
./gradlew build --console=plain
./gradlew :core:test --rerun-tasks --console=plain
./gradlew :desktop:run --console=plain
```

---

## Resultados observados (30/11/2026)

- **`.\gradlew.bat build --console=plain`**: `BUILD SUCCESSFUL`, compilando, testando e empacotando `:core` e `:desktop` com libGDX `1.12.1` e zero imports de `com.badlogic.*` em `dominio`, `aplicacao` e `ranking`.
- **`.\gradlew.bat :core:test --rerun-tasks --console=plain`**: `BUILD SUCCESSFUL`, **31/31 testes automatizados** aprovados em JUnit 5 (`5.11.4`) em modo 100% headless (sem janela OpenGL, sem dispositivo de áudio e sem depender de relógio real):
  - **Domínio, aplicação e ranking (17 testes)**:
    - `SessaoPartidaTest` (6 testes, incluindo medição e congelamento de `duracaoSegundos` com `Relogio` injetado)
    - `MissaoTest` (5 testes)
    - `NaveTest` (3 testes)
    - `RankingArquivoTest` (3 testes)
  - **Interface gráfica, HUD, sprites, áudio e fluxo de telas em modo headless (14 testes)**:
    - `ControleTecladoTest` (3 testes)
    - `TelaPartidaTest` (4 testes, cobrindo repasse de ações, reflexo do domínio no HUD/resumo final e `dispose()` seguro de `GeradorSprites`)
    - `FeedbackPartidaTest` (3 testes, cobrindo embarque/resgate/vitória, colisão com tremor/derrota e síntese WAV RIFF)
    - `TrocaTelasTest` (4 testes, incluindo partida completa ponta a ponta por teclado do início à vitória e à derrota com `Relogio` simulado e `AudioSilencioso`)
- **`.\gradlew.bat :desktop:run --console=plain`**: partida desktop validada na janela `"Missão Marte — Fase 4"` (`800x600`) com renderização dos sprites procedurais, atualização em tempo real do HUD lateral, efeitos de tremor/flash em colisões e áudio procedural.

---

## Limitações conhecidas

- **Escopo da Fase 4 (sem backend remoto)**: a Fase 4 foca na experiência gráfica/sonora desktop e ainda não inclui autenticação remota, API REST, banco de dados PostgreSQL ou ranking online (funcionalidades previstas para a Fase 5 com Spring Boot).
- **Requisitos de execução de `:desktop:run`**: enquanto `:core:test` e `build` rodam em qualquer ambiente headless (CI/terminal sem display), a tarefa `:desktop:run` inicializa uma janela OpenGL LWJGL3 e o subsistema OpenAL, exigindo sessão gráfica ativa no sistema operacional.
