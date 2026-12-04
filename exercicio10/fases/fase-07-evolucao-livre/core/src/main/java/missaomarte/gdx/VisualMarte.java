package missaomarte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import missaomarte.dominio.TipoPassageiro;

/** Identidade visual procedural: sem downloads, arquivos externos ou estado global mutavel. */
final class VisualMarte {
    static final Color TEXTO = Color.valueOf("E9EEF3");
    static final Color SUAVE = Color.valueOf("94A8B8");
    static final Color LARANJA = Color.valueOf("FFAE70");
    static final Color MENTA = Color.valueOf("72E2CB");
    static final Color COR_ASTRONAUTA = Color.valueOf("FFD84D");
    static final Color COR_ENGENHEIRO = Color.valueOf("3ED0F5");
    static final Color COR_PROFESSOR = Color.valueOf("C49BFF");
    static final Color PROJETIL_HALO = Color.valueOf("FF389C");
    static final Color PROJETIL_RASTRO = Color.valueOf("FF7A2F");
    static final Color PROJETIL_NUCLEO = Color.valueOf("FFF6D6");

    private VisualMarte() {}

    static Color corDoPassageiro(TipoPassageiro tipo) {
        if (tipo == null) {
            return COR_ASTRONAUTA;
        }
        return switch (tipo) {
            case ASTRONAUTA -> COR_ASTRONAUTA;
            case ENGENHEIRO -> COR_ENGENHEIRO;
            case PROFESSOR -> COR_PROFESSOR;
        };
    }

    static void texto(SpriteBatch batch, BitmapFont font, String texto, float x, float y,
                      float largura, float escala, Color cor) {
        float escalaOriginal=font.getData().scaleX;
        font.getData().setScale(escalaOriginal*escala);
        font.setColor(cor);
        font.draw(batch, texto, x, y, largura, Align.left, true);
        font.getData().setScale(escalaOriginal);
        font.setColor(Color.WHITE);
    }

    static void fundo(ShapeRenderer s, float w, float h, float tempo, boolean paisagem) {
        s.begin(ShapeRenderer.ShapeType.Filled);
        s.rect(0, 0, w, h, Color.valueOf("17232F"), Color.valueOf("211D2B"),
                Color.valueOf("080F1C"), Color.valueOf("080F1C"));
        for (int i = 0; i < 85; i++) {
            float x = ((i * 7919L % 1009) / 1009f) * w;
            float y = ((i * 3571L % 997) / 997f) * h;
            float brilho = 0.4f + 0.18f * (float) Math.sin(tempo * .65f + i);
            s.setColor(brilho, brilho + .09f, brilho + .15f, 1);
            s.circle(x, y, i % 9 == 0 ? 1.5f : .7f, 8);
        }
        if (paisagem) {
            float r = Math.min(w * (h>w?.19f:.23f), h * .32f), px = w * .80f, py = h * (h>w?.52f:.63f);
            s.setColor(.18f, .16f, .21f, 1); s.circle(px, py, r + 7, 96);
            s.setColor(.68f, .31f, .21f, 1); s.circle(px, py, r, 96);
            s.setColor(.76f, .39f, .25f, 1); s.ellipse(px-r*.83f, py-r*.65f, r*1.5f, r*1.52f, 80);
            s.setColor(.64f, .28f, .20f, 1);
            s.ellipse(px-r*.45f, py+r*.12f, r*.55f, r*.22f, 32);
            s.ellipse(px+r*.20f, py-r*.35f, r*.42f, r*.30f, 32);
            s.setColor(.88f, .52f, .32f, 1); s.ellipse(px-r*.55f, py+r*.47f, r*.55f, r*.11f, 32);
            for (int camada = 0; camada < 3; camada++) {
                s.setColor(.20f - camada*.045f, .14f-camada*.025f, .16f-camada*.018f, 1);
                float base = h * (.29f - camada*.075f);
                for (int i = 0; i < 40; i++) {
                    float x1 = w*i/40f, x2 = w*(i+1)/40f;
                    float y1 = base + (float)Math.sin(i*.19f + camada*2)*h*.055f;
                    float y2 = base + (float)Math.sin((i+1)*.19f + camada*2)*h*.055f;
                    s.triangle(x1, 0, x1, y1, x2, y2);
                    s.triangle(x1, 0, x2, y2, x2, 0);
                }
            }
        }
        s.end();
    }
}
