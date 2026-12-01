package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import missaomarte.aplicacao.online.ContaOnline;

/** Tela de conta por teclado e toque, no mesmo estilo do cliente da equipe. */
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

    private final MissaoMarteGame jogo;
    private final ContaOnline conta;
    private final FitViewport viewport = new FitViewport(1000, 700);
    private final PainelToque<AcaoConta> painelToque = new PainelToque<>();
    private final ControleToque<AcaoConta> controleToque;
    private final InputMultiplexer entradaCombinada;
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
        this.controleToque = new ControleToque<>(painelToque, this::executarAcaoConta, (screenX, screenY) -> {
            if (Gdx.graphics != null && viewport.getScreenWidth() > 0 && viewport.getScreenHeight() > 0) {
                return viewport.unproject(new Vector2(screenX, screenY));
            }
            return new Vector2(screenX, 700f - screenY);
        });
        this.entradaCombinada = new InputMultiplexer(entrada, controleToque);
        configurarBotoesToque();
    }

    private void configurarBotoesToque() {
        painelToque.limpar();
        float yTopo = 594f;
        float h = 34f;
        painelToque.adicionar(AcaoConta.ENTRAR, "Entrar", 35f, yTopo, 96f, h);
        painelToque.adicionar(AcaoConta.CADASTRAR, "Cadastrar", 141f, yTopo, 112f, h);
        painelToque.adicionar(AcaoConta.HISTORICO, "Historico", 263f, yTopo, 108f, h);
        painelToque.adicionar(AcaoConta.RANKING, "Ranking", 381f, yTopo, 102f, h);
        painelToque.adicionar(AcaoConta.LOCAL, "Local", 493f, yTopo, 88f, h);
        painelToque.adicionar(AcaoConta.SAIR, "Sair", 591f, yTopo, 82f, h, PainelToque.COR_PERIGO);
        painelToque.adicionar(AcaoConta.ATUALIZAR, "Atualizar", 683f, yTopo, 110f, h);
        painelToque.adicionar(AcaoConta.VOLTAR_MENU, "Voltar", 803f, yTopo, 152f, h, PainelToque.COR_DESTAQUE);

        painelToque.adicionar(AcaoConta.PAGINA_ANTERIOR, "< Anterior", 35f, 18f, 130f, h);
        painelToque.adicionar(AcaoConta.PROXIMA_PAGINA, "Proxima >", 177f, 18f, 130f, h);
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

    private boolean formulario() { return modo.equals("LOGIN") || modo.equals("CADASTRO"); }
    private boolean pressionar(int tecla) {
        if (tecla == Input.Keys.ESCAPE) { senha = ""; jogo.abrirTelaInicio(); return true; }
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
            if (shapeRenderer == null) shapeRenderer = new ShapeRenderer();
            if (batch == null) batch = new SpriteBatch();
            if (fonte == null) fonte = new BitmapFont();
        }
        if (Gdx.input != null) {
            Gdx.input.setInputProcessor(entradaCombinada);
        }
    }
    @Override public void resize(int largura, int altura) { viewport.update(largura, altura, true); }
    @Override public void render(float delta) {
        ScreenUtils.clear(.05f, .07f, .16f, 1);
        viewport.apply();
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        fonte.draw(batch, "CONTA E RESULTADOS | " + conta.nome(), 35, 670);
        fonte.draw(batch, "[L] Entrar  [C] Cadastrar  [H] Historico  [R] Ranking  [O] Local  [S] Sair  [T] Atualizar  [ESC] Voltar", 35, 646);
        fonte.draw(batch, conta.mensagem(), 35, 575, 920, com.badlogic.gdx.utils.Align.left, true);
        if (formulario()) {
            fonte.draw(batch, modo + " | TAB troca campo; ENTER envia; F1 volta ao menu", 35, 480);
            fonte.draw(batch, "Nome (3-20 letras/numeros/_/-): " + (campoSenha ? "" : "> ") + nome, 35, 440);
            fonte.draw(batch, "Senha (min. 8 caracteres, max. 72 bytes): " + (campoSenha ? "> " : "") + "*".repeat(Math.min(senha.length(), 24)), 35, 400);
            fonte.draw(batch, "Senha apagada apos envio. Para tentar novamente, digite-a de novo.", 35, 355);
        } else {
            float y = 475;
            for (String linha : conta.linhas()) { fonte.draw(batch, linha, 35, y, 920, com.badlogic.gdx.utils.Align.left, true); y -= 35; }
            if (modo.equals("HISTORICO")) fonte.draw(batch, "Setas esquerda/direita ou botoes abaixo: mudar pagina", 35, 76);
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