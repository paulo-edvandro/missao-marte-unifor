package missaomarte.aplicacao;

import java.util.Random;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessaoPartidaTempoRealTest {

    private static Random sorteioFixo(int resultadoNextInt) {
        return new Random(0) {
            @Override
            public int nextInt(int bound) {
                return resultadoNextInt;
            }
        };
    }

    @Test
    void perigoAvancaColideEDerrotaComANaveParada() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        // Perigo começa em (-1, -1); com nextInt=2 (dx=+1, dy=+1), no 1º tick chega em (0, 0) sobre a nave parada
        missao.adicionarPerigo(new Perigo(-1, -1));
        SessaoPartida sessao = new SessaoPartida(missao, 20, sorteioFixo(2), () -> 0L, turno -> 1, 1.0f);

        assertFalse(sessao.atualizar(0.5f));
        assertEquals(-1, missao.getPerigos().get(0).getX());
        assertEquals(3, missao.getNave().getVidas());

        // Completa 1.0s -> perigo atinge (0,0) e causa 1ª colisão com nave parada
        assertTrue(sessao.atualizar(0.5f));
        assertEquals(0, missao.getPerigos().get(0).getX());
        assertEquals(0, missao.getPerigos().get(0).getY());
        assertEquals(0, sessao.getMovimentos());
        assertEquals(2, missao.getNave().getVidas());
        assertEquals(Aviso.COLISAO, sessao.getAviso());
        assertEquals(Situacao.EM_ANDAMENTO, sessao.getSituacao());

        // Agora com perigo estacionado em (0,0) (nextInt=1 -> dx=0, dy=0), mais 2 ticks encerram por derrota
        Missao missaoDerrota = new Missao(new Nave(2), 5);
        missaoDerrota.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        missaoDerrota.adicionarPerigo(new Perigo(0, 0));
        SessaoPartida sessaoDerrota = new SessaoPartida(missaoDerrota, 20, sorteioFixo(1), () -> 0L, turno -> 1, 0.5f);

        assertTrue(sessaoDerrota.atualizar(0.5f)); // 2 vidas
        assertTrue(sessaoDerrota.atualizar(0.5f)); // 1 vida
        assertTrue(sessaoDerrota.atualizar(0.5f)); // 0 vidas -> DERROTA

        assertEquals(0, sessaoDerrota.getMovimentos());
        assertEquals(0, missaoDerrota.getNave().getVidas());
        assertEquals(Situacao.DERROTA, sessaoDerrota.getSituacao());
    }

    @Test
    void atualizarNaoApagaAvisoDeEmbarqueEmTickSemColisao() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        missao.adicionarPerigo(new Perigo(-4, -4));
        SessaoPartida sessao = new SessaoPartida(missao, 20, sorteioFixo(1), () -> 0L, turno -> 1, 0.5f);

        sessao.executar(Acao.DIREITA);
        sessao.executar(Acao.EMBARCAR);
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());

        assertFalse(sessao.atualizar(0.25f));
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());

        assertTrue(sessao.atualizar(0.25f));
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
    }

    @Test
    void atualizarIgnoraDeltaInvalidoEEhNoOpAposFimDePartida() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        missao.adicionarPerigo(new Perigo(-2, -2));
        SessaoPartida sessao = new SessaoPartida(missao, 20, sorteioFixo(2), () -> 0L, turno -> 1, 0.5f);

        assertFalse(sessao.atualizar(0f));
        assertFalse(sessao.atualizar(-1.0f));
        assertFalse(sessao.atualizar(Float.NaN));
        assertFalse(sessao.atualizar(Float.POSITIVE_INFINITY));
        assertEquals(-2, missao.getPerigos().get(0).getX());

        sessao.executar(Acao.ABANDONAR);
        assertEquals(Situacao.ABANDONO, sessao.getSituacao());

        assertFalse(sessao.atualizar(2.0f));
        assertEquals(-2, missao.getPerigos().get(0).getX());

        // Comando apos fim de partida tambem eh ignorado
        sessao.executar(Acao.DIREITA);
        assertEquals(0, missao.getNave().getX());
        assertEquals(0, sessao.getMovimentos());
    }
}
