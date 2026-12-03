package missaomarte.infra.online;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import java.io.StringWriter;
import java.io.IOException;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import missaomarte.aplicacao.online.ServicoOnline;
import missaomarte.aplicacao.online.FalhaOnline;
import static missaomarte.aplicacao.online.FalhaOnline.Tipo.*;

public final class ApiHttp implements ServicoOnline {
    private final String base;
    private final TransporteHttp transporte;
    private final Clock relogio;
    public ApiHttp(String base, TransporteHttp transporte) { this(base, transporte, Clock.systemUTC()); }
    public ApiHttp(String base, TransporteHttp transporte, Clock relogio) {
        URI uri = URI.create(base);
        if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("Endereco da API invalido.");
        }
        this.base = base.replaceAll("/+$", ""); this.transporte = transporte; this.relogio = relogio;
    }
    public CompletableFuture<Void> cadastrar(String nome, String senha) {
        return chamar("POST", "/api/usuarios", null, json(Map.of("nome", nome, "senha", senha)), 201, j -> {
            inteiro(j, "id"); texto(j, "nome"); return null;
        });
    }
    public CompletableFuture<Sessao> entrar(String nome, String senha) {
        return chamar("POST", "/api/auth/login", null, json(Map.of("nome", nome, "senha", senha)), 200, j -> {
            if (!"Bearer".equals(texto(j, "tipo"))) throw invalida();
            Instant expira = Instant.parse(texto(j, "expiraEm"));
            if (!expira.isAfter(relogio.instant())) throw invalida();
            String token = texto(j, "token");
            if (token.chars().anyMatch(Character::isWhitespace)) throw invalida();
            return new Sessao(nome, token, expira);
        });
    }
    public CompletableFuture<Void> enviar(Sessao sessao, Resultado r) {
        return chamar("POST", "/api/partidas", sessao, json(Map.of("dificuldade", r.dificuldade(), "resultado", r.resultado(),
                "pontuacao", r.pontuacao(), "duracaoSegundos", r.duracaoSegundos(), "movimentos", r.movimentos())), 201, j -> {
            partida(j); return null;
        });
    }
    public CompletableFuture<Historico> historico(Sessao sessao, int pagina) {
        return chamar("GET", "/api/partidas/minhas?pagina=" + pagina + "&tamanho=10", sessao, null, 200, j -> {
            JsonValue itens = j.get("conteudo");
            if (itens == null || !itens.isArray() || itens.size > 10) throw invalida();
            List<String> linhas = new ArrayList<>();
            for (JsonValue item : itens) linhas.add(partida(item));
            int atual = Math.toIntExact(inteiro(j, "pagina")), total = Math.toIntExact(inteiro(j, "totalPaginas"));
            if (atual != pagina || total < 0 || inteiro(j, "totalElementos") < 0 || inteiro(j, "tamanho") != 10) throw invalida();
            return new Historico(linhas, atual, total);
        });
    }
    public CompletableFuture<List<String>> ranking(Sessao sessao) {
        return chamar("GET", "/api/ranking", sessao, null, 200, j -> {
            if (!j.isArray() || j.size > 10) throw invalida();
            List<String> linhas = new ArrayList<>();
            for (JsonValue item : j) {
                inteiro(item, "usuarioId"); Instant.parse(texto(item, "dataHora"));
                linhas.add(texto(item, "nome") + " | " + inteiro(item, "pontuacao") + " pts | " + inteiro(item, "duracaoSegundos") + " s");
            }
            return List.copyOf(linhas);
        });
    }
    private <T> CompletableFuture<T> chamar(String metodo, String rota, Sessao sessao, String corpo, int esperado, Function<JsonValue,T> ler) {
        Map<String,String> headers = new LinkedHashMap<>();
        headers.put("Accept", "application/json"); headers.put("Content-Type", "application/json; charset=UTF-8");
        if (sessao != null) {
            if (!sessao.expiraEm().isAfter(relogio.instant())) return CompletableFuture.failedFuture(new FalhaOnline(SESSAO, "Sessao expirada. Entre novamente."));
            headers.put("Authorization", "Bearer " + sessao.token());
        }
        return transporte.executar(metodo, base + rota, headers, corpo).handle((resposta, erro) -> {
            if (erro != null) throw new FalhaOnline(REDE, "Servidor indisponivel ou tempo esgotado.");
            int status = resposta.status();
            if (status < 100) throw new FalhaOnline(REDE, "Servidor indisponivel ou tempo esgotado.");
            if (status != esperado) {
                if (status == 401) throw new FalhaOnline(sessao == null ? CREDENCIAIS : SESSAO,
                        sessao == null ? "Nome ou senha incorretos." : "Sessao expirada. Entre novamente.");
                if (status == 400) throw new FalhaOnline(VALIDACAO, "Dados invalidos. Confira nome, senha ou resultado.");
                if (status == 409) throw new FalhaOnline(CONFLITO, "Nome ja cadastrado. Escolha outro ou entre.");
                throw new FalhaOnline(SERVIDOR, "Servico indisponivel (HTTP " + status + ").");
            }
            try {
                if (resposta.corpo() == null || resposta.corpo().length() > 100_000) throw invalida();
                return ler.apply(new JsonReader().parse(resposta.corpo()));
            } catch (RuntimeException e) { throw invalida(); }
        });
    }
    private static String partida(JsonValue j) {
        inteiro(j, "id"); inteiro(j, "movimentos");
        String dificuldade = texto(j, "dificuldade"), resultado = texto(j, "resultado");
        if (!List.of("FACIL", "MEDIO", "DIFICIL").contains(dificuldade) || !List.of("VITORIA", "DERROTA").contains(resultado)) throw invalida();
        String data = texto(j, "dataHora"); Instant.parse(data);
        return data + " | " + dificuldade + " " + resultado + " | " + inteiro(j, "pontuacao") + " pts | " + inteiro(j, "duracaoSegundos") + " s";
    }
    private static String texto(JsonValue j, String campo) {
        JsonValue v = j.get(campo);
        if (v == null || !v.isString() || v.asString().isBlank() || v.asString().length() > 4096) throw invalida();
        return v.asString();
    }
    private static long inteiro(JsonValue j, String campo) {
        JsonValue v = j.get(campo);
        if (v == null || !v.isLong()) throw invalida();
        return v.asLong();
    }
    private static FalhaOnline invalida() { return new FalhaOnline(RESPOSTA_INVALIDA, "Resposta invalida do servidor."); }
    private static String json(Map<String,?> campos) {
        StringWriter destino = new StringWriter();
        try (JsonWriter writer = new JsonWriter(destino)) {
            writer.object();
            for (var campo : campos.entrySet()) writer.set(campo.getKey(), campo.getValue());
            writer.pop();
        } catch (IOException e) { throw new IllegalStateException("Falha ao preparar pedido."); }
        return destino.toString();
    }
}
