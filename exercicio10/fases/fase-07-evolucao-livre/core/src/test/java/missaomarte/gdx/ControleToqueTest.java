package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.FabricaMissao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.aplicacao.online.ContaOnline;
import missaomarte.aplicacao.online.ServicoOnline;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.gdx.PainelToque.BotaoToque;
import missaomarte.gdx.TelaConta.AcaoConta;
import missaomarte.gdx.TelaFimPartida.AcaoFim;
import missaomarte.gdx.TelaInicio.AcaoMenu;
import missaomarte.infra.online.ApiHttp;
import missaomarte.infra.online.TransporteHttp;
import missaomarte.ranking.RegistroRanking;
import missaomarte.ranking.RepositorioRanking;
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

        assertTrue(segundaPartida.isPausada());
        assertEquals(Situacao.EM_ANDAMENTO, segundaPartida.getSessao().getSituacao());
        assertTrue(tocarBotao(segundaPartida.getPainelPausa(), segundaPartida.getControleToquePausa(), TelaPartida.AcaoPausa.ABANDONAR, 600f));

        TelaFimPartida fimAbandono = assertInstanceOf(TelaFimPartida.class, jogo.getScreen());
        assertEquals(Situacao.ABANDONO, fimAbandono.getSessao().getSituacao());

        assertTrue(tocarBotao(fimAbandono.getPainelToque(), fimAbandono.getControleToque(), AcaoFim.VOLTAR_INICIO, 600f));
        assertInstanceOf(TelaInicio.class, jogo.getScreen());

        jogo.dispose();
    }

    private static void digitarTexto(TelaConta tela, String texto) {
        for (int i = 0; i < texto.length(); i++) {
            assertTrue(tela.getEntradaCombinada().keyTyped(texto.charAt(i)),
                    "Caractere deveria ser aceito no formulario: " + texto.charAt(i));
        }
    }

    private static MissaoMarteGame criarJogoComConta(ContaOnline contaOnline) {
        return new MissaoMarteGame(new AudioSilencioso()) {
            @Override
            public ContaOnline getConta() {
                return contaOnline;
            }
        };
    }

    private static RepositorioRanking criarRepositorioEmMemoria(List<RegistroRanking> iniciais) {
        List<RegistroRanking> registros = new ArrayList<>(iniciais);
        return new RepositorioRanking() {
            @Override
            public void salvar(RegistroRanking registro) {
                registros.add(registro);
            }

            @Override
            public List<RegistroRanking> melhores(int limite) {
                return registros.stream().limit(limite).toList();
            }

            @Override
            public void limpar() {
                registros.clear();
            }
        };
    }

    @Test
    void telaContaAbreLoginECadastroPorToqueComTecladoVirtualEAceitaPrimeiroCaractere() {
        Clock relogioFixo = Clock.fixed(Instant.parse("2026-12-02T00:00:00Z"), ZoneOffset.UTC);
        TransporteHttp transporte = (metodo, url, cabecalhos, corpo) ->
                CompletableFuture.completedFuture(new TransporteHttp.Resposta(200, "{}"));
        ContaOnline contaOnline = new ContaOnline(
                new ApiHttp("http://127.0.0.1:8080", transporte, relogioFixo),
                Runnable::run,
                criarRepositorioEmMemoria(List.of()));

        MissaoMarteGame jogo = criarJogoComConta(contaOnline);
        TelaConta tela = new TelaConta(jogo);
        assertFalse(tela.isTecladoVirtualVisivel());
        assertTrue(tela.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).isEmpty());

        // Abrir LOGIN por toque: teclado virtual abre e o primeiro keyTyped (sem keyUp previo) eh aceito
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ENTRAR, 700f));
        assertEquals("LOGIN", tela.getModo());
        assertTrue(tela.isTecladoVirtualVisivel());
        assertTrue(tela.getEntradaCombinada().keyTyped('p'));
        assertTrue(tela.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).orElseThrow().getRotulo().endsWith("p"));

        // Abrir CADASTRO por toque em nova instancia: primeiro caractere tambem eh aceito sem keyUp
        TelaConta telaCadastro = new TelaConta(jogo);
        assertTrue(tocarBotao(telaCadastro.getPainelToque(), telaCadastro.getControleToque(), AcaoConta.CADASTRAR, 700f));
        assertEquals("CADASTRO", telaCadastro.getModo());
        assertTrue(telaCadastro.isTecladoVirtualVisivel());
        assertTrue(telaCadastro.getEntradaCombinada().keyTyped('m'));
        assertTrue(telaCadastro.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).orElseThrow().getRotulo().endsWith("m"));

        // Garante preservacao do teclado fisico: abrir por L ignora apenas o 'l' inicial ate keyUp
        TelaConta telaTeclado = new TelaConta(jogo);
        assertTrue(telaTeclado.getEntradaCombinada().keyDown(Keys.L));
        assertEquals("LOGIN", telaTeclado.getModo());
        assertFalse(telaTeclado.getEntradaCombinada().keyTyped('l'));
        telaTeclado.getEntradaCombinada().keyUp(Keys.L);
        // Digitar teclas de atalho ('l', 'c', 'h', 'r', 's') dentro do formulario escreve no campo sem sair
        assertTrue(telaTeclado.getEntradaCombinada().keyDown(Keys.H));
        assertTrue(telaTeclado.getEntradaCombinada().keyTyped('h'));
        assertEquals("LOGIN", telaTeclado.getModo());
        assertTrue(telaTeclado.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).orElseThrow().getRotulo().endsWith("h"));

        tela.dispose();
        telaCadastro.dispose();
        telaTeclado.dispose();
        jogo.dispose();
    }

    @Test
    void telaContaCompletaCadastroELoginOnlineCemPorCentoPorToqueSemTabNemEnter() {
        Clock relogioFixo = Clock.fixed(Instant.parse("2026-12-02T00:00:00Z"), ZoneOffset.UTC);
        List<String> requisicoes = new ArrayList<>();
        TransporteHttp transporteStub = (metodo, url, cabecalhos, corpo) -> {
            requisicoes.add(metodo + " " + url + " " + corpo);
            if (url.endsWith("/api/usuarios")) {
                return CompletableFuture.completedFuture(
                        new TransporteHttp.Resposta(201, "{\"id\":1,\"nome\":\"piloto1\"}"));
            }
            if (url.endsWith("/api/auth/login")) {
                return CompletableFuture.completedFuture(new TransporteHttp.Resposta(
                        200,
                        "{\"tipo\":\"Bearer\",\"token\":\"token-toque-123\",\"expiraEm\":\"2026-12-02T02:00:00Z\"}"));
            }
            return CompletableFuture.completedFuture(new TransporteHttp.Resposta(404, "{}"));
        };

        ContaOnline contaOnline = new ContaOnline(
                new ApiHttp("http://127.0.0.1:8080", transporteStub, relogioFixo),
                Runnable::run,
                criarRepositorioEmMemoria(List.of()));

        MissaoMarteGame jogo = criarJogoComConta(contaOnline);
        TelaConta tela = new TelaConta(jogo);
        tela.resize(360, 800);

        // 1. Fluxo CADASTRO 100% por toque (sem TAB nem ENTER)
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CADASTRAR, 800f));
        assertEquals("CADASTRO", tela.getModo());
        assertTrue(tela.isTecladoVirtualVisivel());

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CAMPO_NOME, 800f));
        assertFalse(tela.isCampoSenhaFocado());
        assertEquals(PainelToque.COR_DESTAQUE,
                tela.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).orElseThrow().getCorFundo());
        digitarTexto(tela, "piloto1");

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CAMPO_SENHA, 800f));
        assertTrue(tela.isCampoSenhaFocado());
        assertEquals(PainelToque.COR_DESTAQUE,
                tela.getPainelToque().buscarBotao(AcaoConta.CAMPO_SENHA).orElseThrow().getCorFundo());
        digitarTexto(tela, "segredo123");

        String rotuloSenha = tela.getPainelToque().buscarBotao(AcaoConta.CAMPO_SENHA).orElseThrow().getRotulo();
        assertTrue(rotuloSenha.contains("**********"));
        assertFalse(rotuloSenha.contains("segredo123"));

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CONFIRMAR_FORMULARIO, 800f));
        assertEquals(1, requisicoes.size());
        assertTrue(requisicoes.get(0).contains("POST http://127.0.0.1:8080/api/usuarios"));
        assertTrue(requisicoes.get(0).contains("piloto1"));
        assertTrue(requisicoes.get(0).contains("segredo123"));
        assertTrue(contaOnline.mensagem().contains("Cadastro realizado"));

        // 2. Alterna para LOGIN por toque, informa senha no campo tocavel e envia por CONFIRMAR_FORMULARIO
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ENTRAR, 800f));
        assertEquals("LOGIN", tela.getModo());
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CAMPO_SENHA, 800f));
        digitarTexto(tela, "segredo123");
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CONFIRMAR_FORMULARIO, 800f));

        assertEquals(2, requisicoes.size());
        assertTrue(requisicoes.get(1).contains("POST http://127.0.0.1:8080/api/auth/login"));
        assertEquals("piloto1", contaOnline.nome());
        assertEquals("Conectado como piloto1", contaOnline.mensagem());

        tela.dispose();
        jogo.dispose();
    }

    @Test
    void telaContaCancelarFormularioECicloDeVidaFechamTecladoVirtual() {
        Clock relogioFixo = Clock.fixed(Instant.parse("2026-12-02T00:00:00Z"), ZoneOffset.UTC);
        TransporteHttp transporte = (metodo, url, cabecalhos, corpo) ->
                CompletableFuture.completedFuture(new TransporteHttp.Resposta(200, "{}"));
        ContaOnline contaOnline = new ContaOnline(
                new ApiHttp("http://127.0.0.1:8080", transporte, relogioFixo),
                Runnable::run,
                criarRepositorioEmMemoria(List.of()));

        MissaoMarteGame jogo = criarJogoComConta(contaOnline);
        TelaConta tela = new TelaConta(jogo);
        tela.resize(800, 360);

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ENTRAR, 360f));
        assertEquals("LOGIN", tela.getModo());
        assertTrue(tela.isTecladoVirtualVisivel());
        assertTrue(tela.getPainelToque().buscarBotao(AcaoConta.CANCELAR_FORMULARIO).isPresent());

        // Cancelar por toque fecha teclado, volta para MENU e remove controles do formulario
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CANCELAR_FORMULARIO, 360f));
        assertEquals("MENU", tela.getModo());
        assertFalse(tela.isTecladoVirtualVisivel());
        assertTrue(tela.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).isEmpty());
        assertTrue(tela.getPainelToque().buscarBotao(AcaoConta.CAMPO_SENHA).isEmpty());
        assertTrue(tela.getPainelToque().buscarBotao(AcaoConta.CONFIRMAR_FORMULARIO).isEmpty());
        assertTrue(tela.getPainelToque().buscarBotao(AcaoConta.CANCELAR_FORMULARIO).isEmpty());

        // Ciclo de vida: pause(), hide() e dispose() fecham teclado virtual
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ENTRAR, 360f));
        assertTrue(tela.isTecladoVirtualVisivel());
        tela.pause();
        assertFalse(tela.isTecladoVirtualVisivel());

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CAMPO_NOME, 360f));
        assertTrue(tela.isTecladoVirtualVisivel());
        tela.hide();
        assertFalse(tela.isTecladoVirtualVisivel());

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CAMPO_SENHA, 360f));
        assertTrue(tela.isTecladoVirtualVisivel());
        tela.dispose();
        assertFalse(tela.isTecladoVirtualVisivel());

        jogo.dispose();
    }

    @Test
    void telaContaComFormularioAbertoPermiteAlternarParaCadastroESairParaAbaLocal() {
        Clock relogioFixo = Clock.fixed(Instant.parse("2026-12-02T00:00:00Z"), ZoneOffset.UTC);
        TransporteHttp transporte = (metodo, url, cabecalhos, corpo) ->
                CompletableFuture.completedFuture(new TransporteHttp.Resposta(200, "{}"));
        ContaOnline contaOnline = new ContaOnline(
                new ApiHttp("http://127.0.0.1:8080", transporte, relogioFixo),
                Runnable::run,
                criarRepositorioEmMemoria(List.of(new RegistroRanking("Comandante Ana", 120))));

        MissaoMarteGame jogo = criarJogoComConta(contaOnline);
        TelaConta tela = new TelaConta(jogo);
        tela.resize(800, 600);

        // Abre LOGIN por toque
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ENTRAR, 600f));
        assertEquals("LOGIN", tela.getModo());
        assertTrue(tela.isTecladoVirtualVisivel());

        // Tocar em CADASTRAR com LOGIN aberto alterna diretamente para CADASTRO
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.CADASTRAR, 600f));
        assertEquals("CADASTRO", tela.getModo());
        assertTrue(tela.isTecladoVirtualVisivel());

        // Tocar em LOCAL com formulario aberto sai do formulario, fecha teclado e carrega ranking local
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.LOCAL, 600f));
        assertEquals("LOCAL", tela.getModo());
        assertFalse(tela.isTecladoVirtualVisivel());
        assertTrue(tela.getPainelToque().buscarBotao(AcaoConta.CAMPO_NOME).isEmpty());
        assertEquals("Ranking local - Top 10", contaOnline.mensagem());
        assertEquals(List.of("Comandante Ana | 120 pts"), contaOnline.linhas());

        // Tocar em ATUALIZAR com LOGIN aberto encerra formulario e fecha teclado
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ENTRAR, 600f));
        assertTrue(tela.isTecladoVirtualVisivel());
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ATUALIZAR, 600f));
        assertEquals("MENU", tela.getModo());
        assertFalse(tela.isTecladoVirtualVisivel());

        tela.dispose();
        jogo.dispose();
    }

    @Test
    void telaContaRolaJanelaVisivelPorToqueArrasteMouseTecladoEResetaAoTrocarPaginaOuAba() {
        List<String> pagina0 = new ArrayList<>();
        List<String> pagina1 = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            pagina0.add("2026-12-01T23:45:0" + i + "Z | DIFICIL VITORIA | " + (1000 - i * 10) + " pts | 42 s");
            pagina1.add("2026-11-30T20:10:0" + i + "Z | MEDIO DERROTA | " + (500 - i * 10) + " pts | 35 s");
        }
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
                return CompletableFuture.completedFuture(new Historico(pagina == 0 ? pagina0 : pagina1, pagina, 2));
            }

            @Override
            public CompletableFuture<List<String>> ranking(Sessao sessao) {
                return CompletableFuture.completedFuture(pagina0);
            }
        };
        List<RegistroRanking> locais = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            locais.add(new RegistroRanking("Piloto " + (i + 1), 900 - i * 20));
        }
        ContaOnline contaOnline = new ContaOnline(api, Runnable::run, criarRepositorioEmMemoria(locais));
        contaOnline.entrar("piloto1", "segredo123");

        MissaoMarteGame jogo = criarJogoComConta(contaOnline);
        TelaConta tela = new TelaConta(jogo);
        tela.resize(800, 360);

        // Abre historico pagina 0
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.HISTORICO, 360f));
        assertEquals(0, tela.getIndiceTopoLista());
        assertEquals(0, tela.getLayoutListaAtual().itens().get(0).indice());

        // Tocar ROLAR_BAIXO desloca janela para baixo e ROLAR_CIMA volta
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ROLAR_BAIXO, 360f));
        assertEquals(1, tela.getIndiceTopoLista());
        assertEquals(1, tela.getLayoutListaAtual().itens().get(0).indice());

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ROLAR_CIMA, 360f));
        assertEquals(0, tela.getIndiceTopoLista());
        assertEquals(0, tela.getLayoutListaAtual().itens().get(0).indice());

        // Arraste vertical para cima na area da lista rola para baixo
        int centroListaY = Math.round(360f - (tela.getLayoutListaAtual().topoListaY() - 30f));
        assertTrue(tela.getEntradaCombinada().touchDown(400, centroListaY, 0, 0));
        assertTrue(tela.getEntradaCombinada().touchDragged(400, centroListaY - 30, 0));
        assertTrue(tela.getEntradaCombinada().touchUp(400, centroListaY - 30, 0, 0));
        assertEquals(1, tela.getIndiceTopoLista());

        // Roda do mouse e setas UP/DOWN tambem rolam a lista
        assertTrue(tela.getEntradaCombinada().scrolled(0f, 1f));
        assertEquals(2, tela.getIndiceTopoLista());
        assertTrue(tela.getEntradaCombinada().keyDown(Keys.UP));
        assertEquals(1, tela.getIndiceTopoLista());
        assertTrue(tela.getEntradaCombinada().keyDown(Keys.DOWN));
        assertEquals(2, tela.getIndiceTopoLista());

        // Trocar pagina via PROXIMA_PAGINA reseta rolagem para o topo
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.PROXIMA_PAGINA, 360f));
        assertEquals(1, contaOnline.pagina());
        assertEquals(0, tela.getIndiceTopoLista());
        assertEquals(0, tela.getLayoutListaAtual().itens().get(0).indice());

        // Rolar na pagina 1 e voltar para pagina 0 tambem reseta rolagem
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ROLAR_BAIXO, 360f));
        assertEquals(1, tela.getIndiceTopoLista());
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.PAGINA_ANTERIOR, 360f));
        assertEquals(0, contaOnline.pagina());
        assertEquals(0, tela.getIndiceTopoLista());

        // Rolar e trocar de aba (LOCAL e depois ATUALIZAR) reseta rolagem
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ROLAR_BAIXO, 360f));
        assertEquals(1, tela.getIndiceTopoLista());
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.LOCAL, 360f));
        assertEquals("LOCAL", tela.getModo());
        assertEquals(0, tela.getIndiceTopoLista());

        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ROLAR_BAIXO, 360f));
        assertEquals(1, tela.getIndiceTopoLista());
        assertTrue(tocarBotao(tela.getPainelToque(), tela.getControleToque(), AcaoConta.ATUALIZAR, 360f));
        assertEquals(0, tela.getIndiceTopoLista());

        tela.dispose();
        jogo.dispose();
    }
}
