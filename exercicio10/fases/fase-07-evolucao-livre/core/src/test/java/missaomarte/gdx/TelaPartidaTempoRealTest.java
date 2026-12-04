package missaomarte.gdx;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.gdx.FeedbackPartida.TipoEfeitoVisual;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TelaPartidaTempoRealTest {

    private static Random sorteioFixo(int resultadoNextInt) {
        return new Random(0) {
            @Override
            public int nextInt(int bound) {
                return resultadoNextInt;
            }
        };
    }

    @Test
    void pausaCongelaPerigosERetomarVoltaAAvancarComTravaContraSalto() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        missao.adicionarPerigo(new Perigo(-3, -3));
        SessaoPartida sessao = new SessaoPartida(missao, 20, sorteioFixo(2), () -> 0L, turno -> 1, 0.5f);
        TelaPartida tela = new TelaPartida(sessao, new AudioSilencioso());

        tela.pausar();
        assertTrue(tela.isPausada());
        for (int i = 0; i < 20; i++) {
            assertFalse(tela.atualizarSimulacao(0.1f));
        }
        assertEquals(-3, missao.getPerigos().get(0).getX());
        assertEquals(-3, missao.getPerigos().get(0).getY());

        tela.retomar();
        assertFalse(tela.isPausada());

        // Um unico delta gigante (5.0s) sofre clamp para 0.1s, evitando salto multiplo de ticks
        assertFalse(tela.atualizarSimulacao(5.0f));
        assertEquals(-3, missao.getPerigos().get(0).getX());

        // Mais 4 frames de 0.1s completam 0.5s e disparam exatamente 1 tick
        assertFalse(tela.atualizarSimulacao(0.1f));
        assertFalse(tela.atualizarSimulacao(0.1f));
        assertFalse(tela.atualizarSimulacao(0.1f));
        assertTrue(tela.atualizarSimulacao(0.1f));
        assertEquals(-2, missao.getPerigos().get(0).getX());
        assertEquals(-2, missao.getPerigos().get(0).getY());

        tela.dispose();
    }

    @Test
    void colisaoEDerrotaComNaveParadaAcionamFeedbackEEncerramento() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        missao.adicionarPerigo(new Perigo(0, 0));
        SessaoPartida sessao = new SessaoPartida(missao, 20, sorteioFixo(1), () -> 0L, turno -> 1, 0.1f);
        AudioSilencioso audio = new AudioSilencioso();
        AtomicInteger encerramentos = new AtomicInteger();
        TelaPartida tela = new TelaPartida(s -> encerramentos.incrementAndGet(), sessao, audio);

        // 1ª colisão com nave parada
        assertTrue(tela.atualizarSimulacao(0.1f));
        assertEquals(2, missao.getNave().getVidas());
        assertEquals(Aviso.COLISAO, sessao.getAviso());
        assertEquals(TipoEfeitoVisual.COLISAO, tela.getFeedback().getEfeitoAtual());
        assertEquals(1, audio.getColisoes());
        assertEquals(0, encerramentos.get());

        // 2ª e 3ª colisões levam à derrota e notificam encerramento
        assertTrue(tela.atualizarSimulacao(0.1f));
        assertTrue(tela.atualizarSimulacao(0.1f));
        assertEquals(Situacao.DERROTA, sessao.getSituacao());
        assertEquals(3, audio.getColisoes());
        assertEquals(1, audio.getDerrotas());
        assertEquals(1, encerramentos.get());

        // Após encerrada, atualizarSimulacao é no-op
        assertFalse(tela.atualizarSimulacao(0.1f));
        assertEquals(3, audio.getColisoes());

        tela.dispose();
    }

    @Test
    void reagirAposTickNaoRepeteSomDeEmbarqueAnteriorSemColisao() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        missao.adicionarPerigo(new Perigo(-4, -4));
        SessaoPartida sessao = new SessaoPartida(missao, 20, sorteioFixo(1), () -> 0L, turno -> 1, 0.1f);
        AudioSilencioso audio = new AudioSilencioso();
        TelaPartida tela = new TelaPartida(sessao, audio);

        tela.encaminharAcao(Acao.DIREITA);
        tela.encaminharAcao(Acao.EMBARCAR);
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
        assertEquals(List.of("MOVIMENTO", "EMBARQUE"), audio.getEventos());

        // Ticks sem colisao nao repetem som de embarque nem disparam colisao
        assertTrue(tela.atualizarSimulacao(0.1f));
        assertTrue(tela.atualizarSimulacao(0.1f));
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
        assertEquals(1, audio.getEmbarques());
        assertEquals(0, audio.getColisoes());
        assertEquals(List.of("MOVIMENTO", "EMBARQUE"), audio.getEventos());

        tela.dispose();
    }
}
