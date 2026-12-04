package missaomarte.dominio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TipoPassageiroTest {

    @Test
    void possuiTresPerfisComRotulosDeDominio() {
        assertEquals(3, TipoPassageiro.values().length);
        assertEquals("Astronauta", TipoPassageiro.ASTRONAUTA.getRotulo());
        assertEquals("Engenheiro", TipoPassageiro.ENGENHEIRO.getRotulo());
        assertEquals("Professor", TipoPassageiro.PROFESSOR.getRotulo());
    }

    @Test
    void construtorDeQuatroArgumentosUsaAstronautaComoPadrao() {
        Passageiro passageiro = new Passageiro("Ana", 1, -2, 10);

        assertEquals("Ana", passageiro.getNome());
        assertEquals(TipoPassageiro.ASTRONAUTA, passageiro.getTipo());
        assertEquals(1, passageiro.getX());
        assertEquals(-2, passageiro.getY());
        assertEquals(10, passageiro.getPontos());
    }

    @Test
    void construtorDeCincoArgumentosPreservaPerfilETrataNuloComSeguranca() {
        Passageiro engenheiro = new Passageiro("Eng. Rosa", TipoPassageiro.ENGENHEIRO, 2, 3, 10);
        Passageiro professor = new Passageiro("Prof. Silva", TipoPassageiro.PROFESSOR, -1, 4, 15);
        Passageiro nulo = new Passageiro("Sem Tipo", null, 0, 1, 10);

        assertEquals(TipoPassageiro.ENGENHEIRO, engenheiro.getTipo());
        assertEquals(TipoPassageiro.PROFESSOR, professor.getTipo());
        assertEquals(TipoPassageiro.ASTRONAUTA, nulo.getTipo());
    }
}
