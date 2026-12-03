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
            terreno = criarTexturaEFechar(criarPixmapTerreno(TAMANHO_SPRITE));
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
        // Fundo em tons de ferrugem e areia marciana
        pm.setColor(0.36f, 0.16f, 0.11f, 1.0f);
        pm.fill();

        // Faixas sutis de dunas marcianas
        pm.setColor(0.42f, 0.19f, 0.13f, 1.0f);
        pm.fillRectangle(2, tamanho / 4, tamanho - 4, tamanho / 5);
        pm.fillRectangle(2, (tamanho * 3) / 5, tamanho - 4, tamanho / 6);

        // Grãos de areia / pequenas pedras
        pm.setColor(0.48f, 0.24f, 0.16f, 1.0f);
        pm.fillCircle(tamanho / 4, tamanho / 3, 3);
        pm.fillCircle((tamanho * 3) / 4, (tamanho * 2) / 3, 2);
        pm.setColor(0.28f, 0.12f, 0.08f, 1.0f);
        pm.fillCircle((tamanho * 2) / 3, tamanho / 4, 2);
        pm.fillCircle(tamanho / 3, (tamanho * 3) / 4, 3);

        // Borda sutil da célula
        pm.setColor(0.50f, 0.25f, 0.17f, 0.85f);
        pm.drawRectangle(0, 0, tamanho, tamanho);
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

        // Chama do propulsor na base
        pm.setColor(1.0f, 0.55f, 0.10f, 0.95f);
        pm.fillTriangle(c - 7, tamanho - 14, c + 7, tamanho - 14, c, tamanho - 3);
        pm.setColor(1.0f, 0.90f, 0.30f, 1.0f);
        pm.fillTriangle(c - 4, tamanho - 14, c + 4, tamanho - 14, c, tamanho - 6);

        // Aletas laterais do foguete
        pm.setColor(0.15f, 0.52f, 0.82f, 1.0f);
        pm.fillTriangle(c - 10, tamanho - 28, c - 20, tamanho - 12, c - 8, tamanho - 14);
        pm.fillTriangle(c + 10, tamanho - 28, c + 20, tamanho - 12, c + 8, tamanho - 14);

        // Corpo principal e nariz do foguete/módulo
        pm.setColor(0.88f, 0.95f, 1.0f, 1.0f);
        pm.fillRectangle(c - 10, 20, 20, tamanho - 34);
        pm.fillTriangle(c - 10, 20, c + 10, 20, c, 6);

        // Detalhe colorido na ponta e base
        pm.setColor(0.20f, 0.75f, 0.98f, 1.0f);
        pm.fillTriangle(c - 6, 16, c + 6, 16, c, 6);
        pm.fillRectangle(c - 10, tamanho - 18, 20, 4);

        // Visor da cabine iluminado
        pm.setColor(0.10f, 0.25f, 0.45f, 1.0f);
        pm.fillCircle(c, 27, 6);
        pm.setColor(0.45f, 0.90f, 1.0f, 1.0f);
        pm.fillCircle(c, 27, 4);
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
