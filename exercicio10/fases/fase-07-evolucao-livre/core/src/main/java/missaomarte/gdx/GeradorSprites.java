package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

public class GeradorSprites implements Disposable {
    private static final int TAMANHO_SPRITE = 64;

    private Texture terreno;
    private Texture baseResgate;
    private Texture nave;
    private Texture passageiro;
    private Texture perigo;
    private boolean descartado;

    public GeradorSprites() {
        if (Gdx.gl != null) {
            carregarTexturas();
        }
    }

    public final void carregarTexturas() {
        if (Gdx.gl == null) {
            return;
        }
        if (terreno == null) {
            terreno = criarTexturaEFechar(criarPixmapTerreno(768));
        }
        if (baseResgate == null) {
            baseResgate = criarTexturaEFechar(criarPixmapBase(TAMANHO_SPRITE));
        }
        if (nave == null) {
            nave = criarTexturaEFechar(criarPixmapNave(TAMANHO_SPRITE));
        }
        if (passageiro == null) {
            passageiro = criarTexturaEFechar(criarPixmapPassageiro(TAMANHO_SPRITE));
        }
        if (perigo == null) {
            perigo = criarTexturaEFechar(criarPixmapPerigo(TAMANHO_SPRITE));
        }
    }

    private static Texture criarTexturaEFechar(Pixmap pixmap) {
        try {
            return new Texture(pixmap);
        } finally {
            pixmap.dispose();
        }
    }

    public static Pixmap criarPixmapTerreno(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        // Superficie continua, com dunas, granulos e crateras deterministicas.
        java.util.Random ruido = new java.util.Random(7027);
        for (int y=0; y<tamanho; y++) {
            for (int x=0; x<tamanho; x++) {
                float onda = (float)(Math.sin(x*.018 + Math.sin(y*.009)*3)*.025
                        + Math.sin(x*.045+y*.018)*.012);
                float grao = ruido.nextFloat()*.035f;
                pm.setColor(.38f+onda+grao, .205f+onda+grao, .16f+onda+grao, 1);
                pm.drawPixel(x,y);
            }
        }
        for (int i=0; i<48; i++) {
            int x=ruido.nextInt(tamanho), y=ruido.nextInt(tamanho);
            int r=Math.max(2, tamanho/100 + ruido.nextInt(Math.max(1,tamanho/32)));
            pm.setColor(.48f,.28f,.20f,.5f); pm.fillCircle(x,y+2,r);
            pm.setColor(.26f,.15f,.14f,.55f); pm.fillCircle(x,y,r);
            pm.setColor(.34f,.19f,.16f,.85f); pm.fillCircle(x+2,y+2,Math.max(1,r-3));
        }
        return pm;
    }

    public static Pixmap criarPixmapBase(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();

        int c = tamanho / 2;
        // Plataforma metálica octogonal/quadrada com borda iluminada
        pm.setColor(0.14f, 0.35f, 0.24f, 0.95f);
        pm.fillRectangle(6, 6, tamanho - 12, tamanho - 12);

        pm.setColor(0.22f, 0.82f, 0.48f, 1.0f);
        pm.drawRectangle(6, 6, tamanho - 12, tamanho - 12);
        pm.drawRectangle(8, 8, tamanho - 16, tamanho - 16);

        // Anel de pouso iluminado
        pm.setColor(0.30f, 0.95f, 0.60f, 1.0f);
        pm.drawCircle(c, c, tamanho / 3);
        pm.drawCircle(c, c, tamanho / 3 - 1);

        // Marcação central "H" de heliponto/base de resgate
        pm.setColor(0.85f, 1.0f, 0.90f, 1.0f);
        int hLarg = 4;
        int hAlt = 18;
        pm.fillRectangle(c - 8, c - hAlt / 2, hLarg, hAlt);
        pm.fillRectangle(c + 8 - hLarg, c - hAlt / 2, hLarg, hAlt);
        pm.fillRectangle(c - 8, c - 2, 16, 4);

        // Luzes de sinalização nos 4 cantos
        pm.setColor(0.45f, 1.0f, 0.70f, 1.0f);
        pm.fillCircle(11, 11, 2);
        pm.fillCircle(tamanho - 12, 11, 2);
        pm.fillCircle(11, tamanho - 12, 2);
        pm.fillCircle(tamanho - 12, tamanho - 12, 2);
        return pm;
    }

    public static Pixmap criarPixmapNave(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();

        int c = tamanho / 2;

        // Explorador de resgate: silhueta larga e motores duplos.
        pm.setColor(.06f,.11f,.15f,.7f); for(int dy=-8;dy<=8;dy++) { int dx=(int)(24*Math.sqrt(1-dy*dy/64.0)); pm.drawLine(32-dx,50+dy,32+dx,50+dy); }
        pm.setColor(.18f,.29f,.36f,1); pm.fillTriangle(5,47,23,22,32,48);
        pm.fillTriangle(59,47,41,22,32,48);
        pm.setColor(.54f,.69f,.72f,1); pm.fillTriangle(7,43,25,23,29,43);
        pm.fillTriangle(57,43,39,23,35,43);
        pm.setColor(.12f,.20f,.27f,1); pm.fillRectangle(14,33,8,19); pm.fillRectangle(42,33,8,19);
        pm.setColor(.28f,.90f,.88f,1); pm.fillRectangle(15,49,6,5); pm.fillRectangle(43,49,6,5);
        pm.setColor(.82f,.88f,.86f,1); pm.fillTriangle(22,44,32,6,42,44);
        pm.fillRectangle(22,32,20,14);
        pm.setColor(.97f,.67f,.40f,1); pm.fillTriangle(29,19,32,6,35,19);
        pm.setColor(.16f,.28f,.35f,1); pm.fillTriangle(26,30,32,17,38,30);
        pm.setColor(.43f,.88f,.91f,1); pm.fillTriangle(28,28,32,20,34,28);
        pm.setColor(.4f,.52f,.56f,1); pm.fillRectangle(25,36,14,3);
        pm.setColor(.95f,.56f,.30f,1); pm.fillRectangle(8,41,7,3); pm.fillRectangle(49,41,7,3);
        return pm;
    }

    public static Pixmap criarPixmapPassageiro(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();

        int c = tamanho / 2;

        // Halo de sinalizador de resgate
        pm.setColor(1.0f, 0.85f, 0.20f, 0.28f);
        pm.fillCircle(c, c, tamanho / 2 - 6);

        // Mochila de suporte de vida
        pm.setColor(0.85f, 0.65f, 0.10f, 1.0f);
        pm.fillRectangle(c - 11, c - 2, 22, 16);

        // Traje espacial de alta visibilidade
        pm.setColor(1.0f, 0.92f, 0.35f, 1.0f);
        pm.fillRectangle(c - 8, c - 2, 16, 18);
        pm.fillRectangle(c - 7, c + 15, 5, 7);
        pm.fillRectangle(c + 2, c + 15, 5, 7);

        // Capacete do astronauta
        pm.setColor(0.98f, 0.98f, 0.98f, 1.0f);
        pm.fillCircle(c, c - 9, 10);

        // Visor dourado/azul refletivo
        pm.setColor(0.18f, 0.35f, 0.58f, 1.0f);
        pm.fillRectangle(c - 6, c - 12, 12, 6);
        pm.setColor(0.55f, 0.88f, 1.0f, 1.0f);
        pm.fillRectangle(c - 4, c - 11, 5, 3);
        return pm;
    }

    public static Pixmap criarPixmapPerigo(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();

        int c = tamanho / 2;

        // Aura de perigo/tempestade marciana
        pm.setColor(0.85f, 0.15f, 0.12f, 0.32f);
        pm.fillCircle(c, c, tamanho / 2 - 4);

        // Cratera/rocha pontiaguda com núcleo incandescente
        pm.setColor(0.45f, 0.14f, 0.12f, 1.0f);
        pm.fillCircle(c, c + 2, 18);

        pm.setColor(0.92f, 0.26f, 0.20f, 1.0f);
        pm.fillTriangle(c - 16, c + 10, c - 4, c - 16, c + 4, c + 10);
        pm.fillTriangle(c - 4, c + 12, c + 8, c - 14, c + 16, c + 12);
        pm.fillTriangle(c - 10, c + 6, c, c - 18, c + 10, c + 6);

        // Fissuras luminosas de alerta
        pm.setColor(1.0f, 0.72f, 0.22f, 1.0f);
        pm.fillTriangle(c - 5, c + 6, c, c - 8, c + 5, c + 6);
        return pm;
    }

    public Texture getTerreno() {
        return terreno;
    }

    public Texture getBaseResgate() {
        return baseResgate;
    }

    public Texture getNave() {
        return nave;
    }

    public Texture getPassageiro() {
        return passageiro;
    }

    public Texture getPerigo() {
        return perigo;
    }

    public boolean isDescartado() {
        return descartado;
    }

    @Override
    public void dispose() {
        descartado = true;
        if (terreno != null) {
            terreno.dispose();
            terreno = null;
        }
        if (baseResgate != null) {
            baseResgate.dispose();
            baseResgate = null;
        }
        if (nave != null) {
            nave.dispose();
            nave = null;
        }
        if (passageiro != null) {
            passageiro.dispose();
            passageiro = null;
        }
        if (perigo != null) {
            perigo.dispose();
            perigo = null;
        }
    }
}
