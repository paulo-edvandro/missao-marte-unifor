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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.ScreenUtils;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Missao;

public class TelaFimPartida implements Screen {
    public enum AcaoFim {
        JOGAR_NOVAMENTE,
        VOLTAR_INICIO,
        ABRIR_CONTA
    }

    private static final float LARGURA_PADRAO = 800f;
    private static final float ALTURA_PADRAO = 600f;

    private final SessaoPartida sessao;
    private final Runnable aoJogarNovamente;
    private final Runnable aoVoltarInicio;
    private final InputAdapter controle;
    private final PainelToque<AcaoFim> painelToque;
    private final ControleToque<AcaoFim> controleToque;
    private final InputMultiplexer entradaCombinada;
    private final MissaoMarteGame jogo;
    private float larguraTela = LARGURA_PADRAO;
    private float alturaTela = ALTURA_PADRAO;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private boolean descartada;

    public TelaFimPartida(MissaoMarteGame jogo, SessaoPartida sessao) {
        this(jogo, sessao, jogo::iniciarNovaPartida, jogo::abrirTelaInicio);
    }

    public TelaFimPartida(SessaoPartida sessao, Runnable aoJogarNovamente, Runnable aoVoltarInicio) {
        this(null, sessao, aoJogarNovamente, aoVoltarInicio);
    }

    private TelaFimPartida(MissaoMarteGame jogo, SessaoPartida sessao,
                           Runnable aoJogarNovamente, Runnable aoVoltarInicio) {
        this.jogo = jogo;
        this.sessao = sessao;
        this.aoJogarNovamente = aoJogarNovamente;
        this.aoVoltarInicio = aoVoltarInicio;
        this.controle = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return processarTecla(keycode);
            }
        };
        this.painelToque = new PainelToque<>();
        this.controleToque = new ControleToque<>(this.painelToque, this::executarAcaoFim, () -> this.alturaTela);
        this.entradaCombinada = new InputMultiplexer(this.controle, this.controleToque);
        atualizarLayoutToque(this.larguraTela, this.alturaTela);
    }

    public void executarAcaoFim(AcaoFim acao) {
        if (acao == null) {
            return;
        }
        switch (acao) {
            case JOGAR_NOVAMENTE -> {
                if (aoJogarNovamente != null) {
                    aoJogarNovamente.run();
                }
            }
            case VOLTAR_INICIO -> {
                if (aoVoltarInicio != null) {
                    aoVoltarInicio.run();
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
            executarAcaoFim(AcaoFim.ABRIR_CONTA);
            return true;
        }
        return switch (keycode) {
            case Keys.ENTER -> {
                executarAcaoFim(AcaoFim.JOGAR_NOVAMENTE);
                yield true;
            }
            case Keys.ESCAPE -> {
                executarAcaoFim(AcaoFim.VOLTAR_INICIO);
                yield true;
            }
            default -> false;
        };
    }

    public SessaoPartida getSessao() {
        return sessao;
    }

    public PainelToque<AcaoFim> getPainelToque() {
        return painelToque;
    }

    public ControleToque<AcaoFim> getControleToque() {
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
        float xBase = 96f;
        float yBotoes = 74f;
        painelToque.adicionar(AcaoFim.JOGAR_NOVAMENTE, "JOGAR NOVAMENTE", xBase, yBotoes, 190f, 44f, PainelToque.COR_DESTAQUE);
        painelToque.adicionar(AcaoFim.VOLTAR_INICIO, "MENU INICIAL", xBase + 204f, yBotoes, 160f, 44f);
        if (jogo != null) {
            painelToque.adicionar(AcaoFim.ABRIR_CONTA, "CONTA / RANKING", xBase + 378f, yBotoes, 180f, 44f);
        }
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
        ScreenUtils.clear(0.05f, 0.06f, 0.13f, 1.0f);

        float larguraAtual = Gdx.graphics.getWidth();
        float alturaAtual = Gdx.graphics.getHeight();
        if (larguraAtual != larguraTela || alturaAtual != alturaTela) {
            atualizarLayoutToque(larguraAtual, alturaAtual);
        }
        float painelX = 60f;
        float painelY = 60f;
        float painelLarg = larguraAtual - 120f;
        float painelAlt = alturaAtual - 120f;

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
        float passo = 26f;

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

        y -= passo * 1.5f;
        font.setColor(0.65f, 0.88f, 1.0f, 1.0f);
        font.draw(spriteBatch, "[ENTER] Jogar novamente na mesma dificuldade", x, y);
        y -= passo;
        font.draw(spriteBatch, "[ESC]   Voltar ao menu inicial de selecao", x, y);
        font.setColor(Color.WHITE);
        if (jogo != null) {
            font.draw(spriteBatch, jogo.getConta().envio(sessao), x, y - 26, painelLarg - 72, com.badlogic.gdx.utils.Align.left, true);
            font.draw(spriteBatch, "[F1] Consultar conta / historico / rankings", x, y - 58);
        }
        spriteBatch.end();

        painelToque.desenhar(shapeRenderer, spriteBatch, font);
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
