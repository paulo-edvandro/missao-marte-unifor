package missaomarte.dominio;

public class Passageiro {
    private final String nome;
    private final TipoPassageiro tipo;
    private final int x;
    private final int y;
    private final int pontos;

    public Passageiro(String nome, int x, int y, int pontos) {
        this(nome, TipoPassageiro.ASTRONAUTA, x, y, pontos);
    }

    public Passageiro(String nome, TipoPassageiro tipo, int x, int y, int pontos) {
        this.nome = nome;
        this.tipo = tipo != null ? tipo : TipoPassageiro.ASTRONAUTA;
        this.x = x;
        this.y = y;
        this.pontos = pontos;
    }

    public String getNome() {
        return nome;
    }

    public TipoPassageiro getTipo() {
        return tipo;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getPontos() {
        return pontos;
    }
}
