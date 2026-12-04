package missaomarte.dominio;

public enum Dificuldade {
    FACIL(30),
    MEDIO(20),
    DIFICIL(15);

    private final int pontosIniciais;

    Dificuldade(int pontosIniciais) {
        this.pontosIniciais = pontosIniciais;
    }

    public int getPontosIniciais() {
        return pontosIniciais;
    }

    public boolean inimigosAtiram() {
        return this == DIFICIL;
    }

    public static Dificuldade deTexto(String texto) {
        for (Dificuldade d : values()) {
            if (d.name().toLowerCase().equals(texto)) {
                return d;
            }
        }
        return MEDIO;
    }
}
