package missaomarte.gdx;

import com.badlogic.gdx.math.Rectangle;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.online.ContaOnline;
import missaomarte.aplicacao.online.ServicoOnline;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.gdx.PainelToque.BotaoToque;
import missaomarte.gdx.TelaConta.AcaoConta;
import missaomarte.gdx.TelaConta.ItemListaVisivel;
import missaomarte.gdx.TelaConta.LayoutListaConta;
import missaomarte.gdx.TelaPartida.LayoutPartida;
import missaomarte.ranking.RegistroRanking;
import missaomarte.ranking.RepositorioRanking;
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
        assertEquals(13, telaConta.getPainelToque().getBotoes().size());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.SERVIDOR).isPresent());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.ROLAR_CIMA).isPresent());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.ROLAR_BAIXO).isPresent());
        assertBotoesSemCortesOuSobreposicao(telaConta.getPainelToque(), largura, altura, "TelaConta (MENU)");

        telaConta.executarAcao(AcaoConta.ENTRAR);
        telaConta.resize(largura, altura);
        assertEquals(17, telaConta.getPainelToque().getBotoes().size());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).isPresent());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.CAMPO_SENHA).isPresent());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.CONFIRMAR_FORMULARIO).isPresent());
        assertTrue(telaConta.getPainelToque().buscarBotao(AcaoConta.CANCELAR_FORMULARIO).isPresent());
        assertBotoesSemCortesOuSobreposicao(telaConta.getPainelToque(), largura, altura, "TelaConta (LOGIN)");

        telaConta.executarAcao(AcaoConta.CADASTRAR);
        telaConta.resize(largura, altura);
        assertEquals(17, telaConta.getPainelToque().getBotoes().size());
        assertBotoesSemCortesOuSobreposicao(telaConta.getPainelToque(), largura, altura, "TelaConta (CADASTRO)");

        jogo.dispose();
    }

    private static boolean tocarAcaoConta(TelaConta tela, AcaoConta acao, float alturaTela) {
        BotaoToque<AcaoConta> botao = tela.getPainelToque().buscarBotao(acao)
                .orElseThrow(() -> new AssertionError("Botao nao encontrado: " + acao));
        return tela.getControleToque().touchDown(
                Math.round(botao.getCentroX()),
                Math.round(alturaTela - botao.getCentroY()),
                0, 0);
    }

    private static ContaOnline criarContaComHistorico(List<String> registrosPagina0, AtomicInteger contadorChamadas) {
        ServicoOnline api = new ServicoOnline() {
            @Override
            public CompletableFuture<Void> cadastrar(String nome, String senha) {
                return CompletableFuture.completedFuture(null);
            }

            @Override
            public CompletableFuture<Sessao> entrar(String nome, String senha) {
                return CompletableFuture.completedFuture(new Sessao(nome, "tok", Instant.MAX));
            }

            @Override
            public CompletableFuture<Void> enviar(Sessao sessao, Resultado resultado) {
                return CompletableFuture.completedFuture(null);
            }

            @Override
            public CompletableFuture<Historico> historico(Sessao sessao, int pagina) {
                contadorChamadas.incrementAndGet();
                return CompletableFuture.completedFuture(new Historico(registrosPagina0, pagina, 2));
            }

            @Override
            public CompletableFuture<List<String>> ranking(Sessao sessao) {
                return CompletableFuture.completedFuture(registrosPagina0);
            }
        };
        RepositorioRanking local = new RepositorioRanking() {
            @Override public void salvar(RegistroRanking registro) {}
            @Override public List<RegistroRanking> melhores(int limite) { return List.of(); }
            @Override public void limpar() {}
        };
        ContaOnline conta = new ContaOnline(api, Runnable::run, local);
        conta.entrar("comandante", "segredo123");
        return conta;
    }

    private static void assertLayoutListaValido(LayoutListaConta layout, float topoBarraInferior, String contexto) {
        assertFalse(layout.itens().isEmpty(), contexto + ": deve exibir ao menos um item");
        assertTrue(layout.limiteInferiorY() > topoBarraInferior,
                contexto + ": limiteInferiorY deve ficar acima da barra inferior");
        assertTrue(layout.topoListaY() <= layout.mensagemBaseY() + EPS,
                contexto + ": lista deve iniciar abaixo da base real da mensagem");
        for (int i = 0; i < layout.itens().size(); i++) {
            ItemListaVisivel atual = layout.itens().get(i);
            assertTrue(atual.topoY() <= layout.topoListaY() + EPS,
                    contexto + ": item " + atual.indice() + " acima do topo da lista");
            assertTrue(atual.baseY() >= layout.limiteInferiorY() - EPS,
                    contexto + ": item " + atual.indice() + " invadiu limiteInferiorY (" + atual.baseY() + " < " + layout.limiteInferiorY() + ")");
            assertEquals(atual.topoY() - atual.altura(), atual.baseY(), 0.01f);
            if (i + 1 < layout.itens().size()) {
                ItemListaVisivel proximo = layout.itens().get(i + 1);
                assertTrue(atual.baseY() > proximo.topoY(),
                        contexto + ": sobreposicao entre itens " + atual.indice() + " (base=" + atual.baseY()
                                + ") e " + proximo.indice() + " (topo=" + proximo.topoY() + ")");
            }
        }
    }

    @Test
    void telaContaEm800x360ExibePrimeirosRegistrosSemCorteERolaAteODecimoRegistro() {
        List<String> registros = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            registros.add("2026-12-01T23:45:0" + i + ".123Z | DIFICIL VITORIA | " + (1250 - i * 25) + " pts | " + (40 + i) + " s");
        }
        AtomicInteger chamadasHistorico = new AtomicInteger();
        ContaOnline contaOnline = criarContaComHistorico(registros, chamadasHistorico);
        MissaoMarteGame jogo = new MissaoMarteGame(new AudioSilencioso()) {
            @Override public ContaOnline getConta() { return contaOnline; }
        };

        TelaConta tela = new TelaConta(jogo);
        tela.resize(800, 360);
        // Simula tambem mensagem longa (2 linhas) para validar reserva abaixo da mensagem real
        tela.setMedidorTexto((texto, larguraMax) -> {
            if (texto.equals(contaOnline.mensagem())) {
                return 36f;
            }
            return TelaConta.medirAlturaEstimada(texto, larguraMax);
        });

        assertTrue(tocarAcaoConta(tela, AcaoConta.HISTORICO, 360f));
        assertEquals(1, chamadasHistorico.get());
        assertEquals(0, contaOnline.pagina());

        BotaoToque<AcaoConta> btnInferior = tela.getPainelToque().buscarBotao(AcaoConta.PAGINA_ANTERIOR).orElseThrow();
        float topoBarraInferior = btnInferior.getY() + btnInferior.getAltura();

        LayoutListaConta inicial = tela.getLayoutListaAtual();
        assertEquals(10, inicial.totalItens());
        assertEquals(0, inicial.itens().get(0).indice());
        assertTrue(inicial.itens().size() < 10, "Em 800x360 os 10 registros nao cabem simultaneamente");
        assertFalse(inicial.podeRolarCima());
        assertTrue(inicial.podeRolarBaixo());
        assertTrue(inicial.textoIndicador().startsWith("Exibindo 1-"));
        assertTrue(inicial.mensagemBaseY() < inicial.mensagemTopoY() - 35f);
        assertLayoutListaValido(inicial, topoBarraInferior, "800x360 inicial");

        // Rola ate alcancar o 10o registro (indice 9) sem alterar pagina da API
        int passos = 0;
        LayoutListaConta atual = inicial;
        while (atual.podeRolarBaixo() && passos < 20) {
            assertTrue(tocarAcaoConta(tela, AcaoConta.ROLAR_BAIXO, 360f));
            atual = tela.getLayoutListaAtual();
            assertLayoutListaValido(atual, topoBarraInferior, "800x360 passo " + (++passos));
        }

        assertFalse(atual.podeRolarBaixo());
        assertTrue(atual.podeRolarCima());
        assertEquals(9, atual.itens().get(atual.itens().size() - 1).indice(),
                "10o registro (indice 9) deve ficar completamente visivel ao final da rolagem");
        assertTrue(atual.textoIndicador().contains("-10 de 10"));
        assertEquals(1, chamadasHistorico.get(), "Rolagem local nao deve disparar nova requisicao de pagina");
        assertEquals(0, contaOnline.pagina());

        // Tocar novamente em ROLAR_BAIXO nao ultrapassa o fim
        int indiceFinal = tela.getIndiceTopoLista();
        assertTrue(tocarAcaoConta(tela, AcaoConta.ROLAR_BAIXO, 360f));
        assertEquals(indiceFinal, tela.getIndiceTopoLista());

        // Rolar de volta ate o topo via ROLAR_CIMA
        int passosSubida = 0;
        while (atual.podeRolarCima() && passosSubida < 20) {
            assertTrue(tocarAcaoConta(tela, AcaoConta.ROLAR_CIMA, 360f));
            atual = tela.getLayoutListaAtual();
            passosSubida++;
        }
        assertEquals(0, tela.getIndiceTopoLista());
        assertFalse(atual.podeRolarCima());
        assertTrue(atual.podeRolarBaixo());
        assertEquals(0, atual.itens().get(0).indice());

        tela.dispose();
        jogo.dispose();
    }

    @Test
    void telaContaEm360x800QuebraRegistrosLongosSemSobreposicaoEAlcancaTodosOsDezItens() {
        List<String> registrosMedios = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            registrosMedios.add("2026-12-01T23:45:0" + i + ".123456Z | DIFICIL VITORIA | " + (1250 - i * 15) + " pts | " + (42 + i) + " s");
        }
        AtomicInteger chamadas = new AtomicInteger();
        ContaOnline contaOnline = criarContaComHistorico(registrosMedios, chamadas);
        MissaoMarteGame jogo = new MissaoMarteGame(new AudioSilencioso()) {
            @Override public ContaOnline getConta() { return contaOnline; }
        };

        TelaConta tela = new TelaConta(jogo);
        tela.resize(360, 800);
        assertTrue(tocarAcaoConta(tela, AcaoConta.HISTORICO, 800f));

        BotaoToque<AcaoConta> btnInferior = tela.getPainelToque().buscarBotao(AcaoConta.PAGINA_ANTERIOR).orElseThrow();
        float topoBarraInferior = btnInferior.getY() + btnInferior.getAltura();

        LayoutListaConta layout = tela.getLayoutListaAtual();
        assertEquals(10, layout.totalItens());
        assertLayoutListaValido(layout, topoBarraInferior, "360x800 registros realistas");

        Set<Integer> alcancados = new HashSet<>();
        for (ItemListaVisivel item : layout.itens()) {
            assertTrue(item.altura() >= 36f,
                    "Registro longo em 360x800 deve quebrar em 2+ linhas (altura >= 36px), obtido: " + item.altura());
            alcancados.add(item.indice());
        }
        int tentativas = 0;
        while (layout.podeRolarBaixo() && tentativas++ < 20) {
            assertTrue(tocarAcaoConta(tela, AcaoConta.ROLAR_BAIXO, 800f));
            layout = tela.getLayoutListaAtual();
            assertLayoutListaValido(layout, topoBarraInferior, "360x800 rolagem " + tentativas);
            for (ItemListaVisivel item : layout.itens()) {
                assertTrue(item.altura() >= 36f);
                alcancados.add(item.indice());
            }
        }
        assertEquals(10, alcancados.size(), "Todos os 10 registros devem ser alcancaveis em 360x800");

        // Cenario com registros muito longos (3 linhas / >= 54px) que exigem rolagem mesmo em 360x800
        List<String> registrosMuitoLongos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            registrosMuitoLongos.add("2026-12-01T23:45:0" + i + ".123456Z | MISSAO MARTE DIFICIL VITORIA | COMANDANTE PAULO | "
                    + (1500 - i * 10) + " pts | 120 s");
        }
        ContaOnline contaLonga = criarContaComHistorico(registrosMuitoLongos, new AtomicInteger());
        MissaoMarteGame jogoLongo = new MissaoMarteGame(new AudioSilencioso()) {
            @Override public ContaOnline getConta() { return contaLonga; }
        };
        TelaConta telaLonga = new TelaConta(jogoLongo);
        telaLonga.resize(360, 800);
        assertTrue(tocarAcaoConta(telaLonga, AcaoConta.HISTORICO, 800f));

        LayoutListaConta layoutLongo = telaLonga.getLayoutListaAtual();
        assertTrue(layoutLongo.podeRolarBaixo(), "10 registros de 3 linhas devem acionar rolagem em 360x800");
        Set<Integer> alcancadosLongos = new HashSet<>();
        for (ItemListaVisivel item : layoutLongo.itens()) {
            assertTrue(item.altura() >= 54f, "Registro de ~100 chars em 360x800 deve quebrar em 3+ linhas");
            alcancadosLongos.add(item.indice());
        }
        assertLayoutListaValido(layoutLongo, topoBarraInferior, "360x800 3 linhas inicial");
        int passosLongos = 0;
        while (layoutLongo.podeRolarBaixo() && passosLongos++ < 20) {
            assertTrue(tocarAcaoConta(telaLonga, AcaoConta.ROLAR_BAIXO, 800f));
            layoutLongo = telaLonga.getLayoutListaAtual();
            assertLayoutListaValido(layoutLongo, topoBarraInferior, "360x800 3 linhas passo " + passosLongos);
            for (ItemListaVisivel item : layoutLongo.itens()) {
                alcancadosLongos.add(item.indice());
            }
        }
        assertEquals(10, alcancadosLongos.size(), "Todos os 10 registros de 3 linhas devem ser alcancaveis");

        // Rotaciona 800x360 -> rola ate o fim -> volta para 360x800: indiceTopo deve sofrer clamp seguro
        tela.resize(800, 360);
        while (tela.getLayoutListaAtual().podeRolarBaixo()) {
            assertTrue(tocarAcaoConta(tela, AcaoConta.ROLAR_BAIXO, 360f));
        }
        assertTrue(tela.getIndiceTopoLista() > 0);
        tela.resize(360, 800);
        LayoutListaConta aposRotacao = tela.getLayoutListaAtual();
        assertEquals(0, tela.getIndiceTopoLista());
        assertLayoutListaValido(aposRotacao, topoBarraInferior, "360x800 apos rotacao");

        telaLonga.dispose();
        jogoLongo.dispose();
        tela.dispose();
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
