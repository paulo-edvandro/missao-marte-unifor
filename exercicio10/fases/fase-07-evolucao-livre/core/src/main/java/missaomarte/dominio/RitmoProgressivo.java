package missaomarte.dominio;

public class RitmoProgressivo implements RitmoDosPerigos {
    public static final int TURNOS_POR_NIVEL = 8;
    public static final int MAXIMO_DE_PASSOS = 3;

    @Override
    public int passos(int turno) {
        int nivel = 1 + Math.max(0, turno) / TURNOS_POR_NIVEL;
        return Math.min(MAXIMO_DE_PASSOS, nivel);
    }
}
