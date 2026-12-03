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
import com.badlogic.gdx.utils.Align;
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
    private float tempoVisual;
    private boolean descartada;
    private boolean saidaSolicitada;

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
        if (keycode == Keys.BACK) {
            saidaSolicitada = true;
            if (Gdx.app != null) {
                Gdx.app.exit();
            }
            return true;
        }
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

    public boolean isSaidaSolicitada() {
        return saidaSolicitada;
    }

    private void atualizarLayoutToque(float largura, float altura) {
        if (largura <= 0f || altura <= 0f) {
            return;
        }
        this.larguraTela = largura;
        this.alturaTela = altura;

        float margem = Math.max(14f, Math.min(48f, Math.min(largura, altura) * 0.05f));
        float larguraUtil = Math.max(180f, largura - 2f * margem);
        float larguraGrupo = Math.min(larguraUtil, 520f);
        float xBase = altura > largura ? margem + (larguraUtil - larguraGrupo) / 2f : margem;
        float gap = 10f;
        float altAcao = Math.max(36f, Math.min(48f, altura * 0.10f));
        float altDif = Math.max(34f, Math.min(44f, altura * 0.09f));
        float yAcoes = margem;
        float yDificuldade = yAcoes + altAcao + gap;
        float largDif = (larguraGrupo - 2f * gap) / 3f;

        painelToque.limpar();
        painelToque.adicionar(AcaoMenu.DIFICULDADE_FACIL, "FACIL", xBase, yDificuldade, largDif, altDif,
                dificuldadeSelecionada == Dificuldade.FACIL ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);
        painelToque.adicionar(AcaoMenu.DIFICULDADE_MEDIO, "MEDIO", xBase + largDif + gap, yDificuldade, largDif, altDif,
                dificuldadeSelecionada == Dificuldade.MEDIO ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);
        painelToque.adicionar(AcaoMenu.DIFICULDADE_DIFICIL, "DIFICIL", xBase + (largDif + gap) * 2f, yDificuldade, largDif, altDif,
                dificuldadeSelecionada == Dificuldade.DIFICIL ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);

        if (jogo != null) {
            float largAcao = (larguraGrupo - gap) / 2f;
            painelToque.adicionar(AcaoMenu.INICIAR, "INICIAR PARTIDA", xBase, yAcoes, largAcao, altAcao, PainelToque.COR_DESTAQUE);
            painelToque.adicionar(AcaoMenu.ABRIR_CONTA, "CONTA / RANKING", xBase + largAcao + gap, yAcoes, largAcao, altAcao);
        } else {
            painelToque.adicionar(AcaoMenu.INICIAR, "INICIAR PARTIDA", xBase, yAcoes, Math.min(larguraGrupo, 240f), altAcao, PainelToque.COR_DESTAQUE);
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
        ScreenUtils.clear(0.05f, 0.07f, 0.16f, 1.0f);

        float larguraAtual = Gdx.graphics.getWidth();
        float alturaAtual = Gdx.graphics.getHeight();
        if (larguraAtual != larguraTela || alturaAtual != alturaTela) {
            atualizarLayoutToque(larguraAtual, alturaAtual);
        }

        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);
        shapeRenderer.updateMatrices();
        spriteBatch.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);

        tempoVisual += Math.min(delta, .05f);
        VisualMarte.fundo(shapeRenderer, larguraTela, alturaTela, tempoVisual, true);
        float x = Math.max(14, Math.min(48, Math.min(larguraTela, alturaTela)*.05f));
        boolean compacto = larguraTela < 620 || alturaTela < 480;
        float textoLarg = compacto ? larguraTela-2*x : larguraTela*.53f;
        float titulo = compacto ? 2.2f : 4.4f;
        float y = alturaTela-x;
        spriteBatch.begin();
        VisualMarte.texto(spriteBatch,font,"EXPEDICAO  /  ARES-07",x,y,textoLarg,1,VisualMarte.MENTA);
        y -= compacto ? 42 : 70;
        VisualMarte.texto(spriteBatch,font,"MISSAO\nMARTE",x,y,textoLarg,titulo,VisualMarte.TEXTO);
        y -= compacto ? 90 : 165;
        VisualMarte.texto(spriteBatch,font,"Ninguem fica para tras.",x,y,textoLarg,compacto?1.1f:1.6f,VisualMarte.LARANJA);
        y -= compacto ? 34 : 50;
        if (alturaTela >= 480) {
            VisualMarte.texto(spriteBatch,font,
                    "Pilote entre perigos em movimento. Resgate os astronautas e leve todos de volta a base.",
                    x,y,textoLarg,compacto?1:1.2f,VisualMarte.SUAVE);
        }
        float instrucoesY = Math.min(y-80, compacto ? 240 : 280);
        if (instrucoesY > 175) {
            VisualMarte.texto(spriteBatch,font,"01  ENCONTRE   >   02  EMBARQUE   >   03  RETORNE",
                    x,instrucoesY,textoLarg,compacto?.8f:1,VisualMarte.MENTA);
            VisualMarte.texto(spriteBatch,font,"WASD / Setas: pilotar   |   Espaco: embarcar\nP: pausar   |   Capacidade: 2 astronautas",
                    x,instrucoesY-32,textoLarg,1,VisualMarte.SUAVE);
        }
        VisualMarte.texto(spriteBatch,font,"DIFICULDADE  /  " + dificuldadeSelecionada + "  /  "
                + dificuldadeSelecionada.getPontosIniciais() + " PTS",x,x+128,textoLarg,.9f,VisualMarte.LARANJA);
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
