package missaomarte.aplicacao.online;

/** Mensagens locais seguras: nunca inclui corpo remoto, senha ou token. */
public class FalhaOnline extends RuntimeException {
    public enum Tipo { REDE, RESPOSTA_INVALIDA, VALIDACAO, SESSAO, CREDENCIAIS, CONFLITO, SERVIDOR }
    private final Tipo tipo;
    public FalhaOnline(Tipo tipo, String mensagem) { super(mensagem); this.tipo = tipo; }
    public Tipo tipo() { return tipo; }
}
