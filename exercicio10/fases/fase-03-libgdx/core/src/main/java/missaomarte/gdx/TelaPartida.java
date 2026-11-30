package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.function.Consumer;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;

public class TelaPartida implements Screen {
    private static final float MARGEM_GRADE = 40f;
    private static final float LARGURA_PAINEL = 260f;

    private final SessaoPartida sessao;
    private final Consumer<SessaoPartida> aoEncerrarPartida;
    private final ControleTeclado controleTeclado;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private boolean descartada;
    private boolean encerramentoNotificado;

    public TelaPartida(SessaoPartida sessao) {
        this((Consumer<SessaoPartida>) null, sessao);
    }

    public TelaPartida(MissaoMarteGame jogo, SessaoPartida sessao) {
        this(jogo != null ? jogo::abrirTelaFimPartida : null, sessao);
    }

    public TelaPartida(Consumer<SessaoPartida> aoEncerrarPartida, SessaoPartida sessao) {
        this.sessao = sessao;
        this.aoEncerrarPartida = aoEncerrarPartida;
        this.controleTeclado = new ControleTeclado(this::encaminharAcao);
    }

    public void encaminharAcao(Acao acao) {
        sessao.executar(acao);
        verificarEncerramento();
    }

    private void verificarEncerramento() {
        if (!encerramentoNotificado && sessao.getSituacao() != Situacao.EM_ANDAMENTO) {
            encerramentoNotificado = true;
            if (aoEncerrarPartida != null) {
                aoEncerrarPartida.accept(sessao);
            }
        }
    }

    public SessaoPartida getSessao() {
        return sessao;
    }

    public ControleTeclado getControleTeclado() {
        return controleTeclado;
    }

    public boolean isDescartada() {
        return descartada;
    }

    @Override
    public void show() {
        if (Gdx.graphics != null) {
            if (shapeRenderer == null) {
                shapeRenderer = new ShapeRenderer();
            }
            if (spriteBatch == null) {
                spriteBatch = new SpriteBatch();
            }
            if (font == null) {
                font = new BitmapFont();
                font.setColor(Color.WHITE);
            }
        }
        if (Gdx.input != null) {
            Gdx.input.setInputProcessor(controleTeclado);
        }
    }

    @Override
    public void render(float delta) {
        if (sessao.getSituacao() != Situacao.EM_ANDAMENTO) {
            verificarEncerramento();
            if (descartada) {
                return;
            }
        }

        ScreenUtils.clear(0.05f, 0.07f, 0.16f, 1.0f);

        Missao missao = sessao.getMissao();
        int limite = missao.getLimite();
        int totalCelulas = limite * 2 + 1;

        float larguraTela = Gdx.graphics.getWidth();
        float alturaTela = Gdx.graphics.getHeight();
        float areaGradeDisp = Math.min(larguraTela - LARGURA_PAINEL - MARGEM_GRADE * 2, alturaTela - MARGEM_GRADE * 2);
        float tamanhoCelula = Math.max(16f, areaGradeDisp / totalCelulas);
        float tamanhoGrade = tamanhoCelula * totalCelulas;
        float origemX = MARGEM_GRADE;
        float origemY = (alturaTela - tamanhoGrade) / 2f;

        desenharMapa(missao, limite, totalCelulas, origemX, origemY, tamanhoCelula);
        desenharPainelTexto(missao, origemX + tamanhoGrade + 30f, alturaTela - MARGEM_GRADE);
    }

    private void desenharMapa(Missao missao, int limite, int totalCelulas,
                              float origemX, float origemY, float tamanhoCelula) {
        shapeRenderer.begin(ShapeType.Filled);

        // Fundo da grade
        shapeRenderer.setColor(0.09f, 0.12f, 0.24f, 1.0f);
        shapeRenderer.rect(origemX, origemY, totalCelulas * tamanhoCelula, totalCelulas * tamanhoCelula);

        // Base (0, 0)
        float baseX = paraTelaX(0, limite, origemX, tamanhoCelula);
        float baseY = paraTelaY(0, limite, origemY, tamanhoCelula);
        shapeRenderer.setColor(0.18f, 0.65f, 0.35f, 1.0f);
        shapeRenderer.rect(baseX + 3f, baseY + 3f, tamanhoCelula - 6f, tamanhoCelula - 6f);

        // Passageiros
        shapeRenderer.setColor(0.95f, 0.80f, 0.20f, 1.0f);
        for (Passageiro passageiro : missao.getPassageiros()) {
            float px = paraTelaX(passageiro.getX(), limite, origemX, tamanhoCelula) + tamanhoCelula / 2f;
            float py = paraTelaY(passageiro.getY(), limite, origemY, tamanhoCelula) + tamanhoCelula / 2f;
            shapeRenderer.circle(px, py, tamanhoCelula * 0.30f);
        }

        // Perigos
        shapeRenderer.setColor(0.90f, 0.25f, 0.25f, 1.0f);
        for (Perigo perigo : missao.getPerigos()) {
            float ax = paraTelaX(perigo.getX(), limite, origemX, tamanhoCelula);
            float ay = paraTelaY(perigo.getY(), limite, origemY, tamanhoCelula);
            float margem = tamanhoCelula * 0.20f;
            shapeRenderer.rect(ax + margem, ay + margem, tamanhoCelula - margem * 2, tamanhoCelula - margem * 2);
        }

        // Nave
        Nave nave = missao.getNave();
        float nx = paraTelaX(nave.getX(), limite, origemX, tamanhoCelula) + tamanhoCelula / 2f;
        float ny = paraTelaY(nave.getY(), limite, origemY, tamanhoCelula) + tamanhoCelula / 2f;
        shapeRenderer.setColor(0.25f, 0.75f, 0.98f, 1.0f);
        shapeRenderer.circle(nx, ny, tamanhoCelula * 0.36f);

        shapeRenderer.end();

        // Linhas da grade
        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(0.22f, 0.28f, 0.45f, 1.0f);
        float tamanhoGrade = totalCelulas * tamanhoCelula;
        for (int i = 0; i <= totalCelulas; i++) {
            float deslocamento = i * tamanhoCelula;
            shapeRenderer.line(origemX + deslocamento, origemY, origemX + deslocamento, origemY + tamanhoGrade);
            shapeRenderer.line(origemX, origemY + deslocamento, origemX + tamanhoGrade, origemY + deslocamento);
        }
        shapeRenderer.end();
    }

    private void desenharPainelTexto(Missao missao, float painelX, float topoY) {
        Nave nave = missao.getNave();
        spriteBatch.begin();
        float y = topoY;
        float passo = 26f;

        font.draw(spriteBatch, "MISSAO MARTE", painelX, y);
        y -= passo * 1.4f;
        font.draw(spriteBatch, "Pontos: " + sessao.getPontos(), painelX, y);
        y -= passo;
        font.draw(spriteBatch, "Vidas: " + nave.getVidas(), painelX, y);
        y -= passo;
        font.draw(spriteBatch, "Movimentos: " + sessao.getMovimentos(), painelX, y);
        y -= passo;
        font.draw(spriteBatch, "Nave: (" + nave.getX() + ", " + nave.getY() + ")", painelX, y);
        y -= passo;
        font.draw(spriteBatch, "A bordo: " + missao.getABordo() + "/" + nave.getCapacidade(), painelX, y);
        y -= passo;
        font.draw(spriteBatch, "Entregues: " + missao.getEntregues() + "/" + missao.getTotal(), painelX, y);
        y -= passo * 1.3f;
        font.draw(spriteBatch, "Situacao: " + sessao.getSituacao(), painelX, y);
        y -= passo;
        font.draw(spriteBatch, "Aviso: " + sessao.getAviso(), painelX, y);
        y -= passo * 1.5f;
        font.draw(spriteBatch, "Legenda:", painelX, y);
        y -= passo;
        font.draw(spriteBatch, "Azul = Nave | Verde = Base (0,0)", painelX, y);
        y -= passo;
        font.draw(spriteBatch, "Amarelo = Passageiro | Vermelho = Perigo", painelX, y);

        spriteBatch.end();
    }

    private float paraTelaX(int xDominio, int limite, float origemX, float tamanhoCelula) {
        int coluna = xDominio + limite;
        return origemX + coluna * tamanhoCelula;
    }

    private float paraTelaY(int yDominio, int limite, float origemY, float tamanhoCelula) {
        int linhaInvertida = limite - yDominio;
        return origemY + linhaInvertida * tamanhoCelula;
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        limparInputProcessor();
    }

    @Override
    public void dispose() {
        descartada = true;
        limparInputProcessor();
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
            shapeRenderer = null;
        }
        if (spriteBatch != null) {
            spriteBatch.dispose();
            spriteBatch = null;
        }
        if (font != null) {
            font.dispose();
            font = null;
        }
    }

    private void limparInputProcessor() {
        if (Gdx.input != null && Gdx.input.getInputProcessor() == controleTeclado) {
            Gdx.input.setInputProcessor(null);
        }
    }
}
