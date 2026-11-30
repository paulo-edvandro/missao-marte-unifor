package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.FabricaMissao;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrocaTelasTest {

    private static final Random SORTEIO_PARADO = new Random(0) {
        @Override
        public int nextInt(int bound) {
            return 1;
        }
    };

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

    @Test
    void partidaCompletaPorTecladoDoInicioAVitoriaEDerrotaSemJanelaAudioOuRelogioReal() {
        AtomicLong relogioSimulado = new AtomicLong(100_000L);
        AudioSilencioso audio = new AudioSilencioso();
        FabricaMissao fabricaDeterministica = new FabricaMissao() {
            @Override
            public Missao criar(int limite, Random sorteio) {
                Missao missao = new Missao(new Nave(2), 3);
                missao.adicionarPassageiro(new Passageiro("Ast. Maria", 1, 0, 10));
                missao.adicionarPerigo(new Perigo(0, 1));
                return missao;
            }
        };

        MissaoMarteGame jogo = new MissaoMarteGame(audio, relogioSimulado::get, SORTEIO_PARADO, fabricaDeterministica);
        jogo.create();

        // 1. TelaInicio -> seleciona dificuldade FACIL (30 pts) e pressiona ENTER
        TelaInicio inicio = assertInstanceOf(TelaInicio.class, jogo.getScreen());
        inicio.processarTecla(Keys.NUM_1);
        inicio.processarTecla(Keys.ENTER);

        // 2. TelaPartida -> joga via ControleTeclado até vencer
        TelaPartida partidaVitoria = assertInstanceOf(TelaPartida.class, jogo.getScreen());
        relogioSimulado.addAndGet(14_000L);
        partidaVitoria.getControleTeclado().keyDown(Keys.RIGHT); // move para (1,0)
        partidaVitoria.getControleTeclado().keyDown(Keys.SPACE); // embarca passageiro
        relogioSimulado.addAndGet(11_000L);
        partidaVitoria.getControleTeclado().keyDown(Keys.LEFT);  // retorna para (0,0) e entrega

        // 3. Verifica transição automática para TelaFimPartida com VITORIA e 25s de duração
        assertTrue(partidaVitoria.isDescartada());
        TelaFimPartida fimVitoria = assertInstanceOf(TelaFimPartida.class, jogo.getScreen());
        assertEquals(Situacao.VITORIA, fimVitoria.getSessao().getSituacao());
        assertEquals(25L, fimVitoria.getSessao().getDuracaoSegundos());
        assertTrue(fimVitoria.formatarResumoFinal().contains("Duracao total: 25 s"));
        assertEquals(List.of("MOVIMENTO", "EMBARQUE", "RESGATE", "VITORIA"), audio.getEventos());

        // 4. Pressiona ENTER na TelaFimPartida para jogar novamente e testar DERROTA por colisões
        fimVitoria.processarTecla(Keys.ENTER);
        assertTrue(fimVitoria.isDescartada());
        TelaPartida partidaDerrota = assertInstanceOf(TelaPartida.class, jogo.getScreen());

        relogioSimulado.addAndGet(9_000L);
        partidaDerrota.getControleTeclado().keyDown(Keys.S); // (0,1) -> 1ª colisão
        partidaDerrota.getControleTeclado().keyDown(Keys.W); // (0,0)
        partidaDerrota.getControleTeclado().keyDown(Keys.S); // (0,1) -> 2ª colisão
        partidaDerrota.getControleTeclado().keyDown(Keys.W); // (0,0)
        relogioSimulado.addAndGet(6_000L);
        partidaDerrota.getControleTeclado().keyDown(Keys.S); // (0,1) -> 3ª colisão -> DERROTA

        TelaFimPartida fimDerrota = assertInstanceOf(TelaFimPartida.class, jogo.getScreen());
        assertEquals(Situacao.DERROTA, fimDerrota.getSessao().getSituacao());
        assertEquals(15L, fimDerrota.getSessao().getDuracaoSegundos());
        assertEquals(3, audio.getColisoes());
        assertEquals(1, audio.getDerrotas());

        jogo.dispose();
        assertTrue(audio.isDescartado());
    }
}
