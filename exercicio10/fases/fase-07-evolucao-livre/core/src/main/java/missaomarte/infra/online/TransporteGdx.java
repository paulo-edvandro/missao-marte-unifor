package missaomarte.infra.online;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import missaomarte.aplicacao.online.FalhaOnline;

public final class TransporteGdx implements TransporteHttp {
    public static final int TIMEOUT_MS = 60_000;

    @Override
    public CompletableFuture<Resposta> executar(String metodo, String url, Map<String, String> cabecalhos, String corpo) {
        CompletableFuture<Resposta> futuro = new CompletableFuture<>();
        Net.HttpRequest pedido = new Net.HttpRequest(metodo);
        pedido.setUrl(url);
        pedido.setTimeOut(TIMEOUT_MS);
        pedido.setFollowRedirects(false); // Não encaminhar credenciais para outro destino.
        cabecalhos.forEach(pedido::setHeader);
        if (corpo != null) pedido.setContent(corpo);
        try {
            Gdx.net.sendHttpRequest(pedido, new Net.HttpResponseListener() {
                public void handleHttpResponse(Net.HttpResponse resposta) {
                    try { futuro.complete(new Resposta(resposta.getStatus().getStatusCode(), resposta.getResultAsString())); }
                    catch (RuntimeException e) { falhar(); }
                }
                public void failed(Throwable erro) { falhar(); }
                public void cancelled() { falhar(); }
                private void falhar() {
                    futuro.completeExceptionally(new FalhaOnline(FalhaOnline.Tipo.REDE, "Servidor indisponivel ou tempo esgotado."));
                }
            });
        } catch (RuntimeException e) {
            futuro.completeExceptionally(new FalhaOnline(FalhaOnline.Tipo.REDE, "Nao foi possivel iniciar a conexao."));
        }
        return futuro;
    }
}
