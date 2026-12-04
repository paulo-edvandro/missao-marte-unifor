package missaomarte.aplicacao;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.TipoPassageiro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FabricaMissaoTest {

    @Test
    void criaCincoPassageirosCobrindoOsTresPerfisEPerigos() {
        FabricaMissao fabrica = new FabricaMissao();

        Missao missao = fabrica.criar(5, new Random(42));

        assertEquals(5, missao.getPassageiros().size());
        assertEquals(3, missao.getPerigos().size());

        Set<TipoPassageiro> perfis = EnumSet.noneOf(TipoPassageiro.class);
        for (Passageiro passageiro : missao.getPassageiros()) {
            perfis.add(passageiro.getTipo());
        }

        assertEquals(EnumSet.allOf(TipoPassageiro.class), perfis);
        assertTrue(missao.getPassageiros().stream().anyMatch(p -> p.getTipo() == TipoPassageiro.ASTRONAUTA));
        assertTrue(missao.getPassageiros().stream().anyMatch(p -> p.getTipo() == TipoPassageiro.ENGENHEIRO));
        assertTrue(missao.getPassageiros().stream().anyMatch(p -> p.getTipo() == TipoPassageiro.PROFESSOR));
    }
}
