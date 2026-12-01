package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.ScreenUtils;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Missao;

public class TelaFimPartida implements Screen {
    private final SessaoPartida sessao;
    private final Runnable aoJogarNovamente;
    private final Runnable aoVoltarInicio;
    private final InputAdapter controle;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private boolean descartada;
    private MissaoMarteGame jogo;

    public TelaFimPartida(MissaoMarteGame jogo, SessaoPartida sessao) {
        this(sessao, jogo::iniciarNovaPartida, jogo::abrirTelaInicio);
        this.jogo = jogo;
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
        if (keycode == Keys.F1 && jogo != null) { jogo.abrirConta(); return true; }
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
            case VITORIA -> "VITORIA NA MISSAO - Todos os passageiros foram resgatados!";
            case DERROTA -> "DERROTA - Missao encerrada sem sucesso.";
            case ABANDONO -> "ABANDONADA - Missao abortada pelo piloto.";
            default -> situacao.name();
        };
    }

    public String formatarResumoFinal() {
        Missao missao = sessao.getMissao();
        return "Resultado: " + descreverResultado()
                + " | Dificuldade: " + sessao.getDificuldade()
                + " | Pontuacao final: " + sessao.getPontos()
                + " | Movimentos: " + sessao.getMovimentos()
                + " | Passageiros salvos: " + missao.getEntregues() + " de " + missao.getTotal()
                + " | Duracao total: " + sessao.getDuracaoSegundos() + " s";
    }

    @Override
    public void show() {
        if (Gdx.graphics != null) {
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
            Gdx.input.setInputProcessor(controle);
        }
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.05f, 0.06f, 0.13f, 1.0f);

        float larguraTela = Gdx.graphics.getWidth();
        float alturaTela = Gdx.graphics.getHeight();
        float painelX = 60f;
        float painelY = 60f;
        float painelLarg = larguraTela - 120f;
        float painelAlt = alturaTela - 120f;

        Color corDestaque = corParaSituacao(sessao.getSituacao());

        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(0.09f, 0.12f, 0.22f, 1.0f);
        shapeRenderer.rect(painelX, painelY, painelLarg, painelAlt);

        // Faixa superior destacada com a cor do desfecho (Vitória / Derrota / Abandono)
        shapeRenderer.setColor(corDestaque.r * 0.45f, corDestaque.g * 0.45f, corDestaque.b * 0.45f, 1.0f);
        shapeRenderer.rect(painelX, painelY + painelAlt - 64f, painelLarg, 64f);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(corDestaque);
        shapeRenderer.rect(painelX, painelY, painelLarg, painelAlt);
        shapeRenderer.end();

        Missao missao = sessao.getMissao();
        float x = painelX + 36f;
        float y = painelY + painelAlt - 26f;
        float passo = 30f;

        spriteBatch.begin();
        font.setColor(corDestaque);
        font.draw(spriteBatch, "RELATORIO FINAL DA MISSAO MARTE", x, y);

        y -= passo * 1.9f;
        font.draw(spriteBatch, "Desfecho: " + descreverResultado(), x, y);

        font.setColor(Color.WHITE);
        y -= passo * 1.4f;
        font.draw(spriteBatch, "Dificuldade jogada: " + sessao.getDificuldade(), x, y);
        y -= passo;
        font.draw(spriteBatch, "Pontuacao final: " + sessao.getPontos(), x, y);
        y -= passo;
        font.draw(spriteBatch, "Movimentos realizados: " + sessao.getMovimentos(), x, y);
        y -= passo;
        font.draw(spriteBatch, "Passageiros salvos: " + missao.getEntregues() + " de " + missao.getTotal(), x, y);
        y -= passo;
        font.draw(spriteBatch, "Duracao total da partida: " + sessao.getDuracaoSegundos() + " segundos", x, y);

        y -= passo * 1.8f;
        font.setColor(0.65f, 0.88f, 1.0f, 1.0f);
        font.draw(spriteBatch, "[ENTER] Jogar novamente na mesma dificuldade", x, y);
        y -= passo;
        font.draw(spriteBatch, "[ESC]   Voltar ao menu inicial de selecao", x, y);
        font.setColor(Color.WHITE);
        if (jogo != null) {
            font.draw(spriteBatch, jogo.getConta().envio(sessao), x, y - 30, painelLarg - 72, com.badlogic.gdx.utils.Align.left, true);
            font.draw(spriteBatch, "[F1] Consultar conta / historico / rankings", x, y - 68);
        }
        spriteBatch.end();
    }

    private Color corParaSituacao(Situacao situacao) {
        return switch (situacao) {
            case VITORIA -> new Color(0.35f, 0.98f, 0.55f, 1.0f);
            case DERROTA -> new Color(1.0f, 0.36f, 0.36f, 1.0f);
            case ABANDONO -> new Color(1.0f, 0.82f, 0.32f, 1.0f);
            default -> Color.WHITE;
        };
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
        if (Gdx.input != null && Gdx.input.getInputProcessor() == controle) {
            Gdx.input.setInputProcessor(null);
        }
    }
}
