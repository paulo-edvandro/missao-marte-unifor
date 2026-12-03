package missaomarte.dominio;

import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MissaoRitmoTest {

    private Random sempreParaFrente() {
        return new Random() {
            @Override
            public int nextInt(int limite) {
                return 2;
            }
        };
    }

    private Missao missaoComPerigoEm(int x, int y) {
        Missao missao = new Missao(new Nave(2), 9);
        missao.adicionarPerigo(new Perigo(x, y));
        return missao;
    }

    @Test
    void umPassoMoveUmaCelula() {
        Missao missao = missaoComPerigoEm(4, 4);

        missao.moverPerigos(sempreParaFrente(), 1);

        assertEquals(5, missao.getPerigos().get(0).getX());
        assertEquals(5, missao.getPerigos().get(0).getY());
    }

    @Test
    void tresPassosMovemTresCelulas() {
        Missao missao = missaoComPerigoEm(4, 4);

        missao.moverPerigos(sempreParaFrente(), 3);

        assertEquals(7, missao.getPerigos().get(0).getX());
        assertEquals(7, missao.getPerigos().get(0).getY());
    }

    @Test
    void naoPassaDoLimiteDoMapa() {
        Missao missao = missaoComPerigoEm(8, 8);

        missao.moverPerigos(sempreParaFrente(), 3);

        assertEquals(9, missao.getPerigos().get(0).getX());
        assertEquals(9, missao.getPerigos().get(0).getY());
    }
}
