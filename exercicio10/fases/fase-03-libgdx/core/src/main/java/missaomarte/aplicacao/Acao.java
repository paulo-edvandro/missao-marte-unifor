package missaomarte.aplicacao;

public enum Acao {
    CIMA(0, -1),
    BAIXO(0, 1),
    ESQUERDA(-1, 0),
    DIREITA(1, 0),
    EMBARCAR(0, 0),
    ABANDONAR(0, 0),
    INVALIDA(0, 0);

    private final int dx;
    private final int dy;

    Acao(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public static Acao deTexto(String texto) {
        if (texto == null || texto.isEmpty()) {
            return INVALIDA;
        }
        return switch (texto.charAt(0)) {
            case 'w' -> CIMA;
            case 's' -> BAIXO;
            case 'a' -> ESQUERDA;
            case 'd' -> DIREITA;
            case 'c' -> EMBARCAR;
            case 'q' -> ABANDONAR;
            default -> INVALIDA;
        };
    }
}
