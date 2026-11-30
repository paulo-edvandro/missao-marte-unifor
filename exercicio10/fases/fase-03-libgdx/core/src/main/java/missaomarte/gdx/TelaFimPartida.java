package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Missao;

public class TelaFimPartida implements Screen {
    private final SessaoPartida sessao;
    private final Runnable aoJogarNovamente;
    private final Runnable aoVoltarInicio;
    private final InputAdapter controle;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private boolean descartada;

    public TelaFimPartida(MissaoMarteGame jogo, SessaoPartida sessao) {
        this(sessao, jogo::iniciarNovaPartida, jogo::abrirTelaInicio);
    }

    public TelaFimPartida(SessaoPartida sessao, Runnable aoJogarNovamente, Runnable aoVoltarInicio) {
        this.sessao = sessao;
        this.aoJogarNovamente = aoJogarNovamente;
        this.aoVoltarInicio = aoVoltarInicio;
        this.controle = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return processarTecla(keycode);
            }
        };
    }

    public boolean processarTecla(int keycode) {
        return switch (keycode) {
            case Keys.ENTER -> {
                if (aoJogarNovamente != null) {
                    aoJogarNovamente.run();
                }
                yield true;
            }
            case Keys.ESCAPE -> {
                if (aoVoltarInicio != null) {
                    aoVoltarInicio.run();
                }
                yield true;
            }
            default -> false;
        };
    }

    public SessaoPartida getSessao() {
        return sessao;
    }

    public boolean isDescartada() {
        return descartada;
    }

    public String descreverResultado() {
        Situacao situacao = sessao.getSituacao();
        return switch (situacao) {
            case VITORIA -> "VITORIA - Missao cumprida!";
            case DERROTA -> "DERROTA - Missao encerrada sem sucesso.";
            case ABANDONO -> "ABANDONADA - Missao abandonada pelo piloto.";
            default -> situacao.name();
        };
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

        Missao missao = sessao.getMissao();
        float x = 80f;
        float y = Gdx.graphics.getHeight() - 80f;
        float passo = 30f;

        spriteBatch.begin();
        font.draw(spriteBatch, "==== FIM DE PARTIDA ====", x, y);
        y -= passo * 1.6f;
        font.draw(spriteBatch, "Resultado: " + descreverResultado(), x, y);
        y -= passo * 1.3f;
        font.draw(spriteBatch, "Pontuacao final: " + sessao.getPontos(), x, y);
        y -= passo;
        font.draw(spriteBatch, "Movimentos: " + sessao.getMovimentos(), x, y);
        y -= passo;
        font.draw(spriteBatch, "Passageiros entregues: " + missao.getEntregues() + " de " + missao.getTotal(), x, y);
        y -= passo * 1.8f;
        font.draw(spriteBatch, "Pressione ENTER para jogar novamente", x, y);
        y -= passo;
        font.draw(spriteBatch, "Pressione ESC para voltar a Tela de Inicio", x, y);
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
