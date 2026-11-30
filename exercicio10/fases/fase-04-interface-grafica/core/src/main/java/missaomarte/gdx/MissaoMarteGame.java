package missaomarte.gdx;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import java.util.Random;
import missaomarte.aplicacao.FabricaMissao;
import missaomarte.aplicacao.Relogio;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;

public class MissaoMarteGame extends Game {
    private static final int LIMITE_PADRAO = 5;

    private final FabricaMissao fabrica;
    private final Random sorteio;
    private final Relogio relogio;
    private ReprodutorAudio audio;
    private Dificuldade dificuldadeAtual = Dificuldade.MEDIO;
    private SessaoPartida sessaoAtual;
    private int largura;
    private int altura;

    public MissaoMarteGame() {
        this(null, Relogio.sistema(), new Random(), new FabricaMissao());
    }

    public MissaoMarteGame(ReprodutorAudio audio) {
        this(audio, Relogio.sistema(), new Random(), new FabricaMissao());
    }

    public MissaoMarteGame(ReprodutorAudio audio, Relogio relogio) {
        this(audio, relogio, new Random(), new FabricaMissao());
    }

    public MissaoMarteGame(ReprodutorAudio audio, Relogio relogio, Random sorteio, FabricaMissao fabrica) {
        this.audio = audio;
        this.relogio = relogio != null ? relogio : Relogio.sistema();
        this.sorteio = sorteio != null ? sorteio : new Random();
        this.fabrica = fabrica != null ? fabrica : new FabricaMissao();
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
        iniciarPartidaComMissao(missao, dificuldadeAtual);
    }

    public void iniciarPartidaComMissao(Missao missao, Dificuldade dificuldade) {
        if (dificuldade != null) {
            this.dificuldadeAtual = dificuldade;
        }
        sessaoAtual = new SessaoPartida(missao, dificuldadeAtual, sorteio, relogio);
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
