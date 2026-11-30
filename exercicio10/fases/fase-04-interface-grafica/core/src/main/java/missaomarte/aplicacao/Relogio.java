package missaomarte.aplicacao;

@FunctionalInterface
public interface Relogio {
    long agoraMillis();

    static Relogio sistema() {
        return System::currentTimeMillis;
    }
}
