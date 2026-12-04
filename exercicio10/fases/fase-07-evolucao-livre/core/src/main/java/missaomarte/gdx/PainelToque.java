package missaomarte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Conjunto de botoes virtuais retangulares em coordenadas de UI (origem no canto inferior esquerdo).
 * Nao contem nenhuma regra de negocio: apenas mapeia regioes da tela para acoes.
 */
public class PainelToque<T> {
    public static final Color COR_PADRAO = Color.valueOf("223442");
    public static final Color COR_DESTAQUE = Color.valueOf("246B65");
    public static final Color COR_PERIGO = Color.valueOf("613B3C");
    private static final Color COR_BORDA = Color.valueOf("49616E");

    public static final class BotaoToque<T> {
        private final T acao;
        private final String rotulo;
        private final float x;
        private final float y;
        private final float largura;
        private final float altura;
        private final Color corFundo;

        public BotaoToque(T acao, String rotulo, float x, float y, float largura, float altura, Color corFundo) {
            this.acao = Objects.requireNonNull(acao, "acao nao pode ser nula");
            this.rotulo = rotulo != null ? rotulo : "";
            this.x = x;
            this.y = y;
            this.largura = largura;
            this.altura = altura;
            this.corFundo = corFundo != null ? corFundo : COR_PADRAO;
        }

        public T getAcao() {
            return acao;
        }

        public String getRotulo() {
            return rotulo;
        }

        public float getX() {
            return x;
        }

        public float getY() {
            return y;
        }

        public float getLargura() {
            return largura;
        }

        public float getAltura() {
            return altura;
        }

        public Color getCorFundo() {
            return corFundo;
        }

        public float getCentroX() {
            return x + largura / 2f;
        }

        public float getCentroY() {
            return y + altura / 2f;
        }

        public boolean contem(float px, float py) {
            return px >= x && px <= x + largura && py >= y && py <= y + altura;
        }
    }

    private final List<BotaoToque<T>> botoes = new ArrayList<>();
    private final GlyphLayout layoutTexto = new GlyphLayout();

    public void limpar() {
        botoes.clear();
    }

    public PainelToque<T> adicionar(T acao, String rotulo, float x, float y, float largura, float altura) {
        return adicionar(acao, rotulo, x, y, largura, altura, COR_PADRAO);
    }

    public PainelToque<T> adicionar(T acao, String rotulo, float x, float y, float largura, float altura, Color corFundo) {
        botoes.add(new BotaoToque<>(acao, rotulo, x, y, largura, altura, corFundo));
        return this;
    }

    public List<BotaoToque<T>> getBotoes() {
        return Collections.unmodifiableList(botoes);
    }

    public Optional<BotaoToque<T>> buscarBotao(T acao) {
        for (BotaoToque<T> botao : botoes) {
            if (Objects.equals(botao.getAcao(), acao)) {
                return Optional.of(botao);
            }
        }
        return Optional.empty();
    }

    public Optional<T> localizarAcao(float x, float y) {
        for (BotaoToque<T> botao : botoes) {
            if (botao.contem(x, y)) {
                return Optional.of(botao.getAcao());
            }
        }
        return Optional.empty();
    }

    public void desenhar(ShapeRenderer shapeRenderer, SpriteBatch spriteBatch, BitmapFont font) {
        if (botoes.isEmpty() || shapeRenderer == null || spriteBatch == null || font == null) {
            return;
        }

        shapeRenderer.begin(ShapeType.Filled);
        for (BotaoToque<T> botao : botoes) {
            shapeRenderer.setColor(.025f, .04f, .06f, 1);
            shapeRenderer.rect(botao.getX(), botao.getY()-3, botao.getLargura(), botao.getAltura());
            boolean hover = com.badlogic.gdx.Gdx.input != null && botao.contem(
                    com.badlogic.gdx.Gdx.input.getX(), com.badlogic.gdx.Gdx.graphics.getHeight()-com.badlogic.gdx.Gdx.input.getY());
            shapeRenderer.setColor(botao.getCorFundo());
            if (hover) shapeRenderer.setColor(Math.min(1,botao.getCorFundo().r+.09f),
                    Math.min(1,botao.getCorFundo().g+.09f), Math.min(1,botao.getCorFundo().b+.09f),1);
            shapeRenderer.rect(botao.getX(), botao.getY(), botao.getLargura(), botao.getAltura());
        }
        shapeRenderer.end();

        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(COR_BORDA);
        for (BotaoToque<T> botao : botoes) {
            shapeRenderer.rect(botao.getX(), botao.getY(), botao.getLargura(), botao.getAltura());
        }
        shapeRenderer.end();

        float escalaOriginal=font.getData().scaleX;
        spriteBatch.begin();
        font.setColor(Color.WHITE);
        for (BotaoToque<T> botao : botoes) {
            font.getData().setScale(escalaOriginal);
            layoutTexto.setText(font, botao.getRotulo());
            if (layoutTexto.width > botao.getLargura()-12) {
                font.getData().setScale(escalaOriginal * Math.min(1, Math.max(.45f, (botao.getLargura()-16)/layoutTexto.width)));
                layoutTexto.setText(font, botao.getRotulo());
            }
            float tx = botao.getX() + (botao.getLargura() - layoutTexto.width) / 2f;
            float ty = botao.getY() + (botao.getAltura() + layoutTexto.height) / 2f;
            font.draw(spriteBatch, layoutTexto, tx, ty);
        }
        font.getData().setScale(escalaOriginal);
        spriteBatch.end();
    }
}
