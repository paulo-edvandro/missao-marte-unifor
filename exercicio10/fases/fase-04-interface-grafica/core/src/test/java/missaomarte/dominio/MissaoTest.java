package missaomarte.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MissaoTest {

    private Missao missaoComPassageiroNaBase() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 0, 0, 10));
        return missao;
    }

    @Test
    void achaPassageiroNaPosicaoDaNave() {
        Missao missao = missaoComPassageiroNaBase();

        assertEquals("Ana", missao.passageiroNaPosicao().getNome());
    }

    @Test
    void naoAchaPassageiroLonge() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 2, 2, 10));

        assertNull(missao.passageiroNaPosicao());
    }

    @Test
    void respeitaACapacidadeDaNave() {
        Missao missao = missaoComPassageiroNaBase();
        missao.adicionarPassageiro(new Passageiro("Bia", 0, 0, 10));
        missao.adicionarPassageiro(new Passageiro("Caio", 0, 0, 10));

        assertTrue(missao.embarcar(missao.passageiroNaPosicao()));
        assertTrue(missao.embarcar(missao.passageiroNaPosicao()));
        assertFalse(missao.embarcar(missao.passageiroNaPosicao()));
    }

    @Test
    void desembarcarSomaEntregues() {
        Missao missao = missaoComPassageiroNaBase();
        missao.embarcar(missao.passageiroNaPosicao());

        missao.desembarcar();

        assertEquals(1, missao.getEntregues());
        assertEquals(0, missao.getABordo());
        assertTrue(missao.todosEntregues());
    }

    @Test
    void baseNaoFicaLivre() {
        Missao missao = new Missao(new Nave(2), 3);

        assertFalse(missao.posicaoLivre(0, 0));
        assertTrue(missao.posicaoLivre(1, 1));
    }
}
