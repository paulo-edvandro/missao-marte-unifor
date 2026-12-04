package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.dominio.Projetil;
import missaomarte.dominio.TipoPassageiro;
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
    private float tempoVisual;
    private float tempoAviso;
    private float naveVisualX = Float.NaN;
    private float naveVisualY = Float.NaN;
    private float anguloNave;
    private static final float RASTRO_DURACAO = .45f;
    private final float[] rastroX = new float[14];
    private final float[] rastroY = new float[14];
    private final float[] rastroIdade = new float[14];
    private int rastroIndice;
    private final Map<Perigo, float[]> posicoesDosPerigos = new IdentityHashMap<>();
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
        this.controleTeclado = new ControleTeclado(this::receberComandoDoJogador);
        this.painelToque = new PainelToque<>();
        this.controleToque = new ControleToque<>(this.painelToque, this::receberComandoDoJogador, () -> this.alturaTela);
        this.painelPausa = new PainelToque<>();
        this.controleToquePausa = new ControleToque<>(this.painelPausa, this::executarAcaoPausa, () -> this.alturaTela);
        this.controleCicloDeVida = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.P || keycode == Input.Keys.ESCAPE) {
                    alternarPausa();
                    return true;
                }
                if (pausada) {
                    if (keycode == Input.Keys.ENTER || keycode == Input.Keys.SPACE) {
                        retomar();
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

    private void receberComandoDoJogador(Acao acao) {
        if (acao == Acao.ABANDONAR) {
            pausar();
            return;
        }
        encaminharAcao(acao);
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
        if (acao != null) {
            switch (acao) {
                case CIMA -> anguloNave = 0;
                case BAIXO -> anguloNave = 180;
                case ESQUERDA -> anguloNave = 90;
                case DIREITA -> anguloNave = -90;
                default -> { }
            }
        }
        feedback.registrarAntesDaAcao();
        sessao.executar(acao);
        feedback.reagirAposAcao();
        tempoAviso = sessao.getAviso() == Aviso.NENHUM ? 0 : 2.5f;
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
                font = ArteInterface.fonte(32);
                font.getRegion().getTexture().setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Linear, com.badlogic.gdx.graphics.Texture.TextureFilter.Linear);
                font.setColor(Color.WHITE);
            }
        }
        if (Gdx.input != null) {
            Gdx.input.setCatchKey(Input.Keys.BACK, true);
            Gdx.input.setInputProcessor(entradaCombinada);
        }
    }

    public boolean atualizarSimulacao(float delta) {
        if (pausada || sessao.getSituacao() != Situacao.EM_ANDAMENTO) {
            return false;
        }
        float dt = Math.min(Math.max(delta, 0f), 0.1f);
        if (dt <= 0f) {
            return false;
        }
        feedback.registrarAntesDaAcao();
        boolean houveTick = sessao.atualizar(dt);
        if (houveTick) {
            boolean houveColisao = feedback.reagirAposTick();
            if (houveColisao) {
                tempoAviso = 2.5f;
            }
            verificarEncerramento();
        }
        return houveTick;
    }

    @Override
    public void render(float delta) {
        if (!pausada) {
            atualizarSimulacao(delta);
            if (descartada) {
                return;
            }
            feedback.atualizar(delta);
            tempoAviso = Math.max(0, tempoAviso-delta);
            tempoVisual += Math.min(delta, .05f);
            Nave alvo = sessao.getMissao().getNave();
            if (Float.isNaN(naveVisualX)) { naveVisualX = alvo.getX(); naveVisualY = alvo.getY(); }
            float fator = 1 - (float)Math.exp(-Math.min(delta, .1f)*18);
            naveVisualX += (alvo.getX()-naveVisualX)*fator;
            naveVisualY += (alvo.getY()-naveVisualY)*fator;
            atualizarRastro(delta);
            for (Perigo perigo : sessao.getMissao().getPerigos()) {
                float[] visual = posicoesDosPerigos.get(perigo);
                if (visual == null) {
                    visual = new float[]{perigo.getX(), perigo.getY()};
                    posicoesDosPerigos.put(perigo, visual);
                }
                visual[0] += (perigo.getX()-visual[0])*fator;
                visual[1] += (perigo.getY()-visual[1])*fator;
            }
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

        VisualMarte.fundo(shapeRenderer, larguraTela, alturaTela, tempoVisual, false);
        Rectangle areaTabuleiro = layoutAtual.getAreaTabuleiro();
        Rectangle areaHud = layoutAtual.getAreaHud();
        Rectangle areaControles = layoutAtual.getAreaControles();
        float tamanhoGrade = areaTabuleiro.width;
        float tamanhoCelula = tamanhoGrade / totalCelulas;
        float origemX = areaTabuleiro.x + feedback.getDeslocamentoTremorX();
        float origemY = areaTabuleiro.y + feedback.getDeslocamentoTremorY();

        desenharMolduras(origemX, origemY, tamanhoGrade, areaHud, areaControles);
        desenharTabuleiroComSprites(missao, limite, totalCelulas, origemX, origemY, tamanhoCelula);
        desenharProjeteis(missao, limite, origemX, origemY, tamanhoGrade, tamanhoCelula);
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
            float alturaHud = Math.max(102f, Math.min(140f, altura * 0.17f));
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
        painelPausa.adicionar(AcaoPausa.RETOMAR, "RETOMAR PARTIDA", xBtn, centroY - 82f, largBtn, altBtn, PainelToque.COR_DESTAQUE);
        painelPausa.adicionar(AcaoPausa.ABANDONAR, "ABANDONAR MISSAO", xBtn, centroY - 82f - altBtn - gap, largBtn, altBtn, PainelToque.COR_PERIGO);
    }

    private void desenharSobreposicaoPausa() {
        float largCaixa = Math.min(320f, larguraTela - 24f);
        float altCaixa = Math.min(350f, alturaTela-24f);
        float caixaX = (larguraTela - largCaixa) / 2f;
        float caixaY = (alturaTela - altCaixa) / 2f - 10f;

        Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(com.badlogic.gdx.graphics.GL20.GL_SRC_ALPHA, com.badlogic.gdx.graphics.GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, .72f);
        shapeRenderer.rect(0, 0, larguraTela, alturaTela);
        shapeRenderer.end();
        Gdx.gl.glDisable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(0.06f, 0.08f, 0.16f, 1f);
        shapeRenderer.rect(caixaX, caixaY, largCaixa, altCaixa);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(0.55f, 0.85f, 1.0f, 1.0f);
        shapeRenderer.rect(caixaX, caixaY, largCaixa, altCaixa);
        shapeRenderer.end();

        spriteBatch.begin();
        font.setColor(1.0f, 0.92f, 0.40f, 1.0f);
        font.draw(spriteBatch, "PARTIDA PAUSADA", caixaX, caixaY + altCaixa - 16f, largCaixa, Align.center, false);
        VisualMarte.texto(spriteBatch,font,"COMO RESGATAR",caixaX+20,caixaY+altCaixa-46,largCaixa-40,.88f,VisualMarte.MENTA);
        VisualMarte.texto(spriteBatch,font,"1. Va ate a tripulacao e use Espaco/EMBARCAR.\n2. Volte ao H central para entregar.\nWASD / setas / D-pad: pilotar | P / Esc: pausa",caixaX+20,caixaY+altCaixa-68,largCaixa-40,.85f,VisualMarte.TEXTO);
        float yLegendaPausa = Math.max(alturaTela / 2f - 30f, caixaY + altCaixa - 170f);
        desenharLegendaHorizontal(sessao.getMissao(), caixaX + 18f, yLegendaPausa, largCaixa - 36f, 18f, false);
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
        painelToque.adicionar(Acao.ABANDONAR, "PAUSAR", acaoX, acaoBaseY, acaoLarg, acaoAlt, PainelToque.COR_PADRAO);
    }

    private void desenharMolduras(float origemX, float origemY, float tamanhoGrade,
                                  Rectangle areaHud, Rectangle areaControles) {
        float faixaTopo = Math.min(28f, areaHud.height * 0.30f);

        shapeRenderer.begin(ShapeType.Filled);
        // Sombra / moldura externa do tabuleiro
        shapeRenderer.setColor(0.20f, 0.10f, 0.08f, 1.0f);
        shapeRenderer.rect(origemX - 4f, origemY - 4f, tamanhoGrade + 8f, tamanhoGrade + 8f);

        // Fundo do painel de telemetria (HUD)
        shapeRenderer.setColor(0.065f, 0.105f, 0.14f, 1.0f);
        shapeRenderer.rect(areaHud.x, areaHud.y, areaHud.width, areaHud.height);

        // Faixa de cabecalho do HUD
        shapeRenderer.setColor(0.12f, 0.25f, 0.28f, 1.0f);
        shapeRenderer.rect(areaHud.x, areaHud.y + areaHud.height - faixaTopo, areaHud.width, faixaTopo);

        // Fundo do painel de controles de toque
        shapeRenderer.setColor(0.09f, 0.11f, 0.19f, 1.0f);
        shapeRenderer.rect(areaControles.x, areaControles.y, areaControles.width, areaControles.height);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(0.22f, 0.36f, 0.40f, 1.0f);
        shapeRenderer.rect(areaHud.x, areaHud.y, areaHud.width, areaHud.height);
        shapeRenderer.rect(areaControles.x, areaControles.y, areaControles.width, areaControles.height);
        shapeRenderer.end();
    }

    private void desenharTabuleiroComSprites(Missao missao, int limite, int totalCelulas,
                                             float origemX, float origemY, float tamanhoCelula) {
        Texture texTerreno = geradorSprites.getTerreno();
        Texture texBase = geradorSprites.getBaseResgate();
        Texture texPerigo = geradorSprites.getPerigo();
        Texture texNave = geradorSprites.getNave();

        spriteBatch.begin();

        desenharPiso(texTerreno, origemX, origemY, totalCelulas, tamanhoCelula);
        spriteBatch.end();

        // profundidade: xadrez do piso, celula atual da nave, sombras e rastro do motor
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        float naveSombraX = Float.isNaN(naveVisualX) ? missao.getNave().getX() : naveVisualX;
        float naveSombraY = Float.isNaN(naveVisualY) ? missao.getNave().getY() : naveVisualY;
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(1f, .93f, .86f, .02f);
        for (int i=0;i<totalCelulas;i++) for (int j=0;j<totalCelulas;j++) {
            if (((i+j)&1)==0) {
                shapeRenderer.rect(origemX+i*tamanhoCelula, origemY+j*tamanhoCelula, tamanhoCelula, tamanhoCelula);
            }
        }
        shapeRenderer.setColor(VisualMarte.MENTA.r, VisualMarte.MENTA.g, VisualMarte.MENTA.b, .13f);
        shapeRenderer.rect(origemX+(naveSombraX+limite)*tamanhoCelula, origemY+(limite-naveSombraY)*tamanhoCelula,
                tamanhoCelula, tamanhoCelula);
        desenharRastro(origemX, origemY, limite, tamanhoCelula);
        desenharSombra(origemX, origemY, limite, tamanhoCelula, 0, 0);
        for (Passageiro passageiro : missao.getPassageiros()) {
            desenharSombra(origemX, origemY, limite, tamanhoCelula, passageiro.getX(), passageiro.getY());
        }
        for (Perigo perigo : missao.getPerigos()) {
            float[] visual = posicoesDosPerigos.get(perigo);
            desenharSombra(origemX, origemY, limite, tamanhoCelula,
                    visual == null ? perigo.getX() : visual[0],
                    visual == null ? perigo.getY() : visual[1]);
        }
        desenharSombra(origemX, origemY, limite, tamanhoCelula, naveSombraX, naveSombraY);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(.48f, .29f, .22f, 1);
        for (int i=0; i<=totalCelulas; i++) {
            float offset = i*tamanhoCelula;
            shapeRenderer.line(origemX+offset,origemY,origemX+offset,origemY+totalCelulas*tamanhoCelula);
            shapeRenderer.line(origemX,origemY+offset,origemX+totalCelulas*tamanhoCelula,origemY+offset);
        }
        // Sinalizadores pulsantes com cor distinta por perfil localizam alvos sem esconder a grade.
        for (Passageiro passageiro : missao.getPassageiros()) {
            shapeRenderer.setColor(VisualMarte.corDoPassageiro(passageiro.getTipo()));
            float px=paraTelaX(passageiro.getX(),limite,origemX,tamanhoCelula)+tamanhoCelula/2;
            float py=paraTelaY(passageiro.getY(),limite,origemY,tamanhoCelula)+tamanhoCelula/2;
            float raio=tamanhoCelula*(.37f+.04f*(float)Math.sin(tempoVisual*3));
            shapeRenderer.circle(px,py,raio,32);
        }
        shapeRenderer.setColor(.92f,.33f,.28f,1);
        for (Perigo perigo : missao.getPerigos()) {
            float[] visual = posicoesDosPerigos.get(perigo);
            float vx = visual == null ? perigo.getX() : visual[0];
            float vy = visual == null ? perigo.getY() : visual[1];
            float px = origemX + (vx + limite) * tamanhoCelula + tamanhoCelula / 2;
            float py = origemY + (limite - vy) * tamanhoCelula + tamanhoCelula / 2;
            shapeRenderer.circle(px, py, tamanhoCelula * .32f, 28);
        }
        Passageiro alvo = passageiroMaisProximo();
        if (precisaRetornar() || alvo != null) {
            float ax=paraTelaX(precisaRetornar()?0:alvo.getX(),limite,origemX,tamanhoCelula)+2;
            float ay=paraTelaY(precisaRetornar()?0:alvo.getY(),limite,origemY,tamanhoCelula)+2;
            float lado=tamanhoCelula-4, canto=lado*.23f;
            shapeRenderer.setColor(VisualMarte.MENTA);
            for(int i=0;i<2;i++) for(int j=0;j<2;j++) {
                float cx=ax+i*lado, cy=ay+j*lado;
                shapeRenderer.line(cx,cy,cx+(i==0?canto:-canto),cy);
                shapeRenderer.line(cx,cy,cx,cy+(j==0?canto:-canto));
            }
        }
        shapeRenderer.end();
        spriteBatch.begin();
        // 2. Base de resgate em (0, 0)
        float baseX = paraTelaX(0, limite, origemX, tamanhoCelula);
        float baseY = paraTelaY(0, limite, origemY, tamanhoCelula);
        spriteBatch.draw(texBase, baseX, baseY, tamanhoCelula, tamanhoCelula);

        // 3. Passageiros aguardando resgate (sprite distinto por profissao)
        for (Passageiro passageiro : missao.getPassageiros()) {
            Texture texPassageiro = geradorSprites.getPassageiro(passageiro.getTipo());
            float px = paraTelaX(passageiro.getX(), limite, origemX, tamanhoCelula);
            float py = paraTelaY(passageiro.getY(), limite, origemY, tamanhoCelula);
            spriteBatch.draw(texPassageiro, px, py, tamanhoCelula, tamanhoCelula);
        }

        // 4. Perigos marcianos
        for (Perigo perigo : missao.getPerigos()) {
            float[] visual = posicoesDosPerigos.get(perigo);
            float ax = origemX + ((visual == null ? perigo.getX() : visual[0])+limite)*tamanhoCelula;
            float ay = origemY + (limite-(visual == null ? perigo.getY() : visual[1]))*tamanhoCelula;
            spriteBatch.draw(texPerigo, ax, ay, tamanhoCelula, tamanhoCelula);
        }

        // 5. Nave espacial
        Nave nave = missao.getNave();
        float vx = Float.isNaN(naveVisualX) ? nave.getX() : naveVisualX;
        float vy = Float.isNaN(naveVisualY) ? nave.getY() : naveVisualY;
        float nx = origemX + (vx+limite)*tamanhoCelula;
        float ny = origemY + (limite-vy)*tamanhoCelula;
        spriteBatch.draw(texNave, nx, ny, tamanhoCelula/2, tamanhoCelula/2,
                tamanhoCelula, tamanhoCelula, 1, 1, anguloNave, 0, 0,
                texNave.getWidth(),texNave.getHeight(),false,false);

        spriteBatch.end();
    }

    private void desenharProjeteis(Missao missao, int limite, float origemX, float origemY,
                                   float tamanhoGrade, float tamanhoCelula) {
        if (missao.getProjeteis().isEmpty()) {
            return;
        }
        float maxX = origemX + tamanhoGrade;
        float maxY = origemY + tamanhoGrade;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeType.Filled);

        for (Projetil projetil : missao.getProjeteis()) {
            float px = origemX + (projetil.getX() + limite + 0.5f) * tamanhoCelula;
            float py = origemY + (limite - projetil.getY() + 0.5f) * tamanhoCelula;
            if (px < origemX || px > maxX || py < origemY || py > maxY) {
                continue;
            }

            float dirTelaX = projetil.getVx();
            float dirTelaY = -projetil.getVy();
            float norma = (float) Math.hypot(dirTelaX, dirTelaY);
            if (norma > 1e-4f) {
                float ux = dirTelaX / norma;
                float uy = dirTelaY / norma;
                for (int passo = 3; passo >= 1; passo--) {
                    float rx = px - ux * tamanhoCelula * 0.14f * passo;
                    float ry = py - uy * tamanhoCelula * 0.14f * passo;
                    float raioRastro = Math.max(1.5f, tamanhoCelula * (0.14f - 0.025f * passo));
                    if (rx - raioRastro >= origemX && rx + raioRastro <= maxX
                            && ry - raioRastro >= origemY && ry + raioRastro <= maxY) {
                        float alpha = 0.62f - 0.15f * passo;
                        shapeRenderer.setColor(
                                VisualMarte.PROJETIL_RASTRO.r,
                                VisualMarte.PROJETIL_RASTRO.g,
                                VisualMarte.PROJETIL_RASTRO.b,
                                alpha);
                        shapeRenderer.circle(rx, ry, raioRastro, 14);
                    }
                }
            }

            float margemBorda = Math.min(Math.min(px - origemX, maxX - px), Math.min(py - origemY, maxY - py));
            float raioHalo = Math.min(margemBorda, Math.max(3f, tamanhoCelula * 0.24f));
            float raioMedio = Math.min(margemBorda, Math.max(2.2f, tamanhoCelula * 0.14f));
            float raioNucleo = Math.min(margemBorda, Math.max(1.5f, tamanhoCelula * 0.08f));

            if (raioHalo > 0.5f) {
                shapeRenderer.setColor(VisualMarte.PROJETIL_HALO.r, VisualMarte.PROJETIL_HALO.g, VisualMarte.PROJETIL_HALO.b, 0.36f);
                shapeRenderer.circle(px, py, raioHalo, 18);
            }
            if (raioMedio > 0.5f) {
                shapeRenderer.setColor(VisualMarte.PROJETIL_HALO.r, VisualMarte.PROJETIL_HALO.g, VisualMarte.PROJETIL_HALO.b, 0.88f);
                shapeRenderer.circle(px, py, raioMedio, 16);
            }
            if (raioNucleo > 0.5f) {
                shapeRenderer.setColor(VisualMarte.PROJETIL_NUCLEO.r, VisualMarte.PROJETIL_NUCLEO.g, VisualMarte.PROJETIL_NUCLEO.b, 1.0f);
                shapeRenderer.circle(px, py, raioNucleo, 12);
            }
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void desenharPiso(Texture texTerreno, float origemX, float origemY, int totalCelulas,
                              float tamanhoCelula) {
        for (int i=0;i<totalCelulas;i++) for (int j=0;j<totalCelulas;j++) {
            float tom = 1f + (((i*7+j*13)%5)-2)*.014f;
            spriteBatch.setColor(tom*.99f, tom*.97f, tom*.96f, 1f);
            spriteBatch.draw(texTerreno, origemX+i*tamanhoCelula, origemY+j*tamanhoCelula,
                    tamanhoCelula, tamanhoCelula, 0, 0, texTerreno.getWidth(), texTerreno.getHeight(),
                    ((i+j)&1)==0, ((i*3+j)&1)==0);
        }
        spriteBatch.setColor(Color.WHITE);
    }

    private void desenharSombra(float origemX, float origemY, int limite, float tamanhoCelula,
                                float celulaX, float celulaY) {
        float cx = origemX + (celulaX+limite)*tamanhoCelula + tamanhoCelula/2f;
        float cy = origemY + (limite-celulaY)*tamanhoCelula + tamanhoCelula*.33f;
        shapeRenderer.setColor(0f, 0f, 0f, .26f);
        shapeRenderer.ellipse(cx-tamanhoCelula*.30f, cy-tamanhoCelula*.11f,
                tamanhoCelula*.60f, tamanhoCelula*.22f, 18);
    }

    private void desenharRastro(float origemX, float origemY, int limite, float tamanhoCelula) {
        for (int i=0;i<rastroIdade.length;i++) {
            float forca = rastroIdade[i]/RASTRO_DURACAO;
            if (forca <= 0) {
                continue;
            }
            float cx = origemX + (rastroX[i]+limite)*tamanhoCelula + tamanhoCelula/2f;
            float cy = origemY + (limite-rastroY[i])*tamanhoCelula + tamanhoCelula/2f;
            shapeRenderer.setColor(.10f+.33f*forca, .16f+.73f*forca, .20f+.60f*forca, .42f*forca);
            shapeRenderer.circle(cx, cy, tamanhoCelula*.17f*forca, 14);
        }
    }

    private void atualizarRastro(float delta) {
        for (int i=0;i<rastroIdade.length;i++) {
            rastroIdade[i] = Math.max(0f, rastroIdade[i]-delta);
        }
        if (Float.isNaN(naveVisualX) || Float.isNaN(naveVisualY)) {
            return;
        }
        float dx = naveVisualX-rastroX[rastroIndice];
        float dy = naveVisualY-rastroY[rastroIndice];
        if (rastroIdade[rastroIndice] <= 0f || dx*dx+dy*dy > .09f) {
            rastroIndice = (rastroIndice+1) % rastroIdade.length;
            rastroX[rastroIndice] = naveVisualX;
            rastroY[rastroIndice] = naveVisualY;
            rastroIdade[rastroIndice] = RASTRO_DURACAO;
        }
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
        // Pequena explosao radial acompanha o resgate, embarque ou impacto.
        float celula=tamanhoGrade/(sessao.getMissao().getLimite()*2+1);
        float cx=paraTelaX(sessao.getMissao().getNave().getX(),sessao.getMissao().getLimite(),origemX,celula)+celula/2;
        float cy=paraTelaY(sessao.getMissao().getNave().getY(),sessao.getMissao().getLimite(),origemY,celula)+celula/2;
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(corBorda.r,corBorda.g,corBorda.b,1);
        for(int i=0;i<14;i++) {
            float angulo=i*6.283185f/14;
            float raio=celula*(1-intensidade)*.9f;
            float px=cx+(float)Math.cos(angulo)*raio, py=cy+(float)Math.sin(angulo)*raio;
            if(px>=origemX && px<=origemX+tamanhoGrade && py>=origemY && py<=origemY+tamanhoGrade)
                shapeRenderer.circle(px,py,Math.max(.5f,3*intensidade),8);
        }
        shapeRenderer.end();
    }

    private boolean precisaRetornar() {
        Missao m=sessao.getMissao();
        return m.getABordo() >= m.getNave().getCapacidade() || (m.getPassageiros().isEmpty() && m.getABordo()>0);
    }

    private Passageiro passageiroMaisProximo() {
        Missao m=sessao.getMissao();
        Nave n=m.getNave();
        Passageiro alvo=null;
        int distancia=Integer.MAX_VALUE;
        for(Passageiro p:m.getPassageiros()) {
            int atual=Math.abs(p.getX()-n.getX())+Math.abs(p.getY()-n.getY());
            if(atual<distancia) { distancia=atual; alvo=p; }
        }
        return alvo;
    }

    /** Dica contextual usa o mesmo alvo destacado no mapa. Distancia sem prever perigos. */
    public String objetivoAtual() {
        Nave n=sessao.getMissao().getNave();
        if(precisaRetornar())
            return "Volte a base: " + (Math.abs(n.getX())+Math.abs(n.getY())) + " passos para desembarcar.";
        Passageiro alvo=passageiroMaisProximo();
        if(alvo==null) return "Resgate concluido.";
        int distancia=Math.abs(alvo.getX()-n.getX())+Math.abs(alvo.getY()-n.getY());
        String perfil = alvo.getTipo().getRotulo();
        if(distancia==0) return perfil + " (" + alvo.getNome() + ") localizado! Espaco ou EMBARCAR.";
        return "Encontre " + perfil + " (" + alvo.getNome() + "): " + distancia + " passo(s).";
    }

    private void desenharHudTexto(Missao missao, Rectangle areaHud, boolean retrato) {
        Nave nave = missao.getNave();
        float x=areaHud.x+16, w=areaHud.width-32, y=areaHud.y+areaHud.height-14;
        boolean compacto = retrato || areaHud.height<330;
        if (!compacto) {
            shapeRenderer.begin(ShapeType.Filled);
            shapeRenderer.setColor(.14f,.23f,.28f,1);
            shapeRenderer.rect(x,y-114,w,9);
            shapeRenderer.setColor(VisualMarte.MENTA);
            shapeRenderer.rect(x,y-114,w*missao.getEntregues()/Math.max(1,missao.getTotal()),9);
            for(int i=0;i<nave.getCapacidade();i++) {
                shapeRenderer.setColor(i<missao.getABordo()?VisualMarte.LARANJA:Color.valueOf("344752"));
                shapeRenderer.rect(x+i*32,y-168,26,14);
            }
            shapeRenderer.end();
        }
        spriteBatch.begin();
        VisualMarte.texto(spriteBatch,font,"ARES-07 / RESGATE",x,y,w,compacto?.9f:1,VisualMarte.MENTA);
        if (compacto) {
            VisualMarte.texto(spriteBatch,font,"RESGATES "+missao.getEntregues()+"/"+missao.getTotal()
                    +"   |   VIDAS "+nave.getVidas()+"   |   "+sessao.getPontos()+" PTS",x,y-22,w,.85f,VisualMarte.TEXTO);
            VisualMarte.texto(spriteBatch,font,"A bordo "+missao.getABordo()+"/"+nave.getCapacidade()+"  |  "+sessao.getMovimentos()+" turnos",x,y-40,w,.85f,VisualMarte.LARANJA);
            VisualMarte.texto(spriteBatch,font,tempoAviso>0?descreverAviso(sessao.getAviso()):objetivoAtual(),x,y-58,w,.8f,tempoAviso>0?corParaAviso(sessao.getAviso()):VisualMarte.SUAVE);
            if (areaHud.height >= 118f) {
                desenharLegendaHorizontal(missao, x, areaHud.y + 6f, w, 14f, true);
            }
        } else {
            VisualMarte.texto(spriteBatch,font,"TRAGA TODOS\nPARA CASA.",x,y-34,w,1.48f,VisualMarte.TEXTO);
            VisualMarte.texto(spriteBatch,font,missao.getEntregues()+" / "+missao.getTotal()+"  TRIPULANTES SALVOS",x,y-92,w,1,VisualMarte.MENTA);
            VisualMarte.texto(spriteBatch,font,"CABINE  /  "+missao.getABordo()+" de "+nave.getCapacidade(),x,y-134,w,1,VisualMarte.SUAVE);
            VisualMarte.texto(spriteBatch,font,"VIDAS  "+nave.getVidas()+"     PONTOS  "+sessao.getPontos(),x,y-190,w,1.3f,VisualMarte.TEXTO);
            VisualMarte.texto(spriteBatch,font,sessao.getDificuldade()+"  /  TURNO "+sessao.getMovimentos()+"  /  "+sessao.getDuracaoSegundos()+"s",x,y-218,w,.9f,VisualMarte.SUAVE);
            VisualMarte.texto(spriteBatch,font,"PROXIMO OBJETIVO",x,y-250,w,.9f,VisualMarte.LARANJA);
            VisualMarte.texto(spriteBatch,font,objetivoAtual(),x,y-270,w,.98f,VisualMarte.TEXTO);
            if (areaHud.height >= 450f) {
                VisualMarte.texto(spriteBatch,font,descreverAviso(sessao.getAviso()),x,y-318,w,.95f,corParaAviso(sessao.getAviso()));
                String textoPerigos = sessao.getDificuldade().inimigosAtiram()
                        ? "Perigos avancam "+sessao.getPassosDosPerigos()+" passo(s) e disparam.\nA Base (H) protege contra tiros."
                        : "Perigos avancam "+sessao.getPassosDosPerigos()+" passo(s) em tempo real.\nNao fique parado na rota deles.";
                VisualMarte.texto(spriteBatch,font,textoPerigos,x,y-342,w,.88f,VisualMarte.SUAVE);
                desenharLegendaVertical(missao, x, y - 384f, w);
            } else {
                desenharLegendaHorizontal(missao, x, areaHud.y + 10f, w, 16f, true);
            }
            if (areaHud.height > 530f) {
                VisualMarte.texto(spriteBatch,font,"Mira verde: alvo sugerido\nWASD / SETAS  Pilotar\nESPACO  Embarcar    P / Esc  Pausar",x,areaHud.y+52,w,.88f,VisualMarte.MENTA);
            }
        }
        spriteBatch.end();
    }

    private void desenharLegendaVertical(Missao missao, float x, float topoY, float largura) {
        VisualMarte.texto(spriteBatch, font, "PERFIS DA TRIPULACAO", x, topoY, largura, 0.85f, VisualMarte.SUAVE);
        TipoPassageiro[] tipos = TipoPassageiro.values();
        float tamIcone = 18f;
        for (int i = 0; i < tipos.length; i++) {
            TipoPassageiro tipo = tipos[i];
            float itemY = topoY - 34f - i * 22f;
            Texture tex = geradorSprites != null ? geradorSprites.getPassageiro(tipo) : null;
            if (tex != null) {
                spriteBatch.draw(tex, x, itemY, tamIcone, tamIcone);
            }
            int restantes = contarRestantesPorTipo(missao, tipo);
            String texto = tipo.getRotulo() + " (" + restantes + " no mapa)";
            VisualMarte.texto(spriteBatch, font, texto, x + tamIcone + 8f, itemY + tamIcone - 2f,
                    Math.max(40f, largura - tamIcone - 8f), 0.88f, VisualMarte.corDoPassageiro(tipo));
        }
    }

    private void desenharLegendaHorizontal(Missao missao, float x, float baseY, float largura,
                                           float tamIcone, boolean incluirContagem) {
        TipoPassageiro[] tipos = TipoPassageiro.values();
        float larguraColuna = largura / tipos.length;
        float escala = tamIcone <= 14f ? 0.72f : 0.78f;
        for (int i = 0; i < tipos.length; i++) {
            TipoPassageiro tipo = tipos[i];
            float colX = x + i * larguraColuna;
            Texture tex = geradorSprites != null ? geradorSprites.getPassageiro(tipo) : null;
            if (tex != null) {
                spriteBatch.draw(tex, colX, baseY, tamIcone, tamIcone);
            }
            String rotulo = abreviarTipo(tipo);
            String texto = incluirContagem ? rotulo + " " + contarRestantesPorTipo(missao, tipo) : rotulo;
            VisualMarte.texto(spriteBatch, font, texto, colX + tamIcone + 4f, baseY + tamIcone - 1f,
                    Math.max(20f, larguraColuna - tamIcone - 6f), escala, VisualMarte.corDoPassageiro(tipo));
        }
    }

    private static int contarRestantesPorTipo(Missao missao, TipoPassageiro tipo) {
        int total = 0;
        for (Passageiro passageiro : missao.getPassageiros()) {
            if (passageiro.getTipo() == tipo) {
                total++;
            }
        }
        return total;
    }

    private static String abreviarTipo(TipoPassageiro tipo) {
        return switch (tipo) {
            case ASTRONAUTA -> "Ast.";
            case ENGENHEIRO -> "Eng.";
            case PROFESSOR -> "Prof.";
        };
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
