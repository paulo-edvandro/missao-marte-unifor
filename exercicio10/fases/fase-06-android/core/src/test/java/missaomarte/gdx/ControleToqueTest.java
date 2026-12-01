package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.FabricaMissao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.gdx.PainelToque.BotaoToque;
import missaomarte.gdx.TelaConta.AcaoConta;
import missaomarte.gdx.TelaFimPartida.AcaoFim;
import missaomarte.gdx.TelaInicio.AcaoMenu;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControleToqueTest {

    private static final Random SORTEIO_PARADO = new Random(0) {
        @Override
        public int nextInt(int bound) {
            return 1;
        }
    };

    private static <T> boolean tocarBotao(PainelToque<T> painel, ControleToque<T> controle, T acao, float alturaTela) {
        BotaoToque<T> botao = painel.buscarBotao(acao)
                .orElseThrow(() -> new AssertionError("Botao nao encontrado para acao: " + acao));
        int screenX = Math.round(botao.getCentroX());
        int screenY = Math.round(alturaTela - botao.getCentroY());
        return controle.touchDown(screenX, screenY, 0, 0);
    }

    @Test
    void controleToqueApenasConverteCoordenadasERepassaAcaoSemRegrasDeNegocio() {
        PainelToque<Acao> painel = new PainelToque<>();
        painel.adicionar(Acao.CIMA, "^", 100f, 200f, 40f, 40f);
        painel.adicionar(Acao.EMBARCAR, "EMBARCAR", 200f, 100f, 100f, 50f);

        List<Acao> recebidas = new ArrayList<>();
        ControleToque<Acao> controle = new ControleToque<>(painel, recebidas::add, () -> 600f);

        // Toque no centro do botao CIMA (x=120, yUi=220 -> screenY=380)
        assertTrue(controle.touchDown(120, 380, 0, 0));
        // Toque no centro do botao EMBARCAR (x=250, yUi=125 -> screenY=475)
        assertTrue(controle.touchDown(250, 475, 0, 0));
        // Toque fora de qualquer botao nao dispara acao
        assertFalse(controle.touchDown(10, 10, 0, 0));

        assertEquals(List.of(Acao.CIMA, Acao.EMBARCAR), recebidas);
    }

    @Test
    void telaPartidaEncaminhaToquesDoDpadEBotoesParaSessaoEMantemTecladoFuncional() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 20, SORTEIO_PARADO);
        TelaPartida tela = new TelaPartida(sessao, new AudioSilencioso());

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), Acao.DIREITA, 600f));
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), Acao.EMBARCAR, 600f));

        assertEquals(1, sessao.getMissao().getNave().getX());
        assertEquals(0, sessao.getMissao().getNave().getY());
        assertEquals(1, sessao.getMissao().getABordo());
        assertEquals(29, sessao.getPontos());
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());

        // Teclado segue funcionando em paralelo na mesma tela
        assertTrue(tela.getControleTeclado().keyDown(Keys.LEFT));
        assertEquals(0, sessao.getMissao().getNave().getX());
        assertEquals(1, sessao.getMissao().getEntregues());
        assertEquals(Situacao.VITORIA, sessao.getSituacao());
    }

    @Test
    void fluxoCompletoPorToqueEmTodasAsTelasSemJanelaOpenGL() {
        AtomicLong relogioSimulado = new AtomicLong(50_000L);
        AudioSilencioso audio = new AudioSilencioso();
        FabricaMissao fabricaDeterministica = new FabricaMissao() {
            @Override
            public Missao criar(int limite, Random sorteio) {
                Missao missao = new Missao(new Nave(2), 3);
                missao.adicionarPassageiro(new Passageiro("Ast. Lucas", 1, 0, 10));
                missao.adicionarPerigo(new Perigo(0, 1));
                return missao;
            }
        };

        MissaoMarteGame jogo = new MissaoMarteGame(audio, relogioSimulado::get, SORTEIO_PARADO, fabricaDeterministica);
        jogo.create();

        // 1. TelaInicio -> abre TelaConta por toque
        TelaInicio inicio = assertInstanceOf(TelaInicio.class, jogo.getScreen());
        assertTrue(tocarBotao(inicio.getPainelToque(), inicio.getControleToque(), AcaoMenu.ABRIR_CONTA, 600f));

        // 2. TelaConta -> consulta ranking local e volta ao menu inicial por toque
        TelaConta conta = assertInstanceOf(TelaConta.class, jogo.getScreen());
        assertTrue(tocarBotao(conta.getPainelToque(), conta.getControleToque(), AcaoConta.LOCAL, 700f));
        assertEquals("LOCAL", conta.getModo());
        assertTrue(tocarBotao(conta.getPainelToque(), conta.getControleToque(), AcaoConta.VOLTAR_MENU, 700f));

        // 3. TelaInicio -> seleciona FACIL e inicia partida por toque
        TelaInicio inicioNovamente = assertInstanceOf(TelaInicio.class, jogo.getScreen());
        assertTrue(tocarBotao(inicioNovamente.getPainelToque(), inicioNovamente.getControleToque(), AcaoMenu.DIFICULDADE_FACIL, 600f));
        assertEquals(Dificuldade.FACIL, inicioNovamente.getDificuldadeSelecionada());
        assertTrue(tocarBotao(inicioNovamente.getPainelToque(), inicioNovamente.getControleToque(), AcaoMenu.INICIAR, 600f));

        // 4. TelaPartida -> joga por toque ate vencer
        TelaPartida partida = assertInstanceOf(TelaPartida.class, jogo.getScreen());
        relogioSimulado.addAndGet(10_000L);
        assertTrue(tocarBotao(partida.getPainelToque(), partida.getControleToque(), Acao.DIREITA, 600f));
        assertTrue(tocarBotao(partida.getPainelToque(), partida.getControleToque(), Acao.EMBARCAR, 600f));
        relogioSimulado.addAndGet(5_000L);
        assertTrue(tocarBotao(partida.getPainelToque(), partida.getControleToque(), Acao.ESQUERDA, 600f));

        assertTrue(partida.isDescartada());
        TelaFimPartida fimVitoria = assertInstanceOf(TelaFimPartida.class, jogo.getScreen());
        assertEquals(Situacao.VITORIA, fimVitoria.getSessao().getSituacao());
        assertEquals(15L, fimVitoria.getSessao().getDuracaoSegundos());

        // 5. TelaFimPartida -> joga novamente por toque, abandona por toque e volta ao menu por toque
        assertTrue(tocarBotao(fimVitoria.getPainelToque(), fimVitoria.getControleToque(), AcaoFim.JOGAR_NOVAMENTE, 600f));
        TelaPartida segundaPartida = assertInstanceOf(TelaPartida.class, jogo.getScreen());
        assertTrue(tocarBotao(segundaPartida.getPainelToque(), segundaPartida.getControleToque(), Acao.ABANDONAR, 600f));

        TelaFimPartida fimAbandono = assertInstanceOf(TelaFimPartida.class, jogo.getScreen());
        assertEquals(Situacao.ABANDONO, fimAbandono.getSessao().getSituacao());

        assertTrue(tocarBotao(fimAbandono.getPainelToque(), fimAbandono.getControleToque(), AcaoFim.VOLTAR_INICIO, 600f));
        assertInstanceOf(TelaInicio.class, jogo.getScreen());

        jogo.dispose();
    }
}
