package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import missaomarte.aplicacao.online.ContaOnline;

/** Tela de conta por teclado e toque com layout responsivo para retrato e paisagem. */
public final class TelaConta extends ScreenAdapter {
    public enum AcaoConta {
        ENTRAR,
        CADASTRAR,
        HISTORICO,
        RANKING,
        LOCAL,
        SAIR,
        ATUALIZAR,
        VOLTAR_MENU,
        PAGINA_ANTERIOR,
        PROXIMA_PAGINA,
        CAMPO_NOME,
        CAMPO_SENHA,
        CONFIRMAR_FORMULARIO,
        CANCELAR_FORMULARIO
    }

    private static final float LARGURA_PADRAO = 1000f;
    private static final float ALTURA_PADRAO = 700f;

    private final MissaoMarteGame jogo;
    private final ContaOnline conta;
    private final PainelToque<AcaoConta> painelToque = new PainelToque<>();
    private final ControleToque<AcaoConta> controleToque;
    private final InputMultiplexer entradaCombinada;
    private float larguraTela = LARGURA_PADRAO;
    private float alturaTela = ALTURA_PADRAO;
    private float baseConteudoY;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont fonte;
    private String nome = "", senha = "";
    private boolean campoSenha, ignorarDigitacao, tecladoVirtualVisivel;
    private String modo = "MENU";
    private final InputAdapter entrada = new InputAdapter() {
        @Override public boolean keyDown(int tecla) { return pressionar(tecla); }
        @Override public boolean keyUp(int tecla) { ignorarDigitacao = false; return false; }
        @Override public boolean keyTyped(char letra) {
            if (!formulario() || conta.ocupado() || ignorarDigitacao) return false;
            if (letra == '\b' || letra == 127) {
                if (campoSenha && !senha.isEmpty()) senha = senha.substring(0, senha.length() - 1);
                else if (!campoSenha && !nome.isEmpty()) nome = nome.substring(0, nome.length() - 1);
            } else if (!Character.isISOControl(letra)) {
                if (campoSenha && senha.length() < 128) senha += letra;
                else if (!campoSenha && nome.length() < 20) nome += letra;
            }
            atualizarLayoutToque(larguraTela, alturaTela);
            return true;
        }
    };

    public TelaConta(MissaoMarteGame jogo) {
        this.jogo = jogo;
        this.conta = jogo.getConta();
        this.controleToque = new ControleToque<>(painelToque, this::executarAcao, () -> this.alturaTela);
        this.entradaCombinada = new InputMultiplexer(entrada, controleToque);
        atualizarLayoutToque(this.larguraTela, this.alturaTela);
    }

    private void atualizarLayoutToque(float largura, float altura) {
        if (largura <= 0f || altura <= 0f) {
            return;
        }
        this.larguraTela = largura;
        this.alturaTela = altura;

        float margem = Math.max(10f, Math.min(28f, Math.min(largura, altura) * 0.03f));
        float larguraUtil = Math.max(200f, largura - 2f * margem);
        float gap = 6f;
        float altBtn = Math.max(28f, Math.min(36f, altura * 0.08f));
        float topoBotoes = altura - margem - 36f;

        painelToque.limpar();
        AcaoConta[] acoes = {
                AcaoConta.ENTRAR, AcaoConta.CADASTRAR, AcaoConta.HISTORICO, AcaoConta.RANKING,
                AcaoConta.LOCAL, AcaoConta.SAIR, AcaoConta.ATUALIZAR, AcaoConta.VOLTAR_MENU
        };
        String[] rotulos = {
                "Entrar", "Cadastrar", "Historico", "Ranking",
                "Local", "Sair", "Atualizar", "Voltar"
        };

        if (larguraUtil >= 680f) {
            float largBtn = (larguraUtil - gap * 7f) / 8f;
            float yLinha = topoBotoes - altBtn;
            for (int i = 0; i < acoes.length; i++) {
                var cor = acoes[i] == AcaoConta.SAIR ? PainelToque.COR_PERIGO
                        : (acoes[i] == AcaoConta.VOLTAR_MENU ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);
                painelToque.adicionar(acoes[i], rotulos[i], margem + i * (largBtn + gap), yLinha, largBtn, altBtn, cor);
            }
            this.baseConteudoY = yLinha - 14f;
        } else {
            float largBtn = (larguraUtil - gap * 3f) / 4f;
            float yLinha1 = topoBotoes - altBtn;
            float yLinha2 = yLinha1 - altBtn - gap;
            for (int i = 0; i < 4; i++) {
                painelToque.adicionar(acoes[i], rotulos[i], margem + i * (largBtn + gap), yLinha1, largBtn, altBtn);
            }
            for (int i = 4; i < 8; i++) {
                var cor = acoes[i] == AcaoConta.SAIR ? PainelToque.COR_PERIGO
                        : (acoes[i] == AcaoConta.VOLTAR_MENU ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);
                painelToque.adicionar(acoes[i], rotulos[i], margem + (i - 4) * (largBtn + gap), yLinha2, largBtn, altBtn, cor);
            }
            this.baseConteudoY = yLinha2 - 14f;
        }

        if (formulario()) {
            adicionarControlesFormulario(margem, larguraUtil, gap, altBtn, altura);
        }

        float largPag = Math.min(130f, (larguraUtil - gap) / 2f);
        painelToque.adicionar(AcaoConta.PAGINA_ANTERIOR, "< Anterior", margem, margem, largPag, altBtn);
        painelToque.adicionar(AcaoConta.PROXIMA_PAGINA, "Proxima >", margem + largPag + gap, margem, largPag, altBtn);
    }

    private void adicionarControlesFormulario(float margem, float larguraUtil, float gap, float altBtn, float altura) {
        float passo = Math.max(20f, Math.min(30f, altura * 0.05f));
        float topoFormulario = baseConteudoY - passo * 3.0f;
        float baseMinima = margem + altBtn + gap * 2f;
        float espacoDisponivel = Math.max(60f, topoFormulario - baseMinima);
        float gapForm = Math.min(12f, Math.max(6f, espacoDisponivel * 0.05f));
        float altMaximaLinha = Math.max(20f, (espacoDisponivel - gapForm * 2f) / 3f);
        float altCampo = Math.min(altMaximaLinha, Math.max(30f, Math.min(44f, altura * 0.08f)));
        float altAcao = Math.min(altMaximaLinha, Math.max(28f, Math.min(40f, altura * 0.08f)));

        float larguraForm = Math.min(520f, larguraUtil);
        float yNome = topoFormulario - altCampo;
        float ySenha = yNome - gapForm - altCampo;
        float yAcoes = ySenha - gapForm - altAcao;
        if (yAcoes < baseMinima) {
            float ajuste = baseMinima - yAcoes;
            yAcoes += ajuste;
            ySenha += ajuste;
            yNome += ajuste;
        }

        String rotuloNome = "Nome (3-20): " + (campoSenha ? "" : "> ") + nome;
        String rotuloSenha = "Senha (8+): " + (campoSenha ? "> " : "") + "*".repeat(Math.min(senha.length(), 24));
        var corNome = campoSenha ? PainelToque.COR_PADRAO : PainelToque.COR_DESTAQUE;
        var corSenha = campoSenha ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO;

        painelToque.adicionar(AcaoConta.CAMPO_NOME, rotuloNome, margem, yNome, larguraForm, altCampo, corNome);
        painelToque.adicionar(AcaoConta.CAMPO_SENHA, rotuloSenha, margem, ySenha, larguraForm, altCampo, corSenha);

        float largAcao = (larguraForm - gap) / 2f;
        painelToque.adicionar(AcaoConta.CONFIRMAR_FORMULARIO, "Confirmar", margem, yAcoes, largAcao, altAcao, PainelToque.COR_DESTAQUE);
        painelToque.adicionar(AcaoConta.CANCELAR_FORMULARIO, "Cancelar", margem + largAcao + gap, yAcoes, largAcao, altAcao, PainelToque.COR_PERIGO);
    }

    public void executarAcao(AcaoConta acao) {
        if (acao == null) {
            return;
        }
        if (acao == AcaoConta.VOLTAR_MENU) {
            voltarAoMenuInicial();
            return;
        }
        if (conta.ocupado()) {
            return;
        }
        switch (acao) {
            case ENTRAR -> abrirFormulario("LOGIN", false);
            case CADASTRAR -> abrirFormulario("CADASTRO", false);
            case CAMPO_NOME -> {
                if (formulario()) {
                    campoSenha = false;
                    ignorarDigitacao = false;
                    definirTecladoVirtual(true);
                    atualizarLayoutToque(larguraTela, alturaTela);
                }
            }
            case CAMPO_SENHA -> {
                if (formulario()) {
                    campoSenha = true;
                    ignorarDigitacao = false;
                    definirTecladoVirtual(true);
                    atualizarLayoutToque(larguraTela, alturaTela);
                }
            }
            case CONFIRMAR_FORMULARIO -> {
                if (formulario()) {
                    enviarFormulario();
                }
            }
            case CANCELAR_FORMULARIO -> encerrarFormulario();
            case HISTORICO -> abrirHistorico();
            case RANKING -> abrirRanking();
            case LOCAL -> abrirLocal();
            case SAIR -> sairDaConta();
            case ATUALIZAR -> {
                if (formulario()) {
                    encerrarFormulario();
                }
                atualizarConsultaAtual();
            }
            case PAGINA_ANTERIOR -> {
                if (formulario()) {
                    encerrarFormulario();
                }
                voltarPaginaHistorico();
            }
            case PROXIMA_PAGINA -> {
                if (formulario()) {
                    encerrarFormulario();
                }
                avancarPaginaHistorico();
            }
            case VOLTAR_MENU -> voltarAoMenuInicial();
        }
    }

    public void executarAcaoConta(AcaoConta acao) {
        executarAcao(acao);
    }

    public PainelToque<AcaoConta> getPainelToque() {
        return painelToque;
    }

    public ControleToque<AcaoConta> getControleToque() {
        return controleToque;
    }

    public InputMultiplexer getEntradaCombinada() {
        return entradaCombinada;
    }

    public String getModo() {
        return modo;
    }

    public boolean isTecladoVirtualVisivel() {
        return tecladoVirtualVisivel;
    }

    public boolean isCampoSenhaFocado() {
        return campoSenha;
    }

    public boolean processarTecla(int tecla) {
        return pressionar(tecla);
    }

    private boolean formulario() { return modo.equals("LOGIN") || modo.equals("CADASTRO"); }

    private void definirTecladoVirtual(boolean visivel) {
        this.tecladoVirtualVisivel = visivel;
        if (Gdx.input != null) {
            Gdx.input.setOnscreenKeyboardVisible(visivel);
        }
    }

    private void abrirFormulario(String novoModo, boolean viaTeclado) {
        boolean mudouModo = !novoModo.equals(modo);
        modo = novoModo;
        if (mudouModo) {
            campoSenha = false;
            senha = "";
        }
        ignorarDigitacao = viaTeclado;
        definirTecladoVirtual(true);
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void limparEstadoFormulario() {
        senha = "";
        campoSenha = false;
        ignorarDigitacao = false;
        if (formulario()) {
            modo = "MENU";
        }
        definirTecladoVirtual(false);
    }

    private void encerrarFormulario() {
        limparEstadoFormulario();
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void enviarFormulario() {
        if (modo.equals("LOGIN")) {
            conta.entrar(nome, senha);
        } else if (modo.equals("CADASTRO")) {
            conta.cadastrar(nome, senha);
        }
        senha = "";
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void abrirHistorico() {
        limparEstadoFormulario();
        modo = "HISTORICO";
        conta.historico(0);
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void abrirRanking() {
        limparEstadoFormulario();
        modo = "RANKING";
        conta.ranking();
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void abrirLocal() {
        limparEstadoFormulario();
        modo = "LOCAL";
        conta.local();
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void sairDaConta() {
        limparEstadoFormulario();
        conta.sair();
        modo = "MENU";
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void atualizarConsultaAtual() {
        if (modo.equals("HISTORICO")) conta.historico(conta.pagina());
        else if (modo.equals("RANKING")) conta.ranking();
        else if (modo.equals("LOCAL")) conta.local();
    }

    private void avancarPaginaHistorico() {
        if (modo.equals("HISTORICO") && conta.pagina() + 1 < conta.totalPaginas()) {
            conta.historico(conta.pagina() + 1);
        }
    }

    private void voltarPaginaHistorico() {
        if (modo.equals("HISTORICO") && conta.pagina() > 0) {
            conta.historico(conta.pagina() - 1);
        }
    }

    private void voltarAoMenuInicial() {
        senha = "";
        ignorarDigitacao = false;
        definirTecladoVirtual(false);
        jogo.abrirTelaInicio();
    }

    private boolean pressionar(int tecla) {
        if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) {
            voltarAoMenuInicial();
            return true;
        }
        if (conta.ocupado()) return true;
        if (formulario()) {
            if (tecla == Input.Keys.TAB) {
                campoSenha = !campoSenha;
                atualizarLayoutToque(larguraTela, alturaTela);
            }
            if (tecla == Input.Keys.ENTER) {
                enviarFormulario();
            }
            if (tecla == Input.Keys.F1) {
                encerrarFormulario();
            }
            return true;
        }
        switch (tecla) {
            case Input.Keys.L -> abrirFormulario("LOGIN", true);
            case Input.Keys.C -> abrirFormulario("CADASTRO", true);
            case Input.Keys.H -> abrirHistorico();
            case Input.Keys.R -> abrirRanking();
            case Input.Keys.O -> abrirLocal();
            case Input.Keys.S -> sairDaConta();
            case Input.Keys.T -> atualizarConsultaAtual();
            case Input.Keys.RIGHT -> avancarPaginaHistorico();
            case Input.Keys.LEFT -> voltarPaginaHistorico();
            default -> { return false; }
        }
        return true;
    }
    @Override public void show() {
        if (Gdx.graphics != null) {
            atualizarLayoutToque(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            if (shapeRenderer == null) shapeRenderer = new ShapeRenderer();
            if (batch == null) batch = new SpriteBatch();
            if (fonte == null) fonte = new BitmapFont();
        }
        if (Gdx.input != null) {
            Gdx.input.setCatchKey(Input.Keys.BACK, true);
            Gdx.input.setInputProcessor(entradaCombinada);
        }
    }
    @Override public void resize(int largura, int altura) {
        atualizarLayoutToque(largura, altura);
    }
    @Override public void pause() {
        definirTecladoVirtual(false);
    }
    @Override public void render(float delta) {
        ScreenUtils.clear(.05f, .07f, .16f, 1);
        float larguraAtual = Gdx.graphics.getWidth();
        float alturaAtual = Gdx.graphics.getHeight();
        if (larguraAtual != larguraTela || alturaAtual != alturaTela) {
            atualizarLayoutToque(larguraAtual, alturaAtual);
        }

        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);
        shapeRenderer.updateMatrices();
        batch.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);

        float margem = Math.max(10f, Math.min(28f, Math.min(larguraTela, alturaTela) * 0.03f));
        float larguraTexto = Math.max(180f, larguraTela - 2f * margem);
        float passo = Math.max(20f, Math.min(30f, alturaTela * 0.05f));

        batch.begin();
        fonte.draw(batch, "CONTA E RESULTADOS | " + conta.nome(), margem, alturaTela - margem, larguraTexto, Align.left, false);
        fonte.draw(batch, conta.mensagem(), margem, baseConteudoY, larguraTexto, Align.left, true);
        if (formulario()) {
            float y = baseConteudoY - passo * 1.8f;
            fonte.draw(batch, modo + " | Toque nos campos ou use TAB / ENTER / F1", margem, y, larguraTexto, Align.left, true);
        } else {
            float y = baseConteudoY - passo * 1.8f;
            float limiteInferior = margem + 52f;
            for (String linha : conta.linhas()) {
                if (y < limiteInferior) break;
                fonte.draw(batch, linha, margem, y, larguraTexto, Align.left, true);
                y -= passo;
            }
        }
        batch.end();
        painelToque.desenhar(shapeRenderer, batch, fonte);
    }
    @Override public void hide() {
        senha = "";
        ignorarDigitacao = false;
        definirTecladoVirtual(false);
        if (Gdx.input != null && Gdx.input.getInputProcessor() == entradaCombinada) {
            Gdx.input.setInputProcessor(null);
        }
    }
    @Override public void dispose() {
        hide();
        if (shapeRenderer != null) { shapeRenderer.dispose(); shapeRenderer = null; }
        if (batch != null) { batch.dispose(); batch = null; }
        if (fonte != null) { fonte.dispose(); fonte = null; }
    }
}