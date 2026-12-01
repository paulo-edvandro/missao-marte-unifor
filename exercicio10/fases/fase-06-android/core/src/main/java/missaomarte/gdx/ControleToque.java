package missaomarte.gdx;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Adaptador de entrada por toque/clique desacoplado de regras de negocio.
 * Converte coordenadas de toque da tela para coordenadas de UI e encaminha a acao do botao atingido.
 */
public class ControleToque<T> extends InputAdapter {
    @FunctionalInterface
    public interface ConversorCoordenadas {
        Vector2 paraCoordenadasUi(int screenX, int screenY);
    }

    private final PainelToque<T> painel;
    private final Consumer<T> destinoAcao;
    private final ConversorCoordenadas conversor;

    public ControleToque(PainelToque<T> painel, Consumer<T> destinoAcao, Supplier<Float> alturaTela) {
        this(painel, destinoAcao, (screenX, screenY) -> new Vector2(screenX, alturaTela.get() - screenY));
    }

    public ControleToque(PainelToque<T> painel, Consumer<T> destinoAcao, ConversorCoordenadas conversor) {
        this.painel = Objects.requireNonNull(painel, "painel nao pode ser nulo");
        this.destinoAcao = Objects.requireNonNull(destinoAcao, "destinoAcao nao pode ser nulo");
        this.conversor = Objects.requireNonNull(conversor, "conversor nao pode ser nulo");
    }

    public PainelToque<T> getPainel() {
        return painel;
    }

    public boolean processarToqueUi(float x, float y) {
        Optional<T> acao = painel.localizarAcao(x, y);
        if (acao.isPresent()) {
            destinoAcao.accept(acao.get());
            return true;
        }
        return false;
    }

    public boolean processarToqueTela(int screenX, int screenY) {
        Vector2 pontoUi = conversor.paraCoordenadasUi(screenX, screenY);
        return processarToqueUi(pontoUi.x, pontoUi.y);
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        return processarToqueTela(screenX, screenY);
    }
}
