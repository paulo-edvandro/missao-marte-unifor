package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.function.Consumer;
import missaomarte.dominio.Dificuldade;

public class TelaInicio implements Screen {
    public enum AcaoMenu {
        DIFICULDADE_FACIL,
        DIFICULDADE_MEDIO,
        DIFICULDADE_DIFICIL,
        INICIAR,
        ABRIR_CONTA
    }

    private static final float LARGURA_PADRAO = 800f;
    private static final float ALTURA_PADRAO = 600f;

    private final Consumer<Dificuldade> aoIniciarPartida;
    private final InputAdapter controle;
    private final PainelToque<AcaoMenu> painelToque;
    private final ControleToque<AcaoMenu> controleToque;
    private final InputMultiplexer entradaCombinada;
    private final MissaoMarteGame jogo;
    private Dificuldade dificuldadeSelecionada;
    private float larguraTela = LARGURA_PADRAO;
    private float alturaTela = ALTURA_PADRAO;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private boolean descartada;

    public TelaInicio(MissaoMarteGame jogo) {
        this(jogo, jogo.getDificuldadeAtual(), jogo::iniciarNovaPartida);
    }

    public TelaInicio(Dificuldade dificuldadeInicial, Consumer<Dificuldade> aoIniciarPartida) {
        this(null, dificuldadeInicial, aoIniciarPartida);
    }

    private TelaInicio(MissaoMarteGame jogo, Dificuldade dificuldadeInicial, Consumer<Dificuldade> aoIniciarPartida) {
        this.jogo = jogo;
        this.dificuldadeSelecionada = dificuldadeInicial != null ? dificuldadeInicial : Dificuldade.MEDIO;
        this.aoIniciarPartida = aoIniciarPartida;
        this.controle = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return processarTecla(keycode);
            }
        };
        this.painelToque = new PainelToque<>();
        this.controleToque = new ControleToque<>(this.painelToque, this::executarAcaoMenu, () -> this.alturaTela);
        this.entradaCombinada = new InputMultiplexer(this.controle, this.controleToque);
        atualizarLayoutToque(this.larguraTela, this.alturaTela);
    }

    public void executarAcaoMenu(AcaoMenu acao) {
        if (acao == null) {
            return;
        }
        switch (acao) {
            case DIFICULDADE_FACIL -> {
                dificuldadeSelecionada = Dificuldade.FACIL;
                atualizarLayoutToque(larguraTela, alturaTela);
            }
            case DIFICULDADE_MEDIO -> {
                dificuldadeSelecionada = Dificuldade.MEDIO;
                atualizarLayoutToque(larguraTela, alturaTela);
            }
            case DIFICULDADE_DIFICIL -> {
                dificuldadeSelecionada = Dificuldade.DIFICIL;
                atualizarLayoutToque(larguraTela, alturaTela);
            }
            case INICIAR -> {
                if (aoIniciarPartida != null) {
                    aoIniciarPartida.accept(dificuldadeSelecionada);
                }
            }
            case ABRIR_CONTA -> {
                if (jogo != null) {
                    jogo.abrirConta();
                }
            }
        }
    }

    public boolean processarTecla(int keycode) {
        if (keycode == Keys.F1 && jogo != null) {
            executarAcaoMenu(AcaoMenu.ABRIR_CONTA);
            return true;
        }
        return switch (keycode) {
            case Keys.NUM_1, Keys.NUMPAD_1 -> {
                executarAcaoMenu(AcaoMenu.DIFICULDADE_FACIL);
                yield true;
            }
            case Keys.NUM_2, Keys.NUMPAD_2 -> {
                executarAcaoMenu(AcaoMenu.DIFICULDADE_MEDIO);
                yield true;
            }
            case Keys.NUM_3, Keys.NUMPAD_3 -> {
                executarAcaoMenu(AcaoMenu.DIFICULDADE_DIFICIL);
                yield true;
            }
            case Keys.ENTER, Keys.SPACE -> {
                executarAcaoMenu(AcaoMenu.INICIAR);
                yield true;
            }
            default -> false;
        };
    }

    public Dificuldade getDificuldadeSelecionada() {
        return dificuldadeSelecionada;
    }

    public PainelToque<AcaoMenu> getPainelToque() {
        return painelToque;
    }

    public ControleToque<AcaoMenu> getControleToque() {
        return controleToque;
    }

    public boolean isDescartada() {
        return descartada;
    }

    private void atualizarLayoutToque(float largura, float altura) {
        if (largura <= 0f || altura <= 0f) {
            return;
        }
        this.larguraTela = largura;
        this.alturaTela = altura;

        painelToque.limpar();
        float xBase = 80f;
        float yDificuldade = 122f;
        float yAcoes = 58f;

        painelToque.adicionar(AcaoMenu.DIFICULDADE_FACIL, "FACIL", xBase, yDificuldade, 130f, 44f,
                dificuldadeSelecionada == Dificuldade.FACIL ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);
        painelToque.adicionar(AcaoMenu.DIFICULDADE_MEDIO, "MEDIO", xBase + 146f, yDificuldade, 130f, 44f,
                dificuldadeSelecionada == Dificuldade.MEDIO ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);
        painelToque.adicionar(AcaoMenu.DIFICULDADE_DIFICIL, "DIFICIL", xBase + 292f, yDificuldade, 130f, 44f,
                dificuldadeSelecionada == Dificuldade.DIFICIL ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);

        painelToque.adicionar(AcaoMenu.INICIAR, "INICIAR PARTIDA", xBase, yAcoes, 210f, 48f, PainelToque.COR_DESTAQUE);
        if (jogo != null) {
            painelToque.adicionar(AcaoMenu.ABRIR_CONTA, "CONTA / RANKING", xBase + 226f, yAcoes, 196f, 48f);
        }
    }

    @Override
    public void show() {
        if (Gdx.graphics != null) {
            atualizarLayoutToque(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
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
        ScreenUtils.clear(0.05f, 0.07f, 0.16f, 1.0f);

        float larguraAtual = Gdx.graphics.getWidth();
        float alturaAtual = Gdx.graphics.getHeight();
        if (larguraAtual != larguraTela || alturaAtual != alturaTela) {
            atualizarLayoutToque(larguraAtual, alturaAtual);
        }

        float x = 80f;
        float y = alturaAtual - 64f;
        float passo = 28f;

        spriteBatch.begin();
        font.draw(spriteBatch, "==== MISSAO MARTE ====", x, y);
        y -= passo * 1.5f;
        font.draw(spriteBatch, "Controles da Partida:", x, y);
        y -= passo;
        font.draw(spriteBatch, " - W/A/S/D, Setas ou D-pad: Mover a nave", x, y);
        y -= passo;
        font.draw(spriteBatch, " - C / Espaco / Enter ou botao EMBARCAR: Embarcar passageiro", x, y);
        y -= passo;
        font.draw(spriteBatch, " - Q / Esc ou botao SAIR: Abandonar a missao", x, y);
        y -= passo * 1.5f;
        font.draw(spriteBatch, "Escolha a dificuldade (1-Facil, 2-Medio, 3-Dificil ou toque nos botoes):", x, y);
        y -= passo;
        font.draw(spriteBatch, "Dificuldade selecionada: " + dificuldadeSelecionada
                + " (" + dificuldadeSelecionada.getPontosIniciais() + " pontos iniciais)", x, y);
        y -= passo * 1.4f;
        font.draw(spriteBatch, "Pressione ENTER ou toque em INICIAR PARTIDA", x, y);
        if (jogo != null) font.draw(spriteBatch, "[F1] Conta / historico / rankings | " + jogo.getConta().nome(), x, y - 30);
        spriteBatch.end();

        painelToque.desenhar(shapeRenderer, spriteBatch, font);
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
