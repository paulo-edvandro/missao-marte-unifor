package missaomarte.dominio;

public enum TipoPassageiro {
    ASTRONAUTA("Astronauta"),
    ENGENHEIRO("Engenheiro"),
    PROFESSOR("Professor");

    private final String rotulo;

    TipoPassageiro(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
