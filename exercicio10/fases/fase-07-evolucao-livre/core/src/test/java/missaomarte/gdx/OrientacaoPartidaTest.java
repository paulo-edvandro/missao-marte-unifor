package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import java.util.Random;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrientacaoPartidaTest {
    @Test void orientaBuscaEmbarqueEVoltaSemAlterarRegrasDeEntrega() {
        Missao m = new Missao(new Nave(2), 5);
        m.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        TelaPartida tela = new TelaPartida(new SessaoPartida(m, Dificuldade.FACIL, new Random(0)), new AudioSilencioso());
        assertTrue(tela.objetivoAtual().startsWith("Encontre"));
        tela.encaminharAcao(Acao.DIREITA);
        assertTrue(tela.objetivoAtual().contains("EMBARCAR"));
        tela.encaminharAcao(Acao.EMBARCAR);
        assertTrue(tela.objetivoAtual().startsWith("Volte"));
        assertEquals(1, m.getABordo());
        tela.encaminharAcao(Acao.ESQUERDA);
        assertEquals(1, m.getEntregues());
        tela.dispose();
    }

    @Test void distanciaEscolheAlvoMaisProximoEAtualizaAposEmbarque() {
        Missao m = new Missao(new Nave(2), 5);
        m.adicionarPassageiro(new Passageiro("Distante", 4, 3, 10));
        m.adicionarPassageiro(new Passageiro("Perto", 1, 0, 10));
        TelaPartida tela = new TelaPartida(new SessaoPartida(m, Dificuldade.FACIL, new Random(0)), new AudioSilencioso());
        assertTrue(tela.objetivoAtual().contains("1 passo(s)"));
        tela.encaminharAcao(Acao.DIREITA);
        tela.encaminharAcao(Acao.EMBARCAR);
        assertTrue(tela.objetivoAtual().contains("6 passo(s)"));
        assertEquals(1, m.getABordo());
        tela.dispose();
    }

    @Test void escapeEQProtegemContraAbandonoAcidental() {
        Missao m=new Missao(new Nave(2),5);
        m.adicionarPassageiro(new Passageiro("Ana",3,0,10));
        SessaoPartida sessao=new SessaoPartida(m,Dificuldade.FACIL,new Random(0));
        TelaPartida tela=new TelaPartida(sessao,new AudioSilencioso());
        tela.getEntradaCombinada().keyDown(Keys.ESCAPE);
        assertTrue(tela.isPausada());
        tela.getEntradaCombinada().keyDown(Keys.ESCAPE);
        assertFalse(tela.isPausada());
        tela.getEntradaCombinada().keyDown(Keys.Q);
        tela.getEntradaCombinada().keyDown(Keys.Q);
        assertTrue(tela.isPausada());
        assertEquals(missaomarte.aplicacao.Situacao.EM_ANDAMENTO,sessao.getSituacao());
        assertEquals(0,sessao.getMovimentos());
        tela.dispose();
    }

    @Test void pPausaSemGastarTurnoEBloqueiaMovimentoAteRetomar() {
        Missao m = new Missao(new Nave(2), 5);
        m.adicionarPassageiro(new Passageiro("Ana", 3, 0, 10));
        SessaoPartida sessao = new SessaoPartida(m, Dificuldade.FACIL, new Random(0));
        TelaPartida tela = new TelaPartida(sessao, new AudioSilencioso());
        tela.getEntradaCombinada().keyDown(Keys.P);
        tela.getEntradaCombinada().keyDown(Keys.RIGHT);
        assertTrue(tela.isPausada());
        assertEquals(0, sessao.getMovimentos());
        tela.getEntradaCombinada().keyDown(Keys.P);
        tela.getEntradaCombinada().keyDown(Keys.RIGHT);
        assertFalse(tela.isPausada());
        assertEquals(1, sessao.getMovimentos());
        assertEquals(1, m.getNave().getX());
        tela.dispose();
    }
}
