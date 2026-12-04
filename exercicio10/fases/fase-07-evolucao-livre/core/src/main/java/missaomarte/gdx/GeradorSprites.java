package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import java.util.EnumMap;
import missaomarte.dominio.TipoPassageiro;

public class GeradorSprites implements Disposable {
    private static final int TAMANHO_SPRITE = 64;

    private Texture terreno;
    private Texture baseResgate;
    private Texture nave;
    private final EnumMap<TipoPassageiro, Texture> passageiros = new EnumMap<>(TipoPassageiro.class);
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
        for (TipoPassageiro tipo : TipoPassageiro.values()) {
            passageiros.computeIfAbsent(tipo, t -> criarTexturaEFechar(criarPixmapPassageiro(TAMANHO_SPRITE, t)));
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
                float onda = (float)(Math.sin(x*.018 + Math.sin(y*.009)*3)*.012
                        + Math.sin(x*.045+y*.018)*.008);
                float grao = ruido.nextFloat()*.022f;
                pm.setColor(.40f+onda+grao, .225f+onda+grao, .175f+onda+grao, 1);
                pm.drawPixel(x,y);
            }
        }
        for (int i=0; i<22; i++) {
            int x=ruido.nextInt(tamanho), y=ruido.nextInt(tamanho);
            int r=2+ruido.nextInt(3);
            pm.setColor(.465f,.275f,.205f,1); pm.fillCircle(x,y-1,r);
            pm.setColor(.335f,.185f,.155f,1); pm.fillCircle(x,y,r-1);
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
        return criarPixmapAstronauta(tamanho);
    }

    public static Pixmap criarPixmapPassageiro(int tamanho, TipoPassageiro tipo) {
        if (tipo == null) {
            return criarPixmapAstronauta(tamanho);
        }
        return switch (tipo) {
            case ASTRONAUTA -> criarPixmapAstronauta(tamanho);
            case ENGENHEIRO -> criarPixmapEngenheiro(tamanho);
            case PROFESSOR -> criarPixmapProfessor(tamanho);
        };
    }

    public static Pixmap criarPixmapAstronauta(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();

        int c = tamanho / 2;

        // Antena de comunicacao e mochila EVA
        pm.setColor(0.92f, 0.94f, 0.98f, 1.0f);
        pm.fillRectangle(c - 12, c - 19, 2, 16);
        pm.setColor(0.35f, 0.95f, 1.0f, 1.0f);
        pm.fillCircle(c - 11, c - 20, 2);

        pm.setColor(0.84f, 0.56f, 0.08f, 1.0f);
        pm.fillRectangle(c - 12, c - 2, 24, 17);

        // Traje espacial dourado/amarelo de alta visibilidade
        pm.setColor(1.0f, 0.85f, 0.28f, 1.0f);
        pm.fillRectangle(c - 8, c - 2, 16, 18);
        pm.fillRectangle(c - 13, c + 1, 5, 11);
        pm.fillRectangle(c + 8, c + 1, 5, 11);
        pm.fillRectangle(c - 7, c + 15, 5, 7);
        pm.fillRectangle(c + 2, c + 15, 5, 7);

        // Botas espaciais e painel peitoral de telemetria
        pm.setColor(0.92f, 0.94f, 0.96f, 1.0f);
        pm.fillRectangle(c - 8, c + 20, 6, 3);
        pm.fillRectangle(c + 2, c + 20, 6, 3);
        pm.setColor(0.24f, 0.28f, 0.36f, 1.0f);
        pm.fillRectangle(c - 5, c + 2, 10, 6);
        pm.setColor(0.35f, 0.92f, 1.0f, 1.0f);
        pm.fillRectangle(c - 3, c + 4, 3, 2);
        pm.setColor(1.0f, 0.48f, 0.22f, 1.0f);
        pm.fillRectangle(c + 1, c + 4, 2, 2);

        // Capacete bolha branco do astronauta
        pm.setColor(0.98f, 0.98f, 0.99f, 1.0f);
        pm.fillCircle(c, c - 10, 10);

        // Visor azul espelhado com brilho
        pm.setColor(0.14f, 0.34f, 0.62f, 1.0f);
        pm.fillRectangle(c - 7, c - 13, 14, 7);
        pm.setColor(0.58f, 0.92f, 1.0f, 1.0f);
        pm.fillRectangle(c - 5, c - 12, 5, 3);
        return pm;
    }

    public static Pixmap criarPixmapEngenheiro(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();

        int c = tamanho / 2;

        // Macacao tecnico azul-ciano / petroleo
        pm.setColor(0.10f, 0.52f, 0.72f, 1.0f);
        pm.fillRectangle(c - 9, c - 1, 18, 17);
        pm.fillRectangle(c - 14, c + 1, 5, 11);
        pm.fillRectangle(c + 9, c + 1, 5, 10);

        // Calca reforca em azul-aco e botas escuras
        pm.setColor(0.08f, 0.36f, 0.54f, 1.0f);
        pm.fillRectangle(c - 7, c + 15, 5, 8);
        pm.fillRectangle(c + 2, c + 15, 5, 8);
        pm.setColor(0.18f, 0.22f, 0.28f, 1.0f);
        pm.fillRectangle(c - 8, c + 21, 6, 3);
        pm.fillRectangle(c + 2, c + 21, 6, 3);

        // Colete utilitario com faixas e cinto tecnico de alta visibilidade
        pm.setColor(0.24f, 0.82f, 0.96f, 1.0f);
        pm.fillRectangle(c - 6, c - 1, 3, 10);
        pm.fillRectangle(c + 3, c - 1, 3, 10);
        pm.setColor(0.98f, 0.70f, 0.16f, 1.0f);
        pm.fillRectangle(c - 9, c + 9, 18, 4);
        pm.setColor(0.18f, 0.26f, 0.34f, 1.0f);
        pm.fillRectangle(c - 2, c + 9, 4, 4);

        // Rosto e oculos de protecao tecnicos
        pm.setColor(0.88f, 0.74f, 0.60f, 1.0f);
        pm.fillRectangle(c - 7, c - 11, 14, 10);
        pm.setColor(0.12f, 0.20f, 0.28f, 1.0f);
        pm.fillRectangle(c - 7, c - 9, 14, 5);
        pm.setColor(0.42f, 0.94f, 1.0f, 1.0f);
        pm.fillRectangle(c - 5, c - 8, 4, 3);
        pm.fillRectangle(c + 1, c - 8, 4, 3);

        // Capacete rigido de engenharia com aba larga e lanterna frontal
        pm.setColor(0.98f, 0.72f, 0.14f, 1.0f);
        pm.fillCircle(c, c - 13, 9);
        pm.fillRectangle(c - 13, c - 13, 26, 4);
        pm.setColor(0.16f, 0.66f, 0.88f, 1.0f);
        pm.fillRectangle(c - 9, c - 15, 18, 2);
        pm.setColor(0.85f, 1.0f, 1.0f, 1.0f);
        pm.fillRectangle(c - 3, c - 18, 6, 4);

        // Chave inglesa metalica erguida na mao direita (boca em U)
        pm.setColor(0.84f, 0.90f, 0.96f, 1.0f);
        pm.fillRectangle(c + 13, c - 11, 4, 19);
        pm.fillRectangle(c + 10, c - 13, 10, 3);
        pm.fillRectangle(c + 10, c - 17, 3, 5);
        pm.fillRectangle(c + 17, c - 17, 3, 5);
        return pm;
    }

    public static Pixmap criarPixmapProfessor(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();

        int c = tamanho / 2;

        // Jaleco cientifico branco-gelo comprido
        pm.setColor(0.93f, 0.94f, 0.99f, 1.0f);
        pm.fillRectangle(c - 9, c - 1, 18, 19);
        pm.fillRectangle(c - 13, c + 1, 4, 11);
        pm.fillRectangle(c + 9, c + 1, 4, 11);

        // Faixa/gravata e lapelas roxo-indigo academico
        pm.setColor(0.50f, 0.28f, 0.88f, 1.0f);
        pm.fillRectangle(c - 3, c - 1, 6, 16);
        pm.setColor(0.76f, 0.60f, 1.0f, 1.0f);
        pm.fillRectangle(c - 8, c + 14, 16, 2);

        // Calca e sapatos roxo-escuro
        pm.setColor(0.28f, 0.18f, 0.48f, 1.0f);
        pm.fillRectangle(c - 7, c + 18, 5, 5);
        pm.fillRectangle(c + 2, c + 18, 5, 5);

        // Rosto com oculos academicos de alto contraste
        pm.setColor(0.90f, 0.76f, 0.64f, 1.0f);
        pm.fillCircle(c, c - 7, 7);
        pm.setColor(0.16f, 0.10f, 0.30f, 1.0f);
        pm.fillRectangle(c - 7, c - 10, 6, 5);
        pm.fillRectangle(c + 1, c - 10, 6, 5);
        pm.fillRectangle(c - 1, c - 8, 2, 2);
        pm.setColor(0.84f, 0.78f, 1.0f, 1.0f);
        pm.fillRectangle(c - 6, c - 9, 4, 3);
        pm.fillRectangle(c + 2, c - 9, 4, 3);

        // Capelo academico roxo-indigo com pingente dourado
        pm.setColor(0.38f, 0.20f, 0.74f, 1.0f);
        pm.fillRectangle(c - 7, c - 16, 14, 4);
        pm.setColor(0.54f, 0.32f, 0.92f, 1.0f);
        pm.fillTriangle(c - 15, c - 17, c, c - 23, c + 15, c - 17);
        pm.fillTriangle(c - 15, c - 17, c, c - 12, c + 15, c - 17);
        pm.setColor(1.0f, 0.84f, 0.28f, 1.0f);
        pm.fillRectangle(c + 12, c - 16, 2, 7);
        pm.fillCircle(c + 13, c - 9, 2);

        // Prancheta / tablet luminoso na mao esquerda
        pm.setColor(0.26f, 0.18f, 0.50f, 1.0f);
        pm.fillRectangle(c - 19, c - 3, 10, 14);
        pm.setColor(0.76f, 0.64f, 1.0f, 1.0f);
        pm.fillRectangle(c - 17, c - 1, 6, 10);
        pm.setColor(0.98f, 0.98f, 1.0f, 1.0f);
        pm.fillRectangle(c - 16, c + 1, 4, 1);
        pm.fillRectangle(c - 16, c + 4, 4, 1);
        pm.fillRectangle(c - 16, c + 7, 3, 1);
        return pm;
    }

    public static Pixmap criarPixmapPerigo(int tamanho) {
        Pixmap pm = new Pixmap(tamanho, tamanho, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();

        int c = tamanho / 2;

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
        return getPassageiro(TipoPassageiro.ASTRONAUTA);
    }

    public Texture getPassageiro(TipoPassageiro tipo) {
        return passageiros.get(tipo != null ? tipo : TipoPassageiro.ASTRONAUTA);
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
        for (Texture tex : passageiros.values()) {
            if (tex != null) {
                tex.dispose();
            }
        }
        passageiros.clear();
        if (perigo != null) {
            perigo.dispose();
            perigo = null;
        }
    }
}
