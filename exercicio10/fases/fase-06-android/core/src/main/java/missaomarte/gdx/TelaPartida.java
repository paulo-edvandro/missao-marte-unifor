package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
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
    private static final float MARGEM_GRADE = 36f;
    private static final float LARGURA_PAINEL = 270f;
    private static final float LARGURA_PADRAO = 800f;
    private static final float ALTURA_PADRAO = 600f;

    private final SessaoPartida sessao;
    private final Consumer<SessaoPartida> aoEncerrarPartida;
    private final ControleTeclado controleTeclado;
    private final PainelToque<Acao> painelToque;
    private final ControleToque<Acao> controleToque;
    private final InputMultiplexer entradaCombinada;
    private final FeedbackPartida feedback;
    private final boolean descartarAudioNoDispose;
    private float larguraTela = LARGURA_PADRAO;
    private float alturaTela = ALTURA_PADRAO;
    private GeradorSprites geradorSprites;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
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
        this.entradaCombinada = new InputMultiplexer(this.controleTeclado, this.controleToque);
        atualizarLayoutToque(this.larguraTela, this.alturaTela);
    }

    public void encaminharAcao(Acao acao) {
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
            Gdx.input.setInputProcessor(entradaCombinada);
        }
    }

    @Override
    public void render(float delta) {
        feedback.atualizar(delta);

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
        if (larguraAtual != larguraTela || alturaAtual != alturaTela) {
            atualizarLayoutToque(larguraAtual, alturaAtual);
        }
        float areaGradeDisp = Math.min(larguraAtual - LARGURA_PAINEL - MARGEM_GRADE * 2, alturaAtual - MARGEM_GRADE * 2);
        float tamanhoCelula = Math.max(16f, areaGradeDisp / totalCelulas);
        float tamanhoGrade = tamanhoCelula * totalCelulas;
        float origemBaseX = MARGEM_GRADE;
        float origemBaseY = (alturaAtual - tamanhoGrade) / 2f;
        float origemX = origemBaseX + feedback.getDeslocamentoTremorX();
        float origemY = origemBaseY + feedback.getDeslocamentoTremorY();
        float painelX = origemBaseX + tamanhoGrade + 24f;

        desenharMolduraHud(origemX, origemY, tamanhoGrade, painelX, larguraAtual - painelX - 24f, alturaAtual);
        desenharTabuleiroComSprites(missao, limite, totalCelulas, origemX, origemY, tamanhoCelula);
        desenharEfeitoVisualTabuleiro(origemX, origemY, tamanhoGrade);
        desenharHudTexto(missao, painelX + 16f, alturaAtual - MARGEM_GRADE - 14f);
        painelToque.desenhar(shapeRenderer, spriteBatch, font);
    }

    private void atualizarLayoutToque(float largura, float altura) {
        if (largura <= 0f || altura <= 0f) {
            return;
        }
        this.larguraTela = largura;
        this.alturaTela = altura;

        int totalCelulas = sessao.getMissao().getLimite() * 2 + 1;
        float areaGradeDisp = Math.min(largura - LARGURA_PAINEL - MARGEM_GRADE * 2, altura - MARGEM_GRADE * 2);
        float tamanhoCelula = Math.max(16f, areaGradeDisp / totalCelulas);
        float tamanhoGrade = tamanhoCelula * totalCelulas;
        float painelX = MARGEM_GRADE + tamanhoGrade + 24f;
        float larguraPainel = Math.max(220f, largura - painelX - 24f);
        float painelY = MARGEM_GRADE;

        float btnTam = 38f;
        float gap = 4f;
        float dpadX = painelX + 10f;
        float dpadY = painelY + 10f;
        float acaoX = dpadX + btnTam * 3f + gap * 2f + 10f;
        float acaoLarg = Math.max(84f, painelX + larguraPainel - acaoX - 10f);

        painelToque.limpar();
        painelToque.adicionar(Acao.CIMA, "^", dpadX + btnTam + gap, dpadY + (btnTam + gap) * 2f, btnTam, btnTam);
        painelToque.adicionar(Acao.BAIXO, "v", dpadX + btnTam + gap, dpadY, btnTam, btnTam);
        painelToque.adicionar(Acao.ESQUERDA, "<", dpadX, dpadY + btnTam + gap, btnTam, btnTam);
        painelToque.adicionar(Acao.DIREITA, ">", dpadX + (btnTam + gap) * 2f, dpadY + btnTam + gap, btnTam, btnTam);
        painelToque.adicionar(Acao.EMBARCAR, "EMBARCAR", acaoX, dpadY + 62f, acaoLarg, 46f, PainelToque.COR_DESTAQUE);
        painelToque.adicionar(Acao.ABANDONAR, "SAIR", acaoX, dpadY + 6f, acaoLarg, 46f, PainelToque.COR_PERIGO);
    }

    private void desenharMolduraHud(float origemX, float origemY, float tamanhoGrade,
                                    float painelX, float larguraPainel, float alturaTela) {
        float painelY = MARGEM_GRADE;
        float alturaPainel = alturaTela - MARGEM_GRADE * 2;

        shapeRenderer.begin(ShapeType.Filled);
        // Sombra / moldura externa do tabuleiro
        shapeRenderer.setColor(0.20f, 0.10f, 0.08f, 1.0f);
        shapeRenderer.rect(origemX - 4f, origemY - 4f, tamanhoGrade + 8f, tamanhoGrade + 8f);

        // Fundo do painel lateral de telemetria (HUD)
        shapeRenderer.setColor(0.10f, 0.13f, 0.22f, 1.0f);
        shapeRenderer.rect(painelX, painelY, larguraPainel, alturaPainel);

        // Faixa de cabeçalho do HUD
        shapeRenderer.setColor(0.18f, 0.26f, 0.44f, 1.0f);
        shapeRenderer.rect(painelX, painelY + alturaPainel - 38f, larguraPainel, 38f);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(0.32f, 0.48f, 0.75f, 1.0f);
        shapeRenderer.rect(painelX, painelY, larguraPainel, alturaPainel);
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

    private void desenharHudTexto(Missao missao, float textoX, float topoY) {
        Nave nave = missao.getNave();
        spriteBatch.begin();
        float y = topoY;
        float passo = 19f;

        font.setColor(0.55f, 0.88f, 1.0f, 1.0f);
        font.draw(spriteBatch, "TELEMETRIA - MISSAO MARTE", textoX, y);

        y -= passo * 1.7f;
        font.setColor(Color.WHITE);
        font.draw(spriteBatch, "Dificuldade: " + sessao.getDificuldade(), textoX, y);
        y -= passo;
        font.draw(spriteBatch, "Pontuacao: " + sessao.getPontos(), textoX, y);
        y -= passo;
        font.draw(spriteBatch, "Vidas restantes: " + nave.getVidas(), textoX, y);
        y -= passo;
        font.draw(spriteBatch, "Movimentos: " + sessao.getMovimentos(), textoX, y);
        y -= passo;
        font.draw(spriteBatch, "Tempo decorrido: " + sessao.getDuracaoSegundos() + " s", textoX, y);

        y -= passo * 1.35f;
        font.setColor(0.95f, 0.85f, 0.35f, 1.0f);
        font.draw(spriteBatch, "PASSAGEIROS", textoX, y);
        font.setColor(Color.WHITE);
        y -= passo;
        font.draw(spriteBatch, "A bordo: " + missao.getABordo() + " / " + nave.getCapacidade(), textoX, y);
        y -= passo;
        font.draw(spriteBatch, "Entregues: " + missao.getEntregues() + " / " + missao.getTotal(), textoX, y);
        y -= passo;
        font.draw(spriteBatch, "Posicao nave: (" + nave.getX() + ", " + nave.getY() + ")", textoX, y);

        y -= passo * 1.35f;
        font.setColor(0.55f, 0.88f, 1.0f, 1.0f);
        font.draw(spriteBatch, "STATUS DO SISTEMA", textoX, y);
        y -= passo;
        font.setColor(corParaAviso(sessao.getAviso()));
        font.draw(spriteBatch, "Aviso: " + descreverAviso(sessao.getAviso()), textoX, y);

        y -= passo * 1.45f;
        font.setColor(0.75f, 0.82f, 0.92f, 1.0f);
        font.draw(spriteBatch, "LEGENDA DE SPRITES", textoX, y);
        y -= passo * 0.95f;
        font.draw(spriteBatch, "- Foguete: Nave de resgate", textoX, y);
        y -= passo * 0.9f;
        font.draw(spriteBatch, "- Plataforma H: Base (0,0)", textoX, y);
        y -= passo * 0.9f;
        font.draw(spriteBatch, "- Astronauta: Passageiro", textoX, y);
        y -= passo * 0.9f;
        font.draw(spriteBatch, "- Rocha/Cratera: Perigo", textoX, y);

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
    }

    @Override
    public void resume() {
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
