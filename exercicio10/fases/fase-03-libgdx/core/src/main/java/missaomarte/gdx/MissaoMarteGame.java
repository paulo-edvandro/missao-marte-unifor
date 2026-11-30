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
    private SessaoPartida sessaoAtual;
    private int largura;
    private int altura;

    @Override
    public void create() {
        largura = Gdx.graphics.getWidth();
        altura = Gdx.graphics.getHeight();
        iniciarNovaPartida();
    }

    public void iniciarNovaPartida() {
        Missao missao = fabrica.criar(LIMITE_PADRAO, sorteio);
        sessaoAtual = new SessaoPartida(missao, Dificuldade.MEDIO.getPontosIniciais(), sorteio);
        trocarTela(new TelaPartida(sessaoAtual));
    }

    public void trocarTela(Screen novaTela) {
        Screen anterior = getScreen();
        setScreen(novaTela);
        if (anterior != null) {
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
        super.dispose();
        if (atual != null) {
            atual.dispose();
        }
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
