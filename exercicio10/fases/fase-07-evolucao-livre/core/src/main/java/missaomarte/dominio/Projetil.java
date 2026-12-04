package missaomarte.dominio;

public class Projetil {
    private float x;
    private float y;
    private final float vx;
    private final float vy;

    public Projetil(float x, float y, float vx, float vy) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    public static Projetil mirando(Perigo origem, Nave alvo, float velocidade) {
        if (origem == null || alvo == null) {
            return null;
        }
        return mirando(origem.getX(), origem.getY(), alvo.getX(), alvo.getY(), velocidade);
    }

    public static Projetil mirando(float origemX, float origemY, float alvoX, float alvoY, float velocidade) {
        if (!Float.isFinite(velocidade) || velocidade <= 0f) {
            return null;
        }
        float dx = alvoX - origemX;
        float dy = alvoY - origemY;
        double distancia = Math.hypot(dx, dy);
        if (distancia < 1e-6) {
            return null;
        }
        float vx = (float) ((dx / distancia) * velocidade);
        float vy = (float) ((dy / distancia) * velocidade);
        return new Projetil(origemX, origemY, vx, vy);
    }

    public void avancar(float deltaSegundos) {
        if (!Float.isFinite(deltaSegundos) || deltaSegundos <= 0f) {
            return;
        }
        x += vx * deltaSegundos;
        y += vy * deltaSegundos;
    }

    public boolean foraDoMapa(int limite) {
        float borda = limite + 0.5f;
        return Math.abs(x) > borda || Math.abs(y) > borda;
    }

    public boolean atingiu(Nave nave, float raioColisao) {
        if (nave == null || !Float.isFinite(raioColisao) || raioColisao < 0f) {
            return false;
        }
        float dx = x - nave.getX();
        float dy = y - nave.getY();
        return (dx * dx + dy * dy) <= raioColisao * raioColisao;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getVx() {
        return vx;
    }

    public float getVy() {
        return vy;
    }
}
