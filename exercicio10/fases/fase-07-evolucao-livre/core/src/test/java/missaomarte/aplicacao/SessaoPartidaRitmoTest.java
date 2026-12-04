package missaomarte.aplicacao;

import java.util.Random;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.dominio.RitmoDosPerigos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SessaoPartidaRitmoTest {

    private Random sempreParaFrente() {
        return new Random() {
            @Override
            public int nextInt(int limite) {
                return 2;
            }
        };
    }

    private SessaoPartida sessao(RitmoDosPerigos ritmo) {
        Missao missao = new Missao(new Nave(2), 9);
        missao.adicionarPassageiro(new Passageiro("Ana", 5, 5, 10));
        missao.adicionarPerigo(new Perigo(4, 4));
        return new SessaoPartida(missao, 20, sempreParaFrente(), () -> 0L, ritmo);
    }

    @Test
    void cadaComandoContaUmTurno() {
        SessaoPartida sessao = sessao(turno -> 1);

        sessao.executar(Acao.CIMA);
        sessao.executar(Acao.CIMA);

        assertEquals(2, sessao.getTurnos());
    }

    @Test
    void comandoInvalidoNaoContaTurno() {
        SessaoPartida sessao = sessao(turno -> 1);

        sessao.executar(Acao.INVALIDA);

        assertEquals(0, sessao.getTurnos());
    }

    @Test
    void embarqueSemPassageiroNaoContaTurno() {
        SessaoPartida sessao = sessao(turno -> 1);

        sessao.executar(Acao.EMBARCAR);

        assertEquals(0, sessao.getTurnos());
    }

    @Test
    void oRitmoDefineQuantosPassosOPerigoAnda() {
        SessaoPartida sessao = sessao(turno -> 3);

        sessao.executar(Acao.CIMA);
        assertEquals(4, sessao.getMissao().getPerigos().get(0).getX());
        assertEquals(4, sessao.getMissao().getPerigos().get(0).getY());

        sessao.atualizar(SessaoPartida.INTERVALO_PERIGOS_PADRAO);

        assertEquals(7, sessao.getMissao().getPerigos().get(0).getX());
        assertEquals(7, sessao.getMissao().getPerigos().get(0).getY());
    }

    @Test
    void partidaNovaComecaComUmPasso() {
        SessaoPartida sessao = new SessaoPartida(new Missao(new Nave(2), 9), 20, new Random(1));

        assertEquals(1, sessao.getPassosDosPerigos());
    }
}
