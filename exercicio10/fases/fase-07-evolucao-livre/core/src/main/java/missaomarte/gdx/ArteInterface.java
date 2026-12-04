package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

/** Arte e tipografia locais, disponíveis também sem conexão. */
final class ArteInterface implements Disposable {
    private final Texture hangar = new Texture(Gdx.files.internal("interface/hangar.png"));
    final BitmapFont titulo = fonte(72);

    ArteInterface() {
        hangar.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    static BitmapFont fonte(int tamanho) {
        BitmapFont f = new BitmapFont(Gdx.files.internal("interface/rajdhani-"+tamanho+".fnt"));
        f.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        f.getData().lineHeight = f.getCapHeight() * 1.35f;
        f.getData().down = -f.getData().lineHeight;
        f.getData().setScale(tamanho==32?.65f:1f);
        return f;
    }

    static void texto(SpriteBatch b, BitmapFont f, String valor, float x, float y, float w, float pixels, Color cor) {
        float escala=f.getData().scaleX;
        f.getData().setScale(1);
        f.getData().setScale(pixels/f.getCapHeight());
        f.setColor(cor);
        f.draw(b,valor,x,y,w,Align.left,true);
        f.getData().setScale(escala);
        f.setColor(Color.WHITE);
    }

    void fundo(SpriteBatch b, ShapeRenderer s, float w, float h, float tempo) {
        boolean retrato=h>w;
        float escala=Math.max(w/hangar.getWidth(),h/hangar.getHeight())*1.015f;
        float iw=hangar.getWidth()*escala, ih=hangar.getHeight()*escala;
        float x=retrato?w*.62f-iw*.74f:(w-iw)/2;
        float y=(h-ih)/2+(float)Math.sin(tempo*.13f)*2;
        b.begin(); b.setColor(Color.WHITE); b.draw(hangar,x,y,iw,ih); b.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);
        s.begin(ShapeRenderer.ShapeType.Filled);
        if(retrato) {
            s.rect(0,0,w,h,new Color(.025f,.045f,.07f,.98f),new Color(.025f,.045f,.07f,.98f),
                    new Color(.025f,.045f,.07f,.28f),new Color(.025f,.045f,.07f,.28f));
        } else {
            s.rect(0,0,w*.68f,h,new Color(.025f,.045f,.07f,.94f),new Color(.025f,.045f,.07f,0),
                    new Color(.025f,.045f,.07f,0),new Color(.025f,.045f,.07f,.94f));
        }
        s.setColor(.60f,.80f,.85f,.25f);
        for(int i=0;i<24;i++) {
            float px=(i*137.7f+tempo*(3+i%3))%w;
            float py=(i*73.3f+tempo*(1+i%2))%h;
            s.circle(px,py,i%3==0?1.5f:.7f,8);
        }
        s.end(); Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override public void dispose() { hangar.dispose(); titulo.dispose(); }
}
