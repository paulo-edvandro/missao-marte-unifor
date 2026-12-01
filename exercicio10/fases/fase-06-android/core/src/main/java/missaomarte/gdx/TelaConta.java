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
        PROXIMA_PAGINA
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
    private boolean campoSenha, ignorarDigitacao;
    private String modo = "MENU";
    private final InputAdapter entrada = new InputAdapter() {
        @Override public boolean keyDown(int tecla) { return pressionar(tecla); }
        @Override public boolean keyUp(int tecla) { ignorarDigitacao = false; return false; }
        @Override public boolean keyTyped(char letra) {
            if (!formulario() || conta.ocupado() || ignorarDigitacao) return false;
            if (letra == '\b') {
                if (campoSenha && !senha.isEmpty()) senha = senha.substring(0, senha.length() - 1);
                else if (!campoSenha && !nome.isEmpty()) nome = nome.substring(0, nome.length() - 1);
            } else if (!Character.isISOControl(letra)) {
                if (campoSenha && senha.length() < 128) senha += letra;
                else if (!campoSenha && nome.length() < 20) nome += letra;
            }
            return true;
        }
    };

    public TelaConta(MissaoMarteGame jogo) {
        this.jogo = jogo;
        this.conta = jogo.getConta();
        this.controleToque = new ControleToque<>(painelToque, this::executarAcaoConta, () -> this.alturaTela);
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

        float largPag = Math.min(130f, (larguraUtil - gap) / 2f);
        painelToque.adicionar(AcaoConta.PAGINA_ANTERIOR, "< Anterior", margem, margem, largPag, altBtn);
        painelToque.adicionar(AcaoConta.PROXIMA_PAGINA, "Proxima >", margem + largPag + gap, margem, largPag, altBtn);
    }

    public void executarAcaoConta(AcaoConta acao) {
        if (acao == null) {
            return;
        }
        switch (acao) {
            case ENTRAR -> pressionar(Input.Keys.L);
            case CADASTRAR -> pressionar(Input.Keys.C);
            case HISTORICO -> pressionar(Input.Keys.H);
            case RANKING -> pressionar(Input.Keys.R);
            case LOCAL -> pressionar(Input.Keys.O);
            case SAIR -> pressionar(Input.Keys.S);
            case ATUALIZAR -> pressionar(Input.Keys.T);
            case VOLTAR_MENU -> pressionar(Input.Keys.ESCAPE);
            case PAGINA_ANTERIOR -> pressionar(Input.Keys.LEFT);
            case PROXIMA_PAGINA -> pressionar(Input.Keys.RIGHT);
        }
    }

    public PainelToque<AcaoConta> getPainelToque() {
        return painelToque;
    }

    public ControleToque<AcaoConta> getControleToque() {
        return controleToque;
    }

    public String getModo() {
        return modo;
    }

    public boolean processarTecla(int tecla) {
        return pressionar(tecla);
    }

    private boolean formulario() { return modo.equals("LOGIN") || modo.equals("CADASTRO"); }
    private boolean pressionar(int tecla) {
        if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) { senha = ""; jogo.abrirTelaInicio(); return true; }
        if (conta.ocupado()) return true;
        if (formulario()) {
            if (tecla == Input.Keys.TAB) campoSenha = !campoSenha;
            if (tecla == Input.Keys.ENTER) {
                if (modo.equals("LOGIN")) conta.entrar(nome, senha); else conta.cadastrar(nome, senha);
                senha = "";
            }
            if (tecla == Input.Keys.F1) { senha = ""; modo = "MENU"; }
            return true;
        }
        switch (tecla) {
            case Input.Keys.L -> { modo = "LOGIN"; campoSenha = false; ignorarDigitacao = true; }
            case Input.Keys.C -> { modo = "CADASTRO"; campoSenha = false; ignorarDigitacao = true; }
            case Input.Keys.H -> { modo = "HISTORICO"; conta.historico(0); }
            case Input.Keys.R -> { modo = "RANKING"; conta.ranking(); }
            case Input.Keys.O -> { modo = "LOCAL"; conta.local(); }
            case Input.Keys.S -> { conta.sair(); modo = "MENU"; }
            case Input.Keys.T -> {
                if (modo.equals("HISTORICO")) conta.historico(conta.pagina());
                else if (modo.equals("RANKING")) conta.ranking();
                else if (modo.equals("LOCAL")) conta.local();
            }
            case Input.Keys.RIGHT -> { if (modo.equals("HISTORICO") && conta.pagina() + 1 < conta.totalPaginas()) conta.historico(conta.pagina() + 1); }
            case Input.Keys.LEFT -> { if (modo.equals("HISTORICO") && conta.pagina() > 0) conta.historico(conta.pagina() - 1); }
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
            fonte.draw(batch, modo + " | TAB troca campo; ENTER envia; F1 volta ao menu", margem, y, larguraTexto, Align.left, true);
            y -= passo * 1.4f;
            fonte.draw(batch, "Nome (3-20): " + (campoSenha ? "" : "> ") + nome, margem, y, larguraTexto, Align.left, true);
            y -= passo * 1.2f;
            fonte.draw(batch, "Senha (8+): " + (campoSenha ? "> " : "") + "*".repeat(Math.min(senha.length(), 24)), margem, y, larguraTexto, Align.left, true);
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