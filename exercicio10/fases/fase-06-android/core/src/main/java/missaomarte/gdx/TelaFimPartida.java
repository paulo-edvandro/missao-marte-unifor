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
import com.badlogic.gdx.utils.Align;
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
            case Keys.ESCAPE, Keys.BACK -> {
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

        float margem = Math.max(12f, Math.min(48f, Math.min(largura, altura) * 0.04f));
        float pad = Math.max(10f, margem * 0.5f);
        float gap = 10f;
        float xBase = margem + pad;
        float yBase = margem + pad;
        float larguraInterna = Math.max(180f, largura - 2f * (margem + pad));
        float altBtn = Math.max(34f, Math.min(44f, altura * 0.09f));

        painelToque.limpar();
        if (larguraInterna >= 420f) {
            int qtd = jogo != null ? 3 : 2;
            float largBtn = Math.min(200f, (larguraInterna - gap * (qtd - 1)) / qtd);
            painelToque.adicionar(AcaoFim.JOGAR_NOVAMENTE, "JOGAR NOVAMENTE", xBase, yBase, largBtn, altBtn, PainelToque.COR_DESTAQUE);
            painelToque.adicionar(AcaoFim.VOLTAR_INICIO, "MENU INICIAL", xBase + largBtn + gap, yBase, largBtn, altBtn);
            if (jogo != null) {
                painelToque.adicionar(AcaoFim.ABRIR_CONTA, "CONTA / RANKING", xBase + (largBtn + gap) * 2f, yBase, largBtn, altBtn);
            }
        } else {
            painelToque.adicionar(AcaoFim.JOGAR_NOVAMENTE, "JOGAR NOVAMENTE", xBase, yBase + altBtn + gap, larguraInterna, altBtn, PainelToque.COR_DESTAQUE);
            if (jogo != null) {
                float largMeio = (larguraInterna - gap) / 2f;
                painelToque.adicionar(AcaoFim.VOLTAR_INICIO, "MENU INICIAL", xBase, yBase, largMeio, altBtn);
                painelToque.adicionar(AcaoFim.ABRIR_CONTA, "CONTA", xBase + largMeio + gap, yBase, largMeio, altBtn);
            } else {
                painelToque.adicionar(AcaoFim.VOLTAR_INICIO, "MENU INICIAL", xBase, yBase, larguraInterna, altBtn);
            }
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
            Gdx.input.setCatchKey(Keys.BACK, true);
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

        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);
        shapeRenderer.updateMatrices();
        spriteBatch.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);

        float margem = Math.max(12f, Math.min(48f, Math.min(larguraTela, alturaTela) * 0.04f));
        float painelX = margem;
        float painelY = margem;
        float painelLarg = larguraTela - 2f * margem;
        float painelAlt = alturaTela - 2f * margem;
        float faixaTopo = Math.min(54f, painelAlt * 0.14f);

        Color corDestaque = corParaSituacao(sessao.getSituacao());

        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(0.09f, 0.12f, 0.22f, 1.0f);
        shapeRenderer.rect(painelX, painelY, painelLarg, painelAlt);

        // Faixa superior destacada com a cor do desfecho (Vitoria / Derrota / Abandono)
        shapeRenderer.setColor(corDestaque.r * 0.45f, corDestaque.g * 0.45f, corDestaque.b * 0.45f, 1.0f);
        shapeRenderer.rect(painelX, painelY + painelAlt - faixaTopo, painelLarg, faixaTopo);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(corDestaque);
        shapeRenderer.rect(painelX, painelY, painelLarg, painelAlt);
        shapeRenderer.end();

        Missao missao = sessao.getMissao();
        float pad = Math.max(12f, margem * 0.6f);
        float x = painelX + pad;
        float larguraTexto = Math.max(160f, painelLarg - 2f * pad);
        float y = painelY + painelAlt - Math.max(14f, (faixaTopo - 14f) / 2f);
        float passo = Math.max(17f, Math.min(26f, (painelAlt - faixaTopo - 110f) / 10f));

        spriteBatch.begin();
        font.setColor(corDestaque);
        font.draw(spriteBatch, "RELATORIO FINAL DA MISSAO MARTE", x, y, larguraTexto, Align.left, false);

        y = painelY + painelAlt - faixaTopo - passo * 0.8f;
        font.draw(spriteBatch, "Desfecho: " + descreverResultado(), x, y, larguraTexto, Align.left, true);

        font.setColor(Color.WHITE);
        y -= passo * (larguraTexto < 420f ? 2.1f : 1.4f);
        font.draw(spriteBatch, "Dificuldade: " + sessao.getDificuldade() + " | Pontos: " + sessao.getPontos(),
                x, y, larguraTexto, Align.left, true);
        y -= passo;
        font.draw(spriteBatch, "Movimentos: " + sessao.getMovimentos() + " | Duracao: " + sessao.getDuracaoSegundos() + " s",
                x, y, larguraTexto, Align.left, true);
        y -= passo;
        font.draw(spriteBatch, "Passageiros salvos: " + missao.getEntregues() + " de " + missao.getTotal(),
                x, y, larguraTexto, Align.left, true);
        if (jogo != null) {
            y -= passo * 1.3f;
            font.draw(spriteBatch, jogo.getConta().envio(sessao), x, y, larguraTexto, Align.left, true);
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
