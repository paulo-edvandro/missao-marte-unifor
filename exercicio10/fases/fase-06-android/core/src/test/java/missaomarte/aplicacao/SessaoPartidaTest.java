package missaomarte.aplicacao;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SessaoPartidaTest {

    private SessaoPartida sessaoComPassageiro() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        return new SessaoPartida(missao, 20, new Random(1));
    }

    @Test
    void moverCustaUmPonto() {
        SessaoPartida sessao = sessaoComPassageiro();

        sessao.executar(Acao.CIMA);

        assertEquals(19, sessao.getPontos());
        assertEquals(1, sessao.getMovimentos());
    }

    @Test
    void embarcarSomaOsPontosDoPassageiro() {
        SessaoPartida sessao = sessaoComPassageiro();

        sessao.executar(Acao.DIREITA);
        sessao.executar(Acao.EMBARCAR);

        assertEquals(29, sessao.getPontos());
        assertEquals(1, sessao.getMissao().getABordo());
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
    }

    @Test
    void entregarNaBaseTerminaComVitoria() {
        SessaoPartida sessao = sessaoComPassageiro();

        sessao.executar(Acao.DIREITA);
        sessao.executar(Acao.EMBARCAR);
        sessao.executar(Acao.ESQUERDA);

        assertEquals(Situacao.VITORIA, sessao.getSituacao());
        assertEquals(1, sessao.getMissao().getEntregues());
    }

    @Test
    void abandonarEncerraAMissao() {
        SessaoPartida sessao = sessaoComPassageiro();

        sessao.executar(Acao.ABANDONAR);

        assertEquals(Situacao.ABANDONO, sessao.getSituacao());
    }

    @Test
    void comandoInvalidoNaoCustaPonto() {
        SessaoPartida sessao = sessaoComPassageiro();

        sessao.executar(Acao.INVALIDA);

        assertEquals(20, sessao.getPontos());
        assertEquals(Aviso.COMANDO_INVALIDO, sessao.getAviso());
    }

    @Test
    void medeDuracaoSegundosComRelogioInjetavelECongelaAoEncerrar() {
        AtomicLong instanteMillis = new AtomicLong(10_000L);
        Relogio relogio = instanteMillis::get;

        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 20, new Random(1), relogio);

        assertEquals(0L, sessao.getDuracaoSegundos());

        instanteMillis.addAndGet(15_400L);
        assertEquals(15L, sessao.getDuracaoSegundos());

        instanteMillis.addAndGet(30_600L);
        sessao.executar(Acao.ABANDONAR);
        assertEquals(46L, sessao.getDuracaoSegundos());

        instanteMillis.addAndGet(99_000L);
        assertEquals(46L, sessao.getDuracaoSegundos());
    }
}
