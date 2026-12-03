package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TelaPartidaTest {

    @Test
    void encaminhaAcaoDiretamenteParaSessao() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 20, new Random(1));
        TelaPartida tela = new TelaPartida(sessao);

        tela.encaminharAcao(Acao.DIREITA);
        tela.encaminharAcao(Acao.EMBARCAR);

        assertSame(sessao, tela.getSessao());
        assertEquals(29, sessao.getPontos());
        assertEquals(1, sessao.getMissao().getABordo());
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
    }

    @Test
    void controleTecladoDaTelaRepassaTeclasParaSessao() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 20, new Random(1));
        TelaPartida tela = new TelaPartida(sessao);

        tela.getControleTeclado().keyDown(Keys.D);
        tela.getControleTeclado().keyDown(Keys.C);

        assertEquals(29, sessao.getPontos());
        assertEquals(1, sessao.getMissao().getABordo());
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
    }

    @Test
    void hudETelaFimRefletemEstadoDoDominioETempoDecorrido() {
        AtomicLong relogioMillis = new AtomicLong(5_000L);
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, Dificuldade.FACIL, new Random(1), relogioMillis::get);
        TelaPartida telaPartida = new TelaPartida(sessao);

        relogioMillis.addAndGet(12_000L);
        telaPartida.encaminharAcao(Acao.DIREITA);
        telaPartida.encaminharAcao(Acao.EMBARCAR);

        String hud = telaPartida.formatarResumoHud();
        assertTrue(hud.contains("Dificuldade: FACIL"));
        assertTrue(hud.contains("Pontos: 39"));
        assertTrue(hud.contains("Vidas: 3"));
        assertTrue(hud.contains("Movimentos: 1"));
        assertTrue(hud.contains("Perigos: 1 passo(s)"));
        assertTrue(hud.contains("1/2 a bordo"));
        assertTrue(hud.contains("0/1 entregues"));
        assertTrue(hud.contains("Tempo: 12s"));
        assertTrue(hud.contains("Passageiro embarcado!"));

        relogioMillis.addAndGet(8_000L);
        telaPartida.encaminharAcao(Acao.ESQUERDA);

        TelaFimPartida telaFim = new TelaFimPartida(sessao, null, null);
        String resumoFim = telaFim.formatarResumoFinal();
        assertTrue(resumoFim.contains("VITORIA NA MISSAO"));
        assertTrue(resumoFim.contains("Dificuldade: FACIL"));
        assertTrue(resumoFim.contains("Pontuacao final: 38"));
        assertTrue(resumoFim.contains("Movimentos: 2"));
        assertTrue(resumoFim.contains("Passageiros salvos: 1 de 1"));
        assertTrue(resumoFim.contains("Duracao total: 20 s"));
    }

    @Test
    void geradorSpritesModoHeadlessFazDisposeComSeguranca() {
        GeradorSprites gerador = new GeradorSprites();
        gerador.dispose();
        assertTrue(gerador.isDescartado());
    }
}
