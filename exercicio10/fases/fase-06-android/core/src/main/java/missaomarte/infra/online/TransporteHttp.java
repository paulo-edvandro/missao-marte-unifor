package missaomarte.infra.online;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface TransporteHttp {
    CompletableFuture<Resposta> executar(String metodo, String url, Map<String, String> cabecalhos, String corpo);
    record Resposta(int status, String corpo) {}
}
