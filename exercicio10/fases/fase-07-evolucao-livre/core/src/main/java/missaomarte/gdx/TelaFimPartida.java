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
    private ArteInterface arte;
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
            if (arte == null) arte=new ArteInterface();
            if (font == null) {
                font = ArteInterface.fonte(32);
                font.getRegion().getTexture().setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Linear, com.badlogic.gdx.graphics.Texture.TextureFilter.Linear);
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

        arte.fundo(spriteBatch,shapeRenderer,larguraTela,alturaTela,0);
        float margem = Math.max(24,Math.min(60,larguraTela*.06f));
        float w=Math.min(600,larguraTela-2*margem), y=alturaTela-margem;
        boolean compacto=larguraTela<620 || alturaTela<500;
        Color cor=corParaSituacao(sessao.getSituacao());
        String titulo=switch(sessao.getSituacao()) {
            case VITORIA -> "TODOS EM CASA.";
            case DERROTA -> "SINAL PERDIDO.";
            default -> "ATE A PROXIMA,\nPILOTO.";
        };
        spriteBatch.begin();
        VisualMarte.texto(spriteBatch,font,"ARES-07  /  RELATORIO DE EXPEDICAO",margem,y,w,.9f,VisualMarte.MENTA);
        ArteInterface.texto(spriteBatch,arte.titulo,titulo,margem,y-50,w,compacto?26:42,cor);
        float base=y-(compacto?140:200);
        VisualMarte.texto(spriteBatch,font,sessao.getMissao().getEntregues()+" / "+sessao.getMissao().getTotal()
                +" ASTRONAUTAS SALVOS",margem,base,w,compacto?1.2f:1.7f,VisualMarte.TEXTO);
        VisualMarte.texto(spriteBatch,font,sessao.getPontos()+" PONTOS    /    "+sessao.getMovimentos()+" MOVIMENTOS",
                margem,base-45,w,1,VisualMarte.LARANJA);
        VisualMarte.texto(spriteBatch,font,"Dificuldade: "+sessao.getDificuldade()+"   |   Tempo: "+sessao.getDuracaoSegundos()+"s",
                margem,base-75,w,1,VisualMarte.SUAVE);
        if(jogo!=null && base-110>150)
            VisualMarte.texto(spriteBatch,font,jogo.getConta().envio(sessao),margem,base-110,w,1,VisualMarte.SUAVE);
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
        if(arte!=null) { arte.dispose(); arte=null; }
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
