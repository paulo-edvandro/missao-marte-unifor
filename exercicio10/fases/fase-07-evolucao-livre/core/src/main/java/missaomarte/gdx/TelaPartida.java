package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.function.Consumer;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.gdx.FeedbackPartida.TipoEfeitoVisual;

public class TelaPartida implements Screen {
    private static final float LARGURA_PADRAO = 800f;
    private static final float ALTURA_PADRAO = 600f;

    public static final class LayoutPartida {
        private final float larguraTela;
        private final float alturaTela;
        private final boolean retrato;
        private final Rectangle areaTabuleiro;
        private final Rectangle areaHud;
        private final Rectangle areaControles;

        public LayoutPartida(float larguraTela, float alturaTela, boolean retrato,
                             Rectangle areaTabuleiro, Rectangle areaHud, Rectangle areaControles) {
            this.larguraTela = larguraTela;
            this.alturaTela = alturaTela;
            this.retrato = retrato;
            this.areaTabuleiro = new Rectangle(areaTabuleiro);
            this.areaHud = new Rectangle(areaHud);
            this.areaControles = new Rectangle(areaControles);
        }

        public float getLarguraTela() {
            return larguraTela;
        }

        public float getAlturaTela() {
            return alturaTela;
        }

        public boolean isRetrato() {
            return retrato;
        }

        public Rectangle getAreaTabuleiro() {
            return new Rectangle(areaTabuleiro);
        }

        public Rectangle getAreaHud() {
            return new Rectangle(areaHud);
        }

        public Rectangle getAreaControles() {
            return new Rectangle(areaControles);
        }
    }

    public enum AcaoPausa {
        RETOMAR,
        ABANDONAR
    }

    private final SessaoPartida sessao;
    private final Consumer<SessaoPartida> aoEncerrarPartida;
    private final ControleTeclado controleTeclado;
    private final PainelToque<Acao> painelToque;
    private final ControleToque<Acao> controleToque;
    private final PainelToque<AcaoPausa> painelPausa;
    private final ControleToque<AcaoPausa> controleToquePausa;
    private final InputAdapter controleCicloDeVida;
    private final InputMultiplexer entradaCombinada;
    private final FeedbackPartida feedback;
    private final boolean descartarAudioNoDispose;
    private float larguraTela = LARGURA_PADRAO;
    private float alturaTela = ALTURA_PADRAO;
    private LayoutPartida layoutAtual;
    private GeradorSprites geradorSprites;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private boolean pausada;
    private boolean descartada;
    private boolean encerramentoNotificado;

    public TelaPartida(SessaoPartida sessao) {
        this((Consumer<SessaoPartida>) null, sessao, new AudioProceduralGdx(), true);
    }

    public TelaPartida(SessaoPartida sessao, ReprodutorAudio audio) {
        this((Consumer<SessaoPartida>) null, sessao, audio, true);
    }

    public TelaPartida(MissaoMarteGame jogo, SessaoPartida sessao) {
        this(jogo != null ? jogo::abrirTelaFimPartida : null,
                sessao,
                jogo != null ? jogo.getAudio() : new AudioProceduralGdx(),
                jogo == null);
    }

    public TelaPartida(MissaoMarteGame jogo, SessaoPartida sessao, ReprodutorAudio audio) {
        this(jogo != null ? jogo::abrirTelaFimPartida : null, sessao, audio, false);
    }

    public TelaPartida(Consumer<SessaoPartida> aoEncerrarPartida, SessaoPartida sessao) {
        this(aoEncerrarPartida, sessao, new AudioProceduralGdx(), true);
    }

    public TelaPartida(Consumer<SessaoPartida> aoEncerrarPartida, SessaoPartida sessao, ReprodutorAudio audio) {
        this(aoEncerrarPartida, sessao, audio, true);
    }

    private TelaPartida(Consumer<SessaoPartida> aoEncerrarPartida,
                        SessaoPartida sessao,
                        ReprodutorAudio audio,
                        boolean descartarAudioNoDispose) {
        this.sessao = sessao;
        this.aoEncerrarPartida = aoEncerrarPartida;
        this.feedback = new FeedbackPartida(sessao, audio);
        this.descartarAudioNoDispose = descartarAudioNoDispose;
        this.controleTeclado = new ControleTeclado(this::encaminharAcao);
        this.painelToque = new PainelToque<>();
        this.controleToque = new ControleToque<>(this.painelToque, this::encaminharAcao, () -> this.alturaTela);
        this.painelPausa = new PainelToque<>();
        this.controleToquePausa = new ControleToque<>(this.painelPausa, this::executarAcaoPausa, () -> this.alturaTela);
        this.controleCicloDeVida = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    alternarPausa();
                    return true;
                }
                if (pausada) {
                    if (keycode == Input.Keys.ENTER || keycode == Input.Keys.SPACE) {
                        retomar();
                    } else if (keycode == Input.Keys.ESCAPE) {
                        executarAcaoPausa(AcaoPausa.ABANDONAR);
                    }
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (pausada) {
                    controleToquePausa.touchDown(screenX, screenY, pointer, button);
                    return true;
                }
                return false;
            }
        };
        this.entradaCombinada = new InputMultiplexer(this.controleCicloDeVida, this.controleTeclado, this.controleToque);
        atualizarLayoutToque(this.larguraTela, this.alturaTela);
    }

    private void executarAcaoPausa(AcaoPausa acao) {
        if (acao == AcaoPausa.RETOMAR) {
            retomar();
        } else if (acao == AcaoPausa.ABANDONAR) {
            pausada = false;
            encaminharAcao(Acao.ABANDONAR);
        }
    }

    public void pausar() {
        if (sessao.getSituacao() == Situacao.EM_ANDAMENTO) {
            pausada = true;
        }
    }

    public void retomar() {
        pausada = false;
    }

    public void alternarPausa() {
        if (pausada) {
            retomar();
        } else {
            pausar();
        }
    }

    public boolean isPausada() {
        return pausada;
    }

    public void encaminharAcao(Acao acao) {
        if (pausada) {
            return;
        }
        feedback.registrarAntesDaAcao();
        sessao.executar(acao);
        feedback.reagirAposAcao();
        verificarEncerramento();
    }

    private void verificarEncerramento() {
        if (!encerramentoNotificado && sessao.getSituacao() != Situacao.EM_ANDAMENTO) {
            encerramentoNotificado = true;
            if (aoEncerrarPartida != null) {
                aoEncerrarPartida.accept(sessao);
            }
        }
    }

    public SessaoPartida getSessao() {
        return sessao;
    }

    public ControleTeclado getControleTeclado() {
        return controleTeclado;
    }

    public ControleToque<Acao> getControleToque() {
        return controleToque;
    }

    public PainelToque<Acao> getPainelToque() {
        return painelToque;
    }

    public PainelToque<AcaoPausa> getPainelPausa() {
        return painelPausa;
    }

    public ControleToque<AcaoPausa> getControleToquePausa() {
        return controleToquePausa;
    }

    public InputMultiplexer getEntradaCombinada() {
        return entradaCombinada;
    }

    public LayoutPartida getLayoutAtual() {
        return layoutAtual;
    }

    public FeedbackPartida getFeedback() {
        return feedback;
    }

    public GeradorSprites getGeradorSprites() {
        return geradorSprites;
    }

    public boolean isDescartada() {
        return descartada;
    }

    public String formatarResumoHud() {
        Missao missao = sessao.getMissao();
        Nave nave = missao.getNave();
        return "Dificuldade: " + sessao.getDificuldade()
                + " | Pontos: " + sessao.getPontos()
                + " | Vidas: " + nave.getVidas()
                + " | Movimentos: " + sessao.getMovimentos()
                + " | Perigos: " + sessao.getPassosDosPerigos() + " passo(s)"
                + " | Passageiros: " + missao.getABordo() + "/" + nave.getCapacidade()
                + " a bordo, " + missao.getEntregues() + "/" + missao.getTotal() + " entregues"
                + " | Tempo: " + sessao.getDuracaoSegundos() + "s"
                + " | Aviso: " + descreverAviso(sessao.getAviso());
    }

    public String descreverAviso(Aviso aviso) {
        if (aviso == null) {
            return "Nenhum";
        }
        return switch (aviso) {
            case NENHUM -> "Sistema nominal";
            case EMBARQUE -> "Passageiro embarcado!";
            case ENTREGA -> "Passageiros entregues na base!";
            case COLISAO -> "ALERTA: Colisao com perigo!";
            case SEM_PASSAGEIRO -> "Nenhum passageiro nesta celula";
            case NAVE_CHEIA -> "Capacidade da nave esgotada";
            case COMANDO_INVALIDO -> "Comando nao reconhecido";
        };
    }

    @Override
    public void show() {
        if (Gdx.graphics != null) {
            atualizarLayoutToque(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            if (geradorSprites == null) {
                geradorSprites = new GeradorSprites();
            }
            if (shapeRenderer == null) {
                shapeRenderer = new ShapeRenderer();
            }
            if (spriteBatch == null) {
                spriteBatch = new SpriteBatch();
            }
            if (font == null) {
                font = new BitmapFont();
                font.setColor(Color.WHITE);
            }
        }
        if (Gdx.input != null) {
            Gdx.input.setCatchKey(Input.Keys.BACK, true);
            Gdx.input.setInputProcessor(entradaCombinada);
        }
    }

    @Override
    public void render(float delta) {
        if (!pausada) {
            feedback.atualizar(delta);
        }

        if (sessao.getSituacao() != Situacao.EM_ANDAMENTO) {
            verificarEncerramento();
            if (descartada) {
                return;
            }
        }

        ScreenUtils.clear(0.06f, 0.05f, 0.11f, 1.0f);

        Missao missao = sessao.getMissao();
        int limite = missao.getLimite();
        int totalCelulas = limite * 2 + 1;

        float larguraAtual = Gdx.graphics.getWidth();
        float alturaAtual = Gdx.graphics.getHeight();
        if (larguraAtual != larguraTela || alturaAtual != alturaTela || layoutAtual == null) {
            atualizarLayoutToque(larguraAtual, alturaAtual);
        }

        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);
        shapeRenderer.updateMatrices();
        spriteBatch.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);

        Rectangle areaTabuleiro = layoutAtual.getAreaTabuleiro();
        Rectangle areaHud = layoutAtual.getAreaHud();
        Rectangle areaControles = layoutAtual.getAreaControles();
        float tamanhoGrade = areaTabuleiro.width;
        float tamanhoCelula = tamanhoGrade / totalCelulas;
        float origemX = areaTabuleiro.x + feedback.getDeslocamentoTremorX();
        float origemY = areaTabuleiro.y + feedback.getDeslocamentoTremorY();

        desenharMolduras(origemX, origemY, tamanhoGrade, areaHud, areaControles);
        desenharTabuleiroComSprites(missao, limite, totalCelulas, origemX, origemY, tamanhoCelula);
        desenharEfeitoVisualTabuleiro(origemX, origemY, tamanhoGrade);
        desenharHudTexto(missao, areaHud, layoutAtual.isRetrato());
        painelToque.desenhar(shapeRenderer, spriteBatch, font);
        if (pausada) {
            desenharSobreposicaoPausa();
        }
    }

    private void atualizarLayoutToque(float largura, float altura) {
        if (largura <= 0f || altura <= 0f) {
            return;
        }
        this.larguraTela = largura;
        this.alturaTela = altura;

        boolean retrato = altura > largura;
        float margem = Math.max(8f, Math.min(20f, Math.min(largura, altura) * 0.03f));
        float gap = Math.max(8f, margem * 0.75f);

        Rectangle areaTabuleiro;
        Rectangle areaHud;
        Rectangle areaControles;

        if (retrato) {
            float larguraUtil = Math.max(120f, largura - 2f * margem);
            float alturaHud = Math.max(84f, Math.min(130f, altura * 0.14f));
            float alturaControles = Math.max(132f, Math.min(188f, altura * 0.22f));

            areaHud = new Rectangle(margem, altura - margem - alturaHud, larguraUtil, alturaHud);
            areaControles = new Rectangle(margem, margem, larguraUtil, alturaControles);

            float yMinTab = areaControles.y + areaControles.height + gap;
            float yMaxTab = areaHud.y - gap;
            float alturaDispTab = Math.max(64f, yMaxTab - yMinTab);
            float tamanhoGrade = Math.min(larguraUtil, alturaDispTab);
            float tabX = (largura - tamanhoGrade) / 2f;
            float tabY = yMinTab + (alturaDispTab - tamanhoGrade) / 2f;
            areaTabuleiro = new Rectangle(tabX, tabY, tamanhoGrade, tamanhoGrade);
        } else {
            float larguraPainelDesejada = Math.max(220f, Math.min(340f, largura * 0.36f));
            float larguraPainelMax = Math.max(160f, largura - 2f * margem - gap - 120f);
            float larguraPainel = Math.min(larguraPainelDesejada, larguraPainelMax);

            float larguraDispTab = Math.max(64f, largura - 2f * margem - gap - larguraPainel);
            float alturaDispTab = Math.max(64f, altura - 2f * margem);
            float tamanhoGrade = Math.min(larguraDispTab, alturaDispTab);
            float tabX = margem;
            float tabY = (altura - tamanhoGrade) / 2f;
            areaTabuleiro = new Rectangle(tabX, tabY, tamanhoGrade, tamanhoGrade);

            float painelX = tabX + tamanhoGrade + gap;
            float painelLarg = Math.max(160f, largura - painelX - margem);
            float alturaColuna = Math.max(120f, altura - 2f * margem);
            float alturaControles = Math.min(156f, Math.max(108f, alturaColuna * 0.36f));
            float hudY = margem + alturaControles + gap;
            float hudAlt = Math.max(60f, (altura - margem) - hudY);

            areaControles = new Rectangle(painelX, margem, painelLarg, alturaControles);
            areaHud = new Rectangle(painelX, hudY, painelLarg, hudAlt);
        }

        this.layoutAtual = new LayoutPartida(largura, altura, retrato, areaTabuleiro, areaHud, areaControles);
        posicionarBotoesEmAreaControles(areaControles);
        posicionarBotoesPausa(largura, altura);
    }

    private void posicionarBotoesPausa(float largura, float altura) {
        float largCaixa = Math.min(300f, largura - 40f);
        float altBtn = 44f;
        float gap = 12f;
        float largBtn = Math.max(120f, largCaixa - 32f);
        float xBtn = (largura - largBtn) / 2f;
        float centroY = altura / 2f;

        painelPausa.limpar();
        painelPausa.adicionar(AcaoPausa.RETOMAR, "RETOMAR PARTIDA", xBtn, centroY - 12f, largBtn, altBtn, PainelToque.COR_DESTAQUE);
        painelPausa.adicionar(AcaoPausa.ABANDONAR, "ABANDONAR MISSAO", xBtn, centroY - 12f - altBtn - gap, largBtn, altBtn, PainelToque.COR_PERIGO);
    }

    private void desenharSobreposicaoPausa() {
        float largCaixa = Math.min(320f, larguraTela - 24f);
        float altCaixa = 190f;
        float caixaX = (larguraTela - largCaixa) / 2f;
        float caixaY = (alturaTela - altCaixa) / 2f - 10f;

        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(0.06f, 0.08f, 0.16f, 0.94f);
        shapeRenderer.rect(caixaX, caixaY, largCaixa, altCaixa);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(0.55f, 0.85f, 1.0f, 1.0f);
        shapeRenderer.rect(caixaX, caixaY, largCaixa, altCaixa);
        shapeRenderer.end();

        spriteBatch.begin();
        font.setColor(1.0f, 0.92f, 0.40f, 1.0f);
        font.draw(spriteBatch, "PARTIDA PAUSADA", caixaX, caixaY + altCaixa - 18f, largCaixa, Align.center, false);
        font.setColor(Color.WHITE);
        spriteBatch.end();

        painelPausa.desenhar(shapeRenderer, spriteBatch, font);
    }

    private void posicionarBotoesEmAreaControles(Rectangle areaControles) {
        float pad = 8f;
        float gapBtn = 6f;
        float ix = areaControles.x + pad;
        float iy = areaControles.y + pad;
        float iw = Math.max(80f, areaControles.width - 2f * pad);
        float ih = Math.max(60f, areaControles.height - 2f * pad);

        float dpadLado = Math.min(ih, iw * 0.48f);
        float btnTam = Math.max(18f, (dpadLado - 2f * gapBtn) / 3f);
        float dpadTotal = btnTam * 3f + gapBtn * 2f;
        float dpadX = ix;
        float dpadY = iy + (ih - dpadTotal) / 2f;

        float acaoX = dpadX + dpadTotal + Math.max(10f, gapBtn * 2f);
        float acaoLarg = Math.max(60f, (ix + iw) - acaoX);
        float acaoAlt = Math.max(24f, Math.min(52f, (ih - gapBtn) / 2f));
        float acaoTotalAlt = acaoAlt * 2f + gapBtn;
        float acaoBaseY = iy + (ih - acaoTotalAlt) / 2f;

        painelToque.limpar();
        painelToque.adicionar(Acao.CIMA, "^", dpadX + btnTam + gapBtn, dpadY + (btnTam + gapBtn) * 2f, btnTam, btnTam);
        painelToque.adicionar(Acao.BAIXO, "v", dpadX + btnTam + gapBtn, dpadY, btnTam, btnTam);
        painelToque.adicionar(Acao.ESQUERDA, "<", dpadX, dpadY + btnTam + gapBtn, btnTam, btnTam);
        painelToque.adicionar(Acao.DIREITA, ">", dpadX + (btnTam + gapBtn) * 2f, dpadY + btnTam + gapBtn, btnTam, btnTam);
        painelToque.adicionar(Acao.EMBARCAR, "EMBARCAR", acaoX, acaoBaseY + acaoAlt + gapBtn, acaoLarg, acaoAlt, PainelToque.COR_DESTAQUE);
        painelToque.adicionar(Acao.ABANDONAR, "SAIR", acaoX, acaoBaseY, acaoLarg, acaoAlt, PainelToque.COR_PERIGO);
    }

    private void desenharMolduras(float origemX, float origemY, float tamanhoGrade,
                                  Rectangle areaHud, Rectangle areaControles) {
        float faixaTopo = Math.min(28f, areaHud.height * 0.30f);

        shapeRenderer.begin(ShapeType.Filled);
        // Sombra / moldura externa do tabuleiro
        shapeRenderer.setColor(0.20f, 0.10f, 0.08f, 1.0f);
        shapeRenderer.rect(origemX - 4f, origemY - 4f, tamanhoGrade + 8f, tamanhoGrade + 8f);

        // Fundo do painel de telemetria (HUD)
        shapeRenderer.setColor(0.10f, 0.13f, 0.22f, 1.0f);
        shapeRenderer.rect(areaHud.x, areaHud.y, areaHud.width, areaHud.height);

        // Faixa de cabecalho do HUD
        shapeRenderer.setColor(0.18f, 0.26f, 0.44f, 1.0f);
        shapeRenderer.rect(areaHud.x, areaHud.y + areaHud.height - faixaTopo, areaHud.width, faixaTopo);

        // Fundo do painel de controles de toque
        shapeRenderer.setColor(0.09f, 0.11f, 0.19f, 1.0f);
        shapeRenderer.rect(areaControles.x, areaControles.y, areaControles.width, areaControles.height);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(0.32f, 0.48f, 0.75f, 1.0f);
        shapeRenderer.rect(areaHud.x, areaHud.y, areaHud.width, areaHud.height);
        shapeRenderer.rect(areaControles.x, areaControles.y, areaControles.width, areaControles.height);
        shapeRenderer.end();
    }

    private void desenharTabuleiroComSprites(Missao missao, int limite, int totalCelulas,
                                             float origemX, float origemY, float tamanhoCelula) {
        Texture texTerreno = geradorSprites.getTerreno();
        Texture texBase = geradorSprites.getBaseResgate();
        Texture texPassageiro = geradorSprites.getPassageiro();
        Texture texPerigo = geradorSprites.getPerigo();
        Texture texNave = geradorSprites.getNave();

        spriteBatch.begin();

        // 1. Células do terreno marciano
        for (int x = -limite; x <= limite; x++) {
            for (int y = -limite; y <= limite; y++) {
                float cx = paraTelaX(x, limite, origemX, tamanhoCelula);
                float cy = paraTelaY(y, limite, origemY, tamanhoCelula);
                spriteBatch.draw(texTerreno, cx, cy, tamanhoCelula, tamanhoCelula);
            }
        }

        // 2. Base de resgate em (0, 0)
        float baseX = paraTelaX(0, limite, origemX, tamanhoCelula);
        float baseY = paraTelaY(0, limite, origemY, tamanhoCelula);
        spriteBatch.draw(texBase, baseX, baseY, tamanhoCelula, tamanhoCelula);

        // 3. Passageiros aguardando resgate
        for (Passageiro passageiro : missao.getPassageiros()) {
            float px = paraTelaX(passageiro.getX(), limite, origemX, tamanhoCelula);
            float py = paraTelaY(passageiro.getY(), limite, origemY, tamanhoCelula);
            spriteBatch.draw(texPassageiro, px, py, tamanhoCelula, tamanhoCelula);
        }

        // 4. Perigos marcianos
        for (Perigo perigo : missao.getPerigos()) {
            float ax = paraTelaX(perigo.getX(), limite, origemX, tamanhoCelula);
            float ay = paraTelaY(perigo.getY(), limite, origemY, tamanhoCelula);
            spriteBatch.draw(texPerigo, ax, ay, tamanhoCelula, tamanhoCelula);
        }

        // 5. Nave espacial
        Nave nave = missao.getNave();
        float nx = paraTelaX(nave.getX(), limite, origemX, tamanhoCelula);
        float ny = paraTelaY(nave.getY(), limite, origemY, tamanhoCelula);
        spriteBatch.draw(texNave, nx, ny, tamanhoCelula, tamanhoCelula);

        spriteBatch.end();
    }

    private void desenharEfeitoVisualTabuleiro(float origemX, float origemY, float tamanhoGrade) {
        if (!feedback.temEfeitoAtivo()) {
            return;
        }
        TipoEfeitoVisual efeito = feedback.getEfeitoAtual();
        float intensidade = feedback.getIntensidadeEfeito();

        Color corBorda = switch (efeito) {
            case COLISAO -> new Color(1.0f, 0.25f, 0.15f, intensidade);
            case EMBARQUE -> new Color(1.0f, 0.85f, 0.20f, intensidade);
            case RESGATE -> new Color(0.25f, 0.98f, 0.55f, intensidade);
            default -> Color.CLEAR;
        };

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(corBorda);
        for (int i = 0; i < 4; i++) {
            float offset = i * 1.5f;
            shapeRenderer.rect(origemX - offset, origemY - offset,
                    tamanhoGrade + offset * 2f, tamanhoGrade + offset * 2f);
        }
        shapeRenderer.end();
    }

    private void desenharHudTexto(Missao missao, Rectangle areaHud, boolean retrato) {
        Nave nave = missao.getNave();
        float textoX = areaHud.x + 12f;
        float larguraTexto = Math.max(80f, areaHud.width - 24f);
        float topoY = areaHud.y + areaHud.height - 8f;

        spriteBatch.begin();
        if (retrato || areaHud.height < 230f) {
            float passo = Math.max(16f, (areaHud.height - 16f) / 4.5f);
            float y = topoY;
            font.setColor(0.55f, 0.88f, 1.0f, 1.0f);
            font.draw(spriteBatch, "MISSAO MARTE | " + sessao.getDificuldade() + " | " + sessao.getDuracaoSegundos() + "s",
                    textoX, y, larguraTexto, Align.left, false);
            y -= passo * 1.2f;
            font.setColor(Color.WHITE);
            font.draw(spriteBatch, "Pts: " + sessao.getPontos() + " | Vidas: " + nave.getVidas()
                    + " | Mov: " + sessao.getMovimentos() + " | Perigos: " + sessao.getPassosDosPerigos()
                    + " passo(s)", textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.draw(spriteBatch, "A bordo: " + missao.getABordo() + "/" + nave.getCapacidade()
                    + " | Entregues: " + missao.getEntregues() + "/" + missao.getTotal()
                    + " | Pos: (" + nave.getX() + "," + nave.getY() + ")", textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.setColor(corParaAviso(sessao.getAviso()));
            font.draw(spriteBatch, "Aviso: " + descreverAviso(sessao.getAviso()),
                    textoX, y, larguraTexto, Align.left, false);
        } else {
            float y = topoY;
            float passo = Math.min(20f, Math.max(15f, (areaHud.height - 20f) / 18.5f));

            font.setColor(0.55f, 0.88f, 1.0f, 1.0f);
            font.draw(spriteBatch, "TELEMETRIA - MISSAO MARTE", textoX, y, larguraTexto, Align.left, false);

            y -= passo * 1.6f;
            font.setColor(Color.WHITE);
            font.draw(spriteBatch, "Dificuldade: " + sessao.getDificuldade(), textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.draw(spriteBatch, "Pontuacao: " + sessao.getPontos(), textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.draw(spriteBatch, "Vidas restantes: " + nave.getVidas(), textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.draw(spriteBatch, "Movimentos: " + sessao.getMovimentos(), textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.draw(spriteBatch, "Ritmo dos perigos: " + sessao.getPassosDosPerigos() + " passo(s)", textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.draw(spriteBatch, "Tempo decorrido: " + sessao.getDuracaoSegundos() + " s", textoX, y, larguraTexto, Align.left, false);

            y -= passo * 1.25f;
            font.setColor(0.95f, 0.85f, 0.35f, 1.0f);
            font.draw(spriteBatch, "PASSAGEIROS", textoX, y, larguraTexto, Align.left, false);
            font.setColor(Color.WHITE);
            y -= passo;
            font.draw(spriteBatch, "A bordo: " + missao.getABordo() + " / " + nave.getCapacidade(), textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.draw(spriteBatch, "Entregues: " + missao.getEntregues() + " / " + missao.getTotal(), textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.draw(spriteBatch, "Posicao nave: (" + nave.getX() + ", " + nave.getY() + ")", textoX, y, larguraTexto, Align.left, false);

            y -= passo * 1.25f;
            font.setColor(0.55f, 0.88f, 1.0f, 1.0f);
            font.draw(spriteBatch, "STATUS DO SISTEMA", textoX, y, larguraTexto, Align.left, false);
            y -= passo;
            font.setColor(corParaAviso(sessao.getAviso()));
            font.draw(spriteBatch, "Aviso: " + descreverAviso(sessao.getAviso()), textoX, y, larguraTexto, Align.left, false);

            if (areaHud.height >= 340f) {
                y -= passo * 1.3f;
                font.setColor(0.75f, 0.82f, 0.92f, 1.0f);
                font.draw(spriteBatch, "LEGENDA DE SPRITES", textoX, y, larguraTexto, Align.left, false);
                y -= passo * 0.9f;
                font.draw(spriteBatch, "- Foguete: Nave | H: Base (0,0)", textoX, y, larguraTexto, Align.left, false);
                y -= passo * 0.9f;
                font.draw(spriteBatch, "- Astronauta: Passageiro | Rocha: Perigo", textoX, y, larguraTexto, Align.left, false);
            }
        }

        font.setColor(Color.WHITE);
        spriteBatch.end();
    }

    private Color corParaAviso(Aviso aviso) {
        if (aviso == null) {
            return Color.WHITE;
        }
        return switch (aviso) {
            case COLISAO -> new Color(1.0f, 0.38f, 0.35f, 1.0f);
            case ENTREGA, EMBARQUE -> new Color(0.40f, 0.98f, 0.58f, 1.0f);
            case NAVE_CHEIA, SEM_PASSAGEIRO, COMANDO_INVALIDO -> new Color(1.0f, 0.84f, 0.32f, 1.0f);
            case NENHUM -> Color.WHITE;
        };
    }

    private float paraTelaX(int xDominio, int limite, float origemX, float tamanhoCelula) {
        int coluna = xDominio + limite;
        return origemX + coluna * tamanhoCelula;
    }

    private float paraTelaY(int yDominio, int limite, float origemY, float tamanhoCelula) {
        int linhaInvertida = limite - yDominio;
        return origemY + linhaInvertida * tamanhoCelula;
    }

    @Override
    public void resize(int width, int height) {
        atualizarLayoutToque(width, height);
    }

    @Override
    public void pause() {
        pausar();
    }

    @Override
    public void resume() {
        if (Gdx.input != null) {
            Gdx.input.setCatchKey(Input.Keys.BACK, true);
            Gdx.input.setInputProcessor(entradaCombinada);
        }
    }

    @Override
    public void hide() {
        limparInputProcessor();
    }

    @Override
    public void dispose() {
        descartada = true;
        limparInputProcessor();
        if (descartarAudioNoDispose && feedback.getAudio() != null) {
            feedback.getAudio().dispose();
        }
        if (geradorSprites != null) {
            geradorSprites.dispose();
            geradorSprites = null;
        }
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
            shapeRenderer = null;
        }
        if (spriteBatch != null) {
            spriteBatch.dispose();
            spriteBatch = null;
        }
        if (font != null) {
            font.dispose();
            font = null;
        }
    }

    private void limparInputProcessor() {
        if (Gdx.input != null && Gdx.input.getInputProcessor() == entradaCombinada) {
            Gdx.input.setInputProcessor(null);
        }
    }
}
