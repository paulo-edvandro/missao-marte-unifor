package missaomarte.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NaveTest {

    @Test
    void comecaNaBaseComTresVidas() {
        Nave nave = new Nave(2);

        assertTrue(nave.naBase());
        assertEquals(3, nave.getVidas());
    }

    @Test
    void paraNaBordaDoMapa() {
        Nave nave = new Nave(2);

        nave.mover(-1, 0, 3);
        nave.mover(-1, 0, 3);
        nave.mover(-1, 0, 3);
        nave.mover(-1, 0, 3);

        assertEquals(-3, nave.getX());
    }

    @Test
    void perdeUmaVidaPorVez() {
        Nave nave = new Nave(2);

        nave.perderVida();

        assertEquals(2, nave.getVidas());
    }
}
