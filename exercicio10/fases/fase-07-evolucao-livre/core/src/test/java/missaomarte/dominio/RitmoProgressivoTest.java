package missaomarte.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RitmoProgressivoTest {

    private final RitmoProgressivo ritmo = new RitmoProgressivo();

    @Test
    void comecaComUmPasso() {
        assertEquals(1, ritmo.passos(0));
        assertEquals(1, ritmo.passos(7));
    }

    @Test
    void aceleraACadaOitoTurnos() {
        assertEquals(2, ritmo.passos(8));
        assertEquals(2, ritmo.passos(15));
        assertEquals(3, ritmo.passos(16));
    }

    @Test
    void naoPassaDoMaximo() {
        assertEquals(3, ritmo.passos(500));
    }

    @Test
    void turnoNegativoNaoQuebra() {
        assertEquals(1, ritmo.passos(-3));
    }
}
