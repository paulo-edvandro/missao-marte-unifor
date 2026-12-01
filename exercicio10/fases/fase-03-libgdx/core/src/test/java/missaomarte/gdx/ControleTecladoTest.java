package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import java.util.ArrayList;
import java.util.List;
import missaomarte.aplicacao.Acao;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControleTecladoTest {

    @Test
    void mapeiaTeclasDeMovimentoCorretamente() {
        assertEquals(Acao.CIMA, ControleTeclado.traduzirTecla(Keys.W));
        assertEquals(Acao.CIMA, ControleTeclado.traduzirTecla(Keys.UP));

        assertEquals(Acao.BAIXO, ControleTeclado.traduzirTecla(Keys.S));
        assertEquals(Acao.BAIXO, ControleTeclado.traduzirTecla(Keys.DOWN));

        assertEquals(Acao.ESQUERDA, ControleTeclado.traduzirTecla(Keys.A));
        assertEquals(Acao.ESQUERDA, ControleTeclado.traduzirTecla(Keys.LEFT));

        assertEquals(Acao.DIREITA, ControleTeclado.traduzirTecla(Keys.D));
        assertEquals(Acao.DIREITA, ControleTeclado.traduzirTecla(Keys.RIGHT));
    }

    @Test
    void mapeiaTeclasDeEmbarqueESaidaEInvalidas() {
        assertEquals(Acao.EMBARCAR, ControleTeclado.traduzirTecla(Keys.C));
        assertEquals(Acao.EMBARCAR, ControleTeclado.traduzirTecla(Keys.SPACE));
        assertEquals(Acao.EMBARCAR, ControleTeclado.traduzirTecla(Keys.ENTER));

        assertEquals(Acao.ABANDONAR, ControleTeclado.traduzirTecla(Keys.Q));
        assertEquals(Acao.ABANDONAR, ControleTeclado.traduzirTecla(Keys.ESCAPE));

        assertEquals(Acao.INVALIDA, ControleTeclado.traduzirTecla(Keys.X));
    }

    @Test
    void keyDownApenasRepassaAcaoParaCallbackSemRegrasDeNegocio() {
        List<Acao> recebidas = new ArrayList<>();
        ControleTeclado controle = new ControleTeclado(recebidas::add);

        assertTrue(controle.keyDown(Keys.W));
        assertTrue(controle.keyDown(Keys.RIGHT));
        assertTrue(controle.keyDown(Keys.SPACE));
        assertTrue(controle.keyDown(Keys.ESCAPE));
        assertTrue(controle.keyDown(Keys.Z));

        assertEquals(List.of(
                Acao.CIMA,
                Acao.DIREITA,
                Acao.EMBARCAR,
                Acao.ABANDONAR,
                Acao.INVALIDA
        ), recebidas);
    }
}
