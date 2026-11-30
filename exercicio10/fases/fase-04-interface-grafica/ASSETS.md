# Documentação de Assets — Missão Marte (Fase 4: Interface Gráfica)

## 1. Política e Origem dos Assets

Todos os recursos visuais (sprites/texturas) e sonoros (efeitos de áudio) utilizados na **Fase 4 (`fase-04-interface-grafica`)** são **100% gerados proceduralmente em tempo de execução** pelo próprio código-fonte do projeto:

- **Zero arquivos binários externos:** Não há arquivos `.png`, `.jpg`, `.wav` ou `.ogg` versionados no repositório.
- **Licenciamento e Autoria:** Como todos os pixels e amostras PCM são sintetizados matematicamente pelas classes do pacote `missaomarte.gdx`, o projeto é autossuficiente e livre de dependências de licenças de terceiros.
- **Compatibilidade Headless (Testes Automatizados):** A geração gráfica e sonora verifica a presença do contexto nativo (`Gdx.gl` e `Gdx.audio`) antes de alocar recursos de hardware, permitindo que toda a suíte JUnit 5 rode em modo headless sem exigir placa de som ou janela OpenGL.

---

## 2. Catálogo de Sprites Procedurais (`GeradorSprites.java`)

A classe `missaomarte.gdx.GeradorSprites` gera texturas de **64×64 pixels** no formato `Pixmap.Format.RGBA8888`. Cada sprite é desenhado em um `Pixmap` em memória RAM, enviado à GPU via `new Texture(pixmap)` e o `Pixmap` intermediário é descartado imediatamente no bloco `finally`.

| Sprite / Entidade | Método Gerador | Dimensões / Formato | Composição Visual e Paleta |
| :--- | :--- | :--- | :--- |
| **Terreno Marciano** | `criarPixmapTerreno(64)` | `64x64` (`RGBA8888`) | Fundo em tom de ferrugem marciana (`RGB 0.36, 0.16, 0.11`), faixas horizontais de dunas (`RGB 0.42, 0.19, 0.13`), grãos/pedras circulares e moldura sutil da célula (`RGB 0.50, 0.25, 0.17`). |
| **Base de Resgate `(0,0)`** | `criarPixmapBase(64)` | `64x64` (`RGBA8888`) | Plataforma metálica verde-escura (`RGB 0.14, 0.35, 0.24`), borda dupla iluminada, anel circular de pouso (`RGB 0.30, 0.95, 0.60`), marcação central **"H"** de heliponto (`RGB 0.85, 1.00, 0.90`) e 4 luzes de sinalização nos cantos. |
| **Nave Espacial** | `criarPixmapNave(64)` | `64x64` (`RGBA8888`) | Módulo/foguete de resgate com fuselagem clara (`RGB 0.88, 0.95, 1.00`), nariz e faixa ciano (`RGB 0.20, 0.75, 0.98`), aletas laterais azuis (`RGB 0.15, 0.52, 0.82`), visor circular iluminado na cabine e chama dupla laranja/amarela no propulsor. |
| **Passageiro / Astronauta** | `criarPixmapPassageiro(64)` | `64x64` (`RGBA8888`) | Halo translúcido de sinalizador (`RGBA 1.00, 0.85, 0.20, 0.28`), traje espacial amarelo de alta visibilidade (`RGB 1.00, 0.92, 0.35`), mochila de suporte de vida dourada, capacete branco e visor azul com reflexo. |
| **Perigo Marciano** | `criarPixmapPerigo(64)` | `64x64` (`RGBA8888`) | Aura circular avermelhada (`RGBA 0.85, 0.15, 0.12, 0.32`), base de cratera escura (`RGB 0.45, 0.14, 0.12`), formações rochosas pontiagudas em vermelho vibrante (`RGB 0.92, 0.26, 0.20`) e núcleo incandescente de alerta (`RGB 1.00, 0.72, 0.22`). |

---

## 3. Catálogo de Áudio Procedural (`AudioProceduralGdx.java`)

A classe `missaomarte.gdx.AudioProceduralGdx` implementa a interface `ReprodutorAudio` e sintetiza buffers **WAV RIFF PCM 16-bit Mono** com taxa de amostragem de **22.050 Hz** (`TAXA_AMOSTRAGEM = 22050`). Os bytes WAV são carregados via `Gdx.audio.newSound(...)` através de arquivo temporário limpo imediatamente após a leitura.

Para testes automatizados sem hardware de som, o projeto fornece a implementação `AudioSilencioso`, que registra a sequência e a contagem de eventos sonoros em memória sem tocar áudio real.

| Evento Sonoro | Método em `ReprodutorAudio` | Síntese / Frequências (Hz) | Duração Total | Volume Base (`play`) | Gatilho no Domínio (`FeedbackPartida`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Movimento da Nave** | `tocarMovimento()` | Onda senoidal simples em `320.0 Hz` com envelope de decaimento linear | `45 ms` (`0.045 s`) | `0.35` | Incremento no contador de movimentos sem colisão/embarque/entrega |
| **Embarque de Passageiro** | `tocarEmbarque()` | Arpejo ascendente de 2 tons: `523.25 Hz` (Dó5) → `659.25 Hz` (Mi5) | `160 ms` (`0.07 s + 0.09 s`) | `0.60` | `Aviso.EMBARQUE` emitido por `SessaoPartida` |
| **Entrega na Base (Resgate)** | `tocarResgate()` | Tríade ascendente de 3 tons: `587.33 Hz` (Ré5) → `783.99 Hz` (Sol5) → `1046.50 Hz` (Dó6) | `250 ms` (`0.07 s + 0.07 s + 0.11 s`) | `0.65` | `Aviso.ENTREGA` emitido ao desembarcar passageiros em `(0,0)` |
| **Colisão com Perigo** | `tocarColisao()` | Mixagem de varredura grave descendente (`135 Hz` → `70 Hz`, peso `60%`) com ruído branco pseudoaleatório LCG (peso `40%`) | `180 ms` (`0.18 s`) | `0.75` | `Aviso.COLISAO` ou redução no número de vidas da `Nave` |
| **Vitória na Missão** | `tocarVitoria()` | Fanfarra ascendente de 4 tons: `523.25 Hz` → `659.25 Hz` → `783.99 Hz` → `1046.50 Hz` | `400 ms` (`3×0.08 s + 0.16 s`) | `0.75` | Transição de `Situacao.EM_ANDAMENTO` para `Situacao.VITORIA` |
| **Derrota na Missão** | `tocarDerrota()` | Sequência descendente de 3 tons: `392.00 Hz` (Sol4) → `311.13 Hz` (Mib4) → `246.94 Hz` (Si3) | `400 ms` (`0.11 s + 0.11 s + 0.18 s`) | `0.75` | Transição de `Situacao.EM_ANDAMENTO` para `Situacao.DERROTA` |

---

## 4. Ciclo de Vida e Liberação de Recursos (`dispose()`)

1. **`Pixmap` → `Texture` (`GeradorSprites`)**:
   - Cada `Pixmap` é alocado apenas durante a construção da textura e liberado imediatamente com `pixmap.dispose()` dentro de `criarTexturaEFechar(...)`.
   - Ao encerrar ou descartar a `TelaPartida`, `geradorSprites.dispose()` libera todas as 5 instâncias de `Texture` (`terreno`, `baseResgate`, `nave`, `passageiro` e `perigo`).
2. **`Sound` (`AudioProceduralGdx`)**:
   - Os arquivos temporários `.wav` usados para alimentar `Gdx.audio.newSound(...)` são removidos do sistema de arquivos imediatamente no bloco `finally` de `criarSomDeWav(...)`.
   - Ao encerrar `MissaoMarteGame` (ou uma `TelaPartida` autônoma), `audio.dispose()` chama `dispose()` nos 6 objetos `Sound` e limpa suas referências.
