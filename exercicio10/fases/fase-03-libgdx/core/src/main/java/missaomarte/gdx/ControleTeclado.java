package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import java.util.function.Consumer;
import missaomarte.aplicacao.Acao;

public class ControleTeclado extends InputAdapter {
    private final Consumer<Acao> destinoAcao;

    public ControleTeclado(Consumer<Acao> destinoAcao) {
        this.destinoAcao = destinoAcao;
    }

    public static Acao traduzirTecla(int keycode) {
        return switch (keycode) {
            case Keys.W, Keys.UP -> Acao.CIMA;
            case Keys.S, Keys.DOWN -> Acao.BAIXO;
            case Keys.A, Keys.LEFT -> Acao.ESQUERDA;
            case Keys.D, Keys.RIGHT -> Acao.DIREITA;
            case Keys.C, Keys.SPACE, Keys.ENTER -> Acao.EMBARCAR;
            case Keys.Q, Keys.ESCAPE -> Acao.ABANDONAR;
            default -> Acao.INVALIDA;
        };
    }

    @Override
    public boolean keyDown(int keycode) {
        Acao acao = traduzirTecla(keycode);
        destinoAcao.accept(acao);
        return true;
    }
}
