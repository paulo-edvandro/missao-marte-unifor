package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import java.util.concurrent.atomic.AtomicInteger;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Dificuldade;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrocaTelasTest {

    private static class TelaFake extends ScreenAdapter {
        private final AtomicInteger shows = new AtomicInteger();
        private final AtomicInteger hides = new AtomicInteger();
        private final AtomicInteger disposes = new AtomicInteger();

        @Override
        public void show() {
            shows.incrementAndGet();
        }

        @Override
        public void hide() {
            hides.incrementAndGet();
        }

        @Override
        public void dispose() {
            disposes.incrementAndGet();
        }
    }

    @Test
    void trocarTelaDescartaATelaAnteriorEAtivaANova() {
        MissaoMarteGame jogo = new MissaoMarteGame();
        TelaFake primeira = new TelaFake();
        TelaFake segunda = new TelaFake();

        jogo.trocarTela(primeira);
        assertSame(primeira, jogo.getScreen());
        assertEquals(1, primeira.shows.get());
        assertEquals(0, primeira.disposes.get());

        jogo.trocarTela(segunda);
        assertSame(segunda, jogo.getScreen());
        assertEquals(1, primeira.hides.get());
        assertEquals(1, primeira.disposes.get());
        assertEquals(1, segunda.shows.get());
        assertEquals(0, segunda.disposes.get());
    }

    @Test
    void disposeDoJogoDescartaATelaAtiva() {
        MissaoMarteGame jogo = new MissaoMarteGame();
        TelaFake telaAtiva = new TelaFake();

        jogo.trocarTela(telaAtiva);
        jogo.dispose();

        assertEquals(1, telaAtiva.hides.get());
        assertEquals(1, telaAtiva.disposes.get());
        assertNull(jogo.getScreen());
    }

    @Test
    void fluxoCompletoEntreInicioPartidaEFimDePartidaSemJanela() {
        TelaInicio telaInicio = new TelaInicio(Dificuldade.MEDIO, null);
        telaInicio.processarTecla(Keys.NUM_3);
        assertEquals(Dificuldade.DIFICIL, telaInicio.getDificuldadeSelecionada());
        assertFalse(telaInicio.isDescartada());
        telaInicio.dispose();
        assertTrue(telaInicio.isDescartada());

        MissaoMarteGame jogo = new MissaoMarteGame();

        jogo.abrirTelaInicio();
        TelaInicio inicio = assertInstanceOf(TelaInicio.class, jogo.getScreen());
        inicio.processarTecla(Keys.NUM_1);
        assertEquals(Dificuldade.FACIL, inicio.getDificuldadeSelecionada());

        inicio.processarTecla(Keys.ENTER);
        assertTrue(inicio.isDescartada());
        TelaPartida partida = assertInstanceOf(TelaPartida.class, jogo.getScreen());
        assertEquals(Dificuldade.FACIL.getPontosIniciais(), partida.getSessao().getPontos());

        partida.encaminharAcao(Acao.ABANDONAR);
        assertTrue(partida.isDescartada());
        TelaFimPartida fim = assertInstanceOf(TelaFimPartida.class, jogo.getScreen());
        assertEquals(Situacao.ABANDONO, fim.getSessao().getSituacao());
        assertTrue(fim.descreverResultado().contains("ABANDONADA"));

        fim.processarTecla(Keys.ESCAPE);
        assertTrue(fim.isDescartada());
        TelaInicio novoInicio = assertInstanceOf(TelaInicio.class, jogo.getScreen());

        jogo.dispose();
        assertTrue(novoInicio.isDescartada());
        assertNull(jogo.getScreen());
    }
}
