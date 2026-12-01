package missaomarte.aplicacao.online;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Porta da aplicação: nenhum tipo de HTTP ou libGDX atravessa esta fronteira. */
public interface ServicoOnline {
    CompletableFuture<Void> cadastrar(String nome, String senha);
    CompletableFuture<Sessao> entrar(String nome, String senha);
    CompletableFuture<Void> enviar(Sessao sessao, Resultado resultado);
    CompletableFuture<Historico> historico(Sessao sessao, int pagina);
    CompletableFuture<List<String>> ranking(Sessao sessao);

    final class Sessao {
        private final String nome, token;
        private final Instant expiraEm;
        public Sessao(String nome, String token, Instant expiraEm) {
            this.nome = nome; this.token = token; this.expiraEm = expiraEm;
        }
        public String nome() { return nome; }
        public String token() { return token; }
        public Instant expiraEm() { return expiraEm; }
        @Override public String toString() { return "Sessao[token=oculto]"; }
    }
    record Resultado(String dificuldade, String resultado, int pontuacao, long duracaoSegundos, int movimentos) {}
    record Historico(List<String> linhas, int pagina, int totalPaginas) {
        public Historico { linhas = List.copyOf(linhas); }
    }
}
