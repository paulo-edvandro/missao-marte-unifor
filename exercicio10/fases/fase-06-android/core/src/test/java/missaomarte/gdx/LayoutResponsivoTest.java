package missaomarte.gdx;

import com.badlogic.gdx.math.Rectangle;
import java.util.List;
import java.util.Random;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.gdx.PainelToque.BotaoToque;
import missaomarte.gdx.TelaConta.AcaoConta;
import missaomarte.gdx.TelaPartida.LayoutPartida;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutResponsivoTest {

    private static final float EPS = 0.01f;

    private static void assertDentroDaTela(Rectangle r, float largura, float altura, String nome) {
        assertTrue(r.width > 0f && r.height > 0f, nome + " deve ter dimensoes positivas: " + r);
        assertTrue(r.x >= -EPS, nome + " cortado a esquerda: " + r);
        assertTrue(r.y >= -EPS, nome + " cortado embaixo: " + r);
        assertTrue(r.x + r.width <= largura + EPS, nome + " cortado a direita (" + largura + "): " + r);
        assertTrue(r.y + r.height <= altura + EPS, nome + " cortado no topo (" + altura + "): " + r);
    }

    private static void assertDentroDe(Rectangle filho, Rectangle pai, String nome) {
        assertTrue(filho.x >= pai.x - EPS, nome + " ultrapassa esquerda do container: " + filho + " vs " + pai);
        assertTrue(filho.y >= pai.y - EPS, nome + " ultrapassa base do container: " + filho + " vs " + pai);
        assertTrue(filho.x + filho.width <= pai.x + pai.width + EPS,
                nome + " ultrapassa direita do container: " + filho + " vs " + pai);
        assertTrue(filho.y + filho.height <= pai.y + pai.height + EPS,
                nome + " ultrapassa topo do container: " + filho + " vs " + pai);
    }

    private static void assertSemSobreposicao(Rectangle a, Rectangle b, String desc) {
        boolean sobrepoe = a.x < b.x + b.width - EPS
                && a.x + a.width > b.x + EPS
                && a.y < b.y + b.height - EPS
                && a.y + a.height > b.y + EPS;
        assertFalse(sobrepoe, "Sobreposicao detectada (" + desc + "): " + a + " e " + b);
    }

    private static <T> void assertBotoesSemCortesOuSobreposicao(PainelToque<T> painel, float largura, float altura, String tela) {
        List<BotaoToque<T>> botoes = painel.getBotoes();
        assertFalse(botoes.isEmpty(), tela + " deve possuir botoes de toque");
        for (int i = 0; i < botoes.size(); i++) {
            BotaoToque<T> bi = botoes.get(i);
            Rectangle ri = new Rectangle(bi.getX(), bi.getY(), bi.getLargura(), bi.getAltura());
            assertDentroDaTela(ri, largura, altura, tela + " botao " + bi.getAcao());
            for (int j = i + 1; j < botoes.size(); j++) {
                BotaoToque<T> bj = botoes.get(j);
                Rectangle rj = new Rectangle(bj.getX(), bj.getY(), bj.getLargura(), bj.getAltura());
                assertSemSobreposicao(ri, rj, tela + " " + bi.getAcao() + " vs " + bj.getAcao());
            }
        }
    }

    @ParameterizedTest(name = "{0}x{1}")
    @CsvSource({
            "360, 800",
            "800, 360",
            "768, 1024",
            "800, 600",
            "1280, 720"
    })
    void telaPartidaOrganizaAreasEBotoesSemCortesOuSobreposicaoEmMultiplasResolucoes(int largura, int altura) {
        Missao missao = new Missao(new Nave(2), 5);
        SessaoPartida sessao = new SessaoPartida(missao, Dificuldade.MEDIO, new Random(1));
        TelaPartida tela = new TelaPartida(sessao, new AudioSilencioso());

        tela.resize(largura, altura);
        LayoutPartida layout = tela.getLayoutAtual();

        boolean esperadoRetrato = altura > largura;
        assertEquals(esperadoRetrato, layout.isRetrato());

        Rectangle tab = layout.getAreaTabuleiro();
        Rectangle hud = layout.getAreaHud();
        Rectangle ctrl = layout.getAreaControles();

        assertDentroDaTela(tab, largura, altura, "Tabuleiro");
        assertDentroDaTela(hud, largura, altura, "HUD");
        assertDentroDaTela(ctrl, largura, altura, "Controles");

        assertSemSobreposicao(tab, hud, "Tabuleiro vs HUD");
        assertSemSobreposicao(tab, ctrl, "Tabuleiro vs Controles");
        assertSemSobreposicao(hud, ctrl, "HUD vs Controles");

        if (esperadoRetrato) {
            assertTrue(ctrl.y + ctrl.height <= tab.y + EPS, "Controles devem ficar abaixo do tabuleiro em retrato");
            assertTrue(tab.y + tab.height <= hud.y + EPS, "HUD deve ficar acima do tabuleiro em retrato");
        } else {
            assertTrue(tab.x + tab.width <= hud.x + EPS, "Tabuleiro deve ficar a esquerda do HUD em paisagem");
            assertTrue(tab.x + tab.width <= ctrl.x + EPS, "Tabuleiro deve ficar a esquerda dos controles em paisagem");
        }

        assertEquals(6, tela.getPainelToque().getBotoes().size());
        assertBotoesSemCortesOuSobreposicao(tela.getPainelToque(), largura, altura, "TelaPartida");
        for (BotaoToque<Acao> botao : tela.getPainelToque().getBotoes()) {
            Rectangle rb = new Rectangle(botao.getX(), botao.getY(), botao.getLargura(), botao.getAltura());
            assertDentroDe(rb, ctrl, "Botao " + botao.getAcao());
        }
    }

    @ParameterizedTest(name = "{0}x{1}")
    @CsvSource({
            "360, 800",
            "800, 360",
            "768, 1024",
            "800, 600",
            "1280, 720"
    })
    void telasInicioFimEContaAdaptamBotoesSemCortesOuSobreposicao(int largura, int altura) {
        MissaoMarteGame jogo = new MissaoMarteGame(new AudioSilencioso());

        TelaInicio telaInicio = new TelaInicio(jogo);
        telaInicio.resize(largura, altura);
        assertBotoesSemCortesOuSobreposicao(telaInicio.getPainelToque(), largura, altura, "TelaInicio");

        Missao missao = new Missao(new Nave(2), 3);
        SessaoPartida sessao = new SessaoPartida(missao, Dificuldade.FACIL, new Random(1));
        TelaFimPartida telaFim = new TelaFimPartida(jogo, sessao);
        telaFim.resize(largura, altura);
        assertBotoesSemCortesOuSobreposicao(telaFim.getPainelToque(), largura, altura, "TelaFimPartida");

        TelaConta telaConta = new TelaConta(jogo);
        telaConta.resize(largura, altura);
        assertEquals(10, telaConta.getPainelToque().getBotoes().size());
        assertBotoesSemCortesOuSobreposicao(telaConta.getPainelToque(), largura, altura, "TelaConta");

        telaConta.executarAcao(AcaoConta.ENTRAR);
        telaConta.resize(largura, altura);
        assertEquals(14, telaConta.getPainelToque().getBotoes().size());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).isPresent());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.CAMPO_SENHA).isPresent());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.CONFIRMAR_FORMULARIO).isPresent());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.CANCELAR_FORMULARIO).isPresent());
        assertBotoesSemCortesOuSobreposicao(telaConta.getPainelToque(), largura, altura, "TelaConta (LOGIN)");

        jogo.dispose();
    }

    @Test
    void rotacaoEntreRetratoEPaisagemPreservaPartidaERecalculaToques() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 20, new Random(1));
        TelaPartida tela = new TelaPartida(sessao, new AudioSilencioso());

        // Inicia em retrato (360x800) e move para a direita via toque
        tela.resize(360, 800);
        assertTrue(tela.getLayoutAtual().isRetrato());
        BotaoToque<Acao> btnDireita = tela.getPainelToque().buscarBotao(Acao.DIREITA).orElseThrow();
        assertTrue(tela.getControleToque().touchDown(
                Math.round(btnDireita.getCentroX()),
                Math.round(800f - btnDireita.getCentroY()),
                0, 0));
        assertEquals(1, sessao.getMissao().getNave().getX());

        // Rotaciona para paisagem (800x360) e embarca passageiro usando novas coordenadas
        tela.resize(800, 360);
        assertFalse(tela.getLayoutAtual().isRetrato());
        BotaoToque<Acao> btnEmbarcar = tela.getPainelToque().buscarBotao(Acao.EMBARCAR).orElseThrow();
        assertTrue(tela.getControleToque().touchDown(
                Math.round(btnEmbarcar.getCentroX()),
                Math.round(360f - btnEmbarcar.getCentroY()),
                0, 0));
        assertEquals(1, sessao.getMissao().getABordo());
    }
}
