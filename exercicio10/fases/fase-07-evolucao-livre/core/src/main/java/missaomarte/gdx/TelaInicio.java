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
        ABRIR_CONTA,
        COMO_JOGAR,
        VOLTAR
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
    private ArteInterface arte;
    private boolean ajudaAberta;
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
            case COMO_JOGAR -> { ajudaAberta=true; atualizarLayoutToque(larguraTela,alturaTela); }
            case VOLTAR -> { ajudaAberta=false; atualizarLayoutToque(larguraTela,alturaTela); }
            case ABRIR_CONTA -> {
                if (jogo != null) {
                    jogo.abrirConta();
                }
            }
        }
    }

    public boolean processarTecla(int keycode) {
        if (ajudaAberta && (keycode==Keys.BACK || keycode==Keys.ESCAPE || keycode==Keys.ENTER || keycode==Keys.SPACE)) {
            executarAcaoMenu(AcaoMenu.VOLTAR);
            return true;
        }
        if (keycode==Keys.H) { executarAcaoMenu(AcaoMenu.COMO_JOGAR); return true; }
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

        float margem = margemMenu();
        float grupo = larguraMenu();
        float gap=10, alturaBotao=altura<520?38:46;
        painelToque.limpar();
        if(ajudaAberta) {
            painelToque.adicionar(AcaoMenu.VOLTAR,"VOLTAR AO HANGAR",margem,margem,grupo,alturaBotao,PainelToque.COR_DESTAQUE);
            return;
        }
        float yDificuldade=margem+(altura<520?132:172);
        float largDif=(grupo-2*gap)/3;
        float altDif=altura<520?32:40;
        painelToque.adicionar(AcaoMenu.DIFICULDADE_FACIL,"FACIL",margem,yDificuldade,largDif,altDif,
                dificuldadeSelecionada==Dificuldade.FACIL?PainelToque.COR_DESTAQUE:PainelToque.COR_PADRAO);
        painelToque.adicionar(AcaoMenu.DIFICULDADE_MEDIO,"MEDIO",margem+largDif+gap,yDificuldade,largDif,altDif,
                dificuldadeSelecionada==Dificuldade.MEDIO?PainelToque.COR_DESTAQUE:PainelToque.COR_PADRAO);
        painelToque.adicionar(AcaoMenu.DIFICULDADE_DIFICIL,"DIFICIL",margem+2*(largDif+gap),yDificuldade,largDif,altDif,
                dificuldadeSelecionada==Dificuldade.DIFICIL?PainelToque.COR_DESTAQUE:PainelToque.COR_PADRAO);
        painelToque.adicionar(AcaoMenu.INICIAR,"INICIAR EXPEDICAO   >",margem,margem+alturaBotao+12,grupo,altura<520?44:58,Color.valueOf("B85B33"));
        float secundaria=jogo!=null?(grupo-gap)/2:grupo;
        painelToque.adicionar(AcaoMenu.COMO_JOGAR,"COMO JOGAR",margem,margem,secundaria,alturaBotao);
        if(jogo!=null) painelToque.adicionar(AcaoMenu.ABRIR_CONTA,"CONTA / RANKING",margem+secundaria+gap,margem,secundaria,alturaBotao);
    }

    private float margemMenu() { return Math.max(16,Math.min(60,Math.min(larguraTela,alturaTela)*.06f)); }
    private float larguraMenu() { return Math.min(larguraTela-2*margemMenu(),larguraTela>=760?440:520); }
    public boolean isAjudaAberta() { return ajudaAberta; }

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
            if (arte == null) arte = new ArteInterface();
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
        ScreenUtils.clear(0.05f, 0.07f, 0.16f, 1.0f);

        float larguraAtual = Gdx.graphics.getWidth();
        float alturaAtual = Gdx.graphics.getHeight();
        if (larguraAtual != larguraTela || alturaAtual != alturaTela) {
            atualizarLayoutToque(larguraAtual, alturaAtual);
        }

        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);
        shapeRenderer.updateMatrices();
        spriteBatch.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);

        tempoVisual += Math.min(delta,.05f);
        arte.fundo(spriteBatch,shapeRenderer,larguraTela,alturaTela,tempoVisual);
        float x=margemMenu(), w=larguraMenu();
        boolean compacto=alturaTela<520;
        boolean retrato=alturaTela>larguraTela;
        spriteBatch.begin();
        ArteInterface.texto(spriteBatch,font,"ARES / OPERACOES DE RESGATE",x,alturaTela-x,w,11,VisualMarte.MENTA);
        if(ajudaAberta) {
            ArteInterface.texto(spriteBatch,arte.titulo,"NINGUEM FICA\nPARA TRAS.",x,alturaTela-x-42,w,compacto?24:32,VisualMarte.TEXTO);
            float y=alturaTela-x-(compacto?115:150);
            float passo=Math.min(95,(y-100)/3);
            String[] titulos={"01   LOCALIZE","02   EMBARQUE","03   RETORNE"};
            String[] textos={"WASD, setas ou direcional para pilotar. A mira verde indica o alvo mais proximo.",
                    "Pare na casa do astronauta e use Espaco ou EMBARCAR. Cabem dois na nave.",
                    "Volte ao H central para entregar. Evite os perigos: eles avancam em tempo real."};
            for(int i=0;i<3;i++) {
                ArteInterface.texto(spriteBatch,font,titulos[i],x,y-i*passo,w,13,VisualMarte.LARANJA);
                ArteInterface.texto(spriteBatch,font,textos[i],x,y-i*passo-24,w,compacto?10:13,VisualMarte.TEXTO);
            }
        } else {
            String titulo=compacto?"MISSAO MARTE":"MISSAO\nMARTE";
            ArteInterface.texto(spriteBatch,arte.titulo,titulo,x,alturaTela-x-(compacto?34:54),w,
                    compacto?28:retrato?34:60,VisualMarte.TEXTO);
            float subtituloY=alturaTela-x-(compacto?80:retrato?156:216);
            ArteInterface.texto(spriteBatch,font,"O proximo sinal pode ser o ultimo.",x,subtituloY,w,compacto?12:15,VisualMarte.LARANJA);
            if(!retrato && alturaTela>=650)
                ArteInterface.texto(spriteBatch,font,"Uma nave. Cinco astronautas.\nTraga sua equipe de volta para casa.",x,subtituloY-38,w,15,VisualMarte.SUAVE);
            float yDif=painelToque.buscarBotao(AcaoMenu.DIFICULDADE_FACIL).orElseThrow().getY();
            ArteInterface.texto(spriteBatch,font,"PREPARAR EXPEDICAO",x,yDif+(compacto?54:66),w,11,VisualMarte.MENTA);
            String descricao=switch(dificuldadeSelecionada) {
                case FACIL -> "mais margem para explorar";
                case MEDIO -> "cada movimento conta";
                case DIFICIL -> "planeje cada resgate";
            };
            ArteInterface.texto(spriteBatch,font,dificuldadeSelecionada.getPontosIniciais()+" pontos / "+descricao,x,yDif-14,w,compacto?10:12,VisualMarte.SUAVE);
            if(!retrato && larguraTela>900)
                ArteInterface.texto(spriteBatch,font,"NAVE DE RESGATE / ARES-07\nPRONTA PARA LANCAMENTO",larguraTela*.66f,64,larguraTela*.29f,11,VisualMarte.TEXTO);
        }
        spriteBatch.end();
        painelToque.desenhar(shapeRenderer,spriteBatch,font);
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
