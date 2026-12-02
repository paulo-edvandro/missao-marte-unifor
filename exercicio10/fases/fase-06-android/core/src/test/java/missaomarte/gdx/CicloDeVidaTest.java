package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.FabricaMissao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.gdx.PainelToque.BotaoToque;
import missaomarte.gdx.TelaPartida.AcaoPausa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CicloDeVidaTest {

    private static final Random SORTEIO_PARADO = new Random(0) {
        @Override
        public int nextInt(int bound) {
            return 1;
        }
    };

    private static FabricaMissao fabricaSimples() {
        return new FabricaMissao() {
            @Override
            public Missao criar(int limite, Random sorteio) {
                Missao missao = new Missao(new Nave(2), 3);
                missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
                return missao;
            }
        };
    }

    @Test
    void pausePreservaEstadoEBloqueiaMovimentosEResumePermiteRetomarComSeguranca() {
        AtomicLong relogio = new AtomicLong(10_000L);
        AudioSilencioso audio = new AudioSilencioso();
        MissaoMarteGame jogo = new MissaoMarteGame(audio, relogio::get, SORTEIO_PARADO, fabricaSimples());
        jogo.create();
        jogo.iniciarNovaPartida(Dificuldade.FACIL);

        TelaPartida partida = assertInstanceOf(TelaPartida.class, jogo.getScreen());
        SessaoPartida sessao = partida.getSessao();

        // Move para (1,0) antes de pausar
        partida.getEntradaCombinada().keyDown(Keys.RIGHT);
        assertEquals(1, sessao.getMissao().getNave().getX());
        int pontosAntes = sessao.getPontos();
        int vidasAntes = sessao.getMissao().getNave().getVidas();
        int movimentosAntes = sessao.getMovimentos();

        // Ciclo de vida: aplicativo vai para segundo plano (pause)
        jogo.pause();
        assertTrue(jogo.isPausado());
        assertTrue(partida.isPausada());

        // Entradas de teclado e toque no D-pad sao ignoradas enquanto pausada
        partida.getEntradaCombinada().keyDown(Keys.LEFT);
        partida.getControleTeclado().keyDown(Keys.D);
        BotaoToque<Acao> btnDireita = partida.getPainelToque().buscarBotao(Acao.DIREITA).orElseThrow();
        partida.getEntradaCombinada().touchDown(
                Math.round(btnDireita.getCentroX()),
                Math.round(600f - btnDireita.getCentroY()),
                0, 0);

        assertEquals(1, sessao.getMissao().getNave().getX());
        assertEquals(pontosAntes, sessao.getPontos());
        assertEquals(vidasAntes, sessao.getMissao().getNave().getVidas());
        assertEquals(movimentosAntes, sessao.getMovimentos());

        // Aplicativo volta para primeiro plano (resume) mantendo pausa segura ate retomar
        jogo.resume();
        assertFalse(jogo.isPausado());
        assertTrue(partida.isPausada());

        // Jogador toca no botao RETOMAR PARTIDA
        BotaoToque<AcaoPausa> btnRetomar = partida.getPainelPausa().buscarBotao(AcaoPausa.RETOMAR).orElseThrow();
        assertTrue(partida.getEntradaCombinada().touchDown(
                Math.round(btnRetomar.getCentroX()),
                Math.round(600f - btnRetomar.getCentroY()),
                0, 0));
        assertFalse(partida.isPausada());

        // Acoes voltam a funcionar normalmente mantendo o progresso anterior
        partida.getEntradaCombinada().keyDown(Keys.SPACE); // embarca em (1,0)
        partida.getEntradaCombinada().keyDown(Keys.LEFT);  // retorna para (0,0) -> VITORIA

        TelaFimPartida fim = assertInstanceOf(TelaFimPartida.class, jogo.getScreen());
        assertEquals(Situacao.VITORIA, fim.getSessao().getSituacao());

        jogo.dispose();
        assertTrue(audio.isDescartado());
        assertNull(jogo.getScreen());
    }

    @Test
    void botaoVoltarNavegaDeFormaConsistenteEmTodasAsTelasSemJanelaOpenGL() {
        AudioSilencioso audio = new AudioSilencioso();
        MissaoMarteGame jogo = new MissaoMarteGame(audio, () -> 1_000L, SORTEIO_PARADO, fabricaSimples());
        jogo.create();

        // 1. TelaConta -> BACK retorna para TelaInicio
        jogo.abrirConta();
        TelaConta conta = assertInstanceOf(TelaConta.class, jogo.getScreen());
        assertTrue(conta.processarTecla(Keys.BACK));
        assertInstanceOf(TelaInicio.class, jogo.getScreen());

        // 2. TelaPartida -> BACK alterna pausa sem encerrar a partida abruptamente
        jogo.iniciarNovaPartida(Dificuldade.MEDIO);
        TelaPartida partida = assertInstanceOf(TelaPartida.class, jogo.getScreen());
        assertFalse(partida.isPausada());
        assertTrue(partida.getEntradaCombinada().keyDown(Keys.BACK));
        assertTrue(partida.isPausada());
        assertInstanceOf(TelaPartida.class, jogo.getScreen());
        assertTrue(partida.getEntradaCombinada().keyDown(Keys.BACK));
        assertFalse(partida.isPausada());

        // 3. TelaFimPartida -> BACK retorna para TelaInicio
        partida.encaminharAcao(Acao.ABANDONAR);
        TelaFimPartida fim = assertInstanceOf(TelaFimPartida.class, jogo.getScreen());
        assertTrue(fim.processarTecla(Keys.BACK));
        TelaInicio inicio = assertInstanceOf(TelaInicio.class, jogo.getScreen());

        // 4. TelaInicio -> BACK solicita encerramento do aplicativo
        assertFalse(inicio.isSaidaSolicitada());
        assertTrue(inicio.processarTecla(Keys.BACK));
        assertTrue(inicio.isSaidaSolicitada());

        jogo.dispose();
        assertTrue(inicio.isDescartada());
        assertNull(jogo.getScreen());
    }
}
