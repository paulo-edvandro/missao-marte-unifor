package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.function.Consumer;
import missaomarte.dominio.Dificuldade;

public class TelaInicio implements Screen {
    private final Consumer<Dificuldade> aoIniciarPartida;
    private final InputAdapter controle;
    private Dificuldade dificuldadeSelecionada;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private boolean descartada;
    private MissaoMarteGame jogo;

    public TelaInicio(MissaoMarteGame jogo) {
        this(jogo.getDificuldadeAtual(), jogo::iniciarNovaPartida);
        this.jogo = jogo;
    }

    public TelaInicio(Dificuldade dificuldadeInicial, Consumer<Dificuldade> aoIniciarPartida) {
        this.dificuldadeSelecionada = dificuldadeInicial != null ? dificuldadeInicial : Dificuldade.MEDIO;
        this.aoIniciarPartida = aoIniciarPartida;
        this.controle = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return processarTecla(keycode);
            }
        };
    }

    public boolean processarTecla(int keycode) {
        if (keycode == Keys.F1 && jogo != null) { jogo.abrirConta(); return true; }
        return switch (keycode) {
            case Keys.NUM_1, Keys.NUMPAD_1 -> {
                dificuldadeSelecionada = Dificuldade.FACIL;
                yield true;
            }
            case Keys.NUM_2, Keys.NUMPAD_2 -> {
                dificuldadeSelecionada = Dificuldade.MEDIO;
                yield true;
            }
            case Keys.NUM_3, Keys.NUMPAD_3 -> {
                dificuldadeSelecionada = Dificuldade.DIFICIL;
                yield true;
            }
            case Keys.ENTER, Keys.SPACE -> {
                if (aoIniciarPartida != null) {
                    aoIniciarPartida.accept(dificuldadeSelecionada);
                }
                yield true;
            }
            default -> false;
        };
    }

    public Dificuldade getDificuldadeSelecionada() {
        return dificuldadeSelecionada;
    }

    public boolean isDescartada() {
        return descartada;
    }

    @Override
    public void show() {
        if (Gdx.graphics != null) {
            if (spriteBatch == null) {
                spriteBatch = new SpriteBatch();
            }
            if (font == null) {
                font = new BitmapFont();
                font.setColor(Color.WHITE);
            }
        }
        if (Gdx.input != null) {
            Gdx.input.setInputProcessor(controle);
        }
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.05f, 0.07f, 0.16f, 1.0f);

        float x = 80f;
        float y = Gdx.graphics.getHeight() - 80f;
        float passo = 30f;

        spriteBatch.begin();
        font.draw(spriteBatch, "==== MISSAO MARTE ====", x, y);
        y -= passo * 1.6f;
        font.draw(spriteBatch, "Controles da Partida:", x, y);
        y -= passo;
        font.draw(spriteBatch, " - W/A/S/D ou Setas: Mover a nave", x, y);
        y -= passo;
        font.draw(spriteBatch, " - C / Espaco / Enter: Embarcar passageiro", x, y);
        y -= passo;
        font.draw(spriteBatch, " - Q / Esc: Abandonar a missao", x, y);
        y -= passo * 1.6f;
        font.draw(spriteBatch, "Escolha a dificuldade (1-Facil, 2-Medio, 3-Dificil):", x, y);
        y -= passo;
        font.draw(spriteBatch, "Dificuldade selecionada: " + dificuldadeSelecionada
                + " (" + dificuldadeSelecionada.getPontosIniciais() + " pontos iniciais)", x, y);
        y -= passo * 1.6f;
        font.draw(spriteBatch, "Pressione ENTER para iniciar a partida", x, y);
        if (jogo != null) font.draw(spriteBatch, "[F1] Conta / historico / rankings | " + jogo.getConta().nome(), x, y - 40);
        spriteBatch.end();
    }

    @Override
    public void resize(int width, int height) {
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
        if (Gdx.input != null && Gdx.input.getInputProcessor() == controle) {
            Gdx.input.setInputProcessor(null);
        }
    }
}
