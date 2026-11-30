package missaomarte.gdx;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ScreenUtils;

public class MissaoMarteGame extends ApplicationAdapter {
    private int largura;
    private int altura;

    @Override
    public void create() {
        largura = Gdx.graphics.getWidth();
        altura = Gdx.graphics.getHeight();
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.05f, 0.07f, 0.16f, 1.0f);
    }

    @Override
    public void resize(int width, int height) {
        largura = width;
        altura = height;
    }

    @Override
    public void dispose() {
    }

    public int getLargura() {
        return largura;
    }

    public int getAltura() {
        return altura;
    }
}
