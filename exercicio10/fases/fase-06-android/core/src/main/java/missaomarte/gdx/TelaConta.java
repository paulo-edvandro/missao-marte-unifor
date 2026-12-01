package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import missaomarte.aplicacao.online.ContaOnline;

/** Tela de conta por teclado, no mesmo estilo do cliente da equipe. */
public final class TelaConta extends ScreenAdapter {
    private final MissaoMarteGame jogo;
    private final ContaOnline conta;
    private final FitViewport viewport = new FitViewport(1000, 700);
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
    public TelaConta(MissaoMarteGame jogo) { this.jogo = jogo; conta = jogo.getConta(); }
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
        batch = new SpriteBatch(); fonte = new BitmapFont();
        Gdx.input.setInputProcessor(entrada);
    }
    @Override public void resize(int largura, int altura) { viewport.update(largura, altura, true); }
    @Override public void render(float delta) {
        ScreenUtils.clear(.05f, .07f, .16f, 1);
        viewport.apply(); batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        fonte.draw(batch, "CONTA E RESULTADOS | " + conta.nome(), 35, 660);
        fonte.draw(batch, "[L] Entrar  [C] Cadastrar  [H] Historico  [R] Ranking global  [O] Local", 35, 620);
        fonte.draw(batch, "[S] Sair da conta  [ESC] Voltar ao jogo  [T] Atualizar / tentar consulta novamente", 35, 590);
        fonte.draw(batch, conta.mensagem(), 35, 550, 920, com.badlogic.gdx.utils.Align.left, true);
        if (formulario()) {
            fonte.draw(batch, modo + " | TAB troca campo; ENTER envia; F1 volta ao menu", 35, 480);
            fonte.draw(batch, "Nome (3-20 letras/numeros/_/-): " + (campoSenha ? "" : "> ") + nome, 35, 440);
            fonte.draw(batch, "Senha (min. 8 caracteres, max. 72 bytes): " + (campoSenha ? "> " : "") + "*".repeat(Math.min(senha.length(), 24)), 35, 400);
            fonte.draw(batch, "Senha apagada apos envio. Para tentar novamente, digite-a de novo.", 35, 355);
        } else {
            float y = 475;
            for (String linha : conta.linhas()) { fonte.draw(batch, linha, 35, y, 920, com.badlogic.gdx.utils.Align.left, true); y -= 35; }
            if (modo.equals("HISTORICO")) fonte.draw(batch, "Setas esquerda/direita: mudar pagina", 35, 65);
        }
        batch.end();
    }
    @Override public void hide() { senha = ""; if (Gdx.input.getInputProcessor() == entrada) Gdx.input.setInputProcessor(null); }
    @Override public void dispose() { hide(); if (batch != null) batch.dispose(); if (fonte != null) fonte.dispose(); }
}