package missaomarte.dominio;

import java.util.Random;

public class Perigo {
    private int x;
    private int y;

    public Perigo(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void mover(Random sorteio, int limite) {
        x = Math.max(-limite, Math.min(limite, x + sorteio.nextInt(3) - 1));
        y = Math.max(-limite, Math.min(limite, y + sorteio.nextInt(3) - 1));
    }

    public boolean estaEm(int outraX, int outraY) {
        return x == outraX && y == outraY;
    }
}
