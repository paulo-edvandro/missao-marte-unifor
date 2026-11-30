package missaomarte.dominio;

public class Nave {
    private int x;
    private int y;
    private int vidas = 3;
    private final int capacidade;

    public Nave(int capacidade) {
        this.capacidade = capacidade;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getVidas() {
        return vidas;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public void mover(int dx, int dy, int limite) {
        x = Math.max(-limite, Math.min(limite, x + dx));
        y = Math.max(-limite, Math.min(limite, y + dy));
    }

    public boolean naBase() {
        return x == 0 && y == 0;
    }

    public void perderVida() {
        vidas--;
    }
}
