package missaomarte.gdx;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import java.util.Random;
import missaomarte.aplicacao.FabricaMissao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;

public class MissaoMarteGame extends Game {
    private static final int LIMITE_PADRAO = 5;

    private final FabricaMissao fabrica = new FabricaMissao();
    private final Random sorteio = new Random();
    private ReprodutorAudio audio;
    private Dificuldade dificuldadeAtual = Dificuldade.MEDIO;
    private SessaoPartida sessaoAtual;
    private int largura;
    private int altura;

    public MissaoMarteGame() {
        this(null);
    }

    public MissaoMarteGame(ReprodutorAudio audio) {
        this.audio = audio;
    }

    @Override
    public void create() {
        if (Gdx.graphics != null) {
            largura = Gdx.graphics.getWidth();
            altura = Gdx.graphics.getHeight();
        }
        if (audio == null) {
            audio = new AudioProceduralGdx();
        }
        abrirTelaInicio();
    }

    public ReprodutorAudio getAudio() {
        if (audio == null) {
            audio = new AudioProceduralGdx();
        }
        return audio;
    }

    public void abrirTelaInicio() {
        trocarTela(new TelaInicio(this));
    }

    public void iniciarNovaPartida() {
        iniciarNovaPartida(dificuldadeAtual);
    }

    public void iniciarNovaPartida(Dificuldade dificuldade) {
        if (dificuldade != null) {
            this.dificuldadeAtual = dificuldade;
        }
        Missao missao = fabrica.criar(LIMITE_PADRAO, sorteio);
        sessaoAtual = new SessaoPartida(missao, dificuldadeAtual, sorteio);
        trocarTela(new TelaPartida(this, sessaoAtual, getAudio()));
    }

    public void abrirTelaFimPartida(SessaoPartida sessaoEncerrada) {
        trocarTela(new TelaFimPartida(this, sessaoEncerrada));
    }

    @Override
    public void setScreen(Screen screen) {
        if (this.screen != null) {
            this.screen.hide();
        }
        this.screen = screen;
        if (this.screen != null) {
            this.screen.show();
            if (Gdx.graphics != null) {
                this.screen.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            }
        }
    }

    public void trocarTela(Screen novaTela) {
        Screen anterior = getScreen();
        setScreen(novaTela);
        if (anterior != null && anterior != novaTela) {
            anterior.dispose();
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        largura = width;
        altura = height;
    }

    @Override
    public void dispose() {
        Screen atual = getScreen();
        screen = null;
        if (atual != null) {
            atual.hide();
            atual.dispose();
        }
        if (audio != null) {
            audio.dispose();
            audio = null;
        }
    }

    public Dificuldade getDificuldadeAtual() {
        return dificuldadeAtual;
    }

    public SessaoPartida getSessaoAtual() {
        return sessaoAtual;
    }

    public int getLargura() {
        return largura;
    }

    public int getAltura() {
        return altura;
    }
}
