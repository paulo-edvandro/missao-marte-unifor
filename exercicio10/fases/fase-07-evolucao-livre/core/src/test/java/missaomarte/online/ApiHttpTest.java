package missaomarte.online;

import com.badlogic.gdx.utils.JsonReader;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import missaomarte.aplicacao.online.*;
import missaomarte.infra.online.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ApiHttpTest {
    static final Instant AGORA = Instant.parse("2026-11-30T12:00:00Z");
    static final ServicoOnline.Sessao SESSAO = new ServicoOnline.Sessao("Paulo", "token-ficticio", AGORA.plusSeconds(100));
    static class Transporte implements TransporteHttp {
        String metodo, url, corpo;
        Map<String,String> headers;
        CompletableFuture<Resposta> resposta = new CompletableFuture<>();
        public CompletableFuture<Resposta> executar(String m,String u,Map<String,String> h,String c) {
            metodo=m;url=u;headers=h;corpo=c;return resposta;
        }
        void responder(int status,String corpo) { resposta.complete(new Resposta(status,corpo)); }
    }
    Transporte t = new Transporte();
    ApiHttp api = new ApiHttp("http://127.0.0.1:8080/", t, Clock.fixed(AGORA, ZoneOffset.UTC));
    @Test void cadastroEscapaJsonSemBloquear() {
        var futuro = api.cadastrar("nome\"\\", "senha\"\\\n123");
        assertFalse(futuro.isDone());
        var json = new JsonReader().parse(t.corpo);
        assertEquals("nome\"\\", json.getString("nome"));
        assertEquals("senha\"\\\n123", json.getString("senha"));
        assertEquals("POST", t.metodo); assertTrue(t.url.endsWith("/api/usuarios"));
        assertFalse(t.headers.containsKey("Authorization"));
        t.responder(201,"{\"id\":1,\"nome\":\"Paulo\"}"); futuro.join();
    }
    @Test void loginValidoMantemTokenForaDoToString() {
        var f=api.entrar("Paulo","senha-ficticia");
        t.responder(200,"{\"token\":\"segredo-ficticio\",\"tipo\":\"Bearer\",\"expiraEm\":\"2026-11-30T13:00:00Z\"}");
        assertEquals("segredo-ficticio",f.join().token());
        assertFalse(f.join().toString().contains("segredo-ficticio"));
    }
    @ParameterizedTest @ValueSource(strings={"{}","null","[]","<html>erro</html>","{\"token\":null}","{\"token\":\"x\",\"tipo\":\"Basic\",\"expiraEm\":\"2026-11-30T13:00:00Z\"}","{\"token\":\"x\",\"tipo\":\"Bearer\",\"expiraEm\":\"2020-01-01T00:00:00Z\"}"})
    void rejeitaLoginInvalido(String corpo) {
        var f=api.entrar("Paulo","senha-ficticia"); t.responder(200,corpo);
        assertEquals(FalhaOnline.Tipo.RESPOSTA_INVALIDA, falha(f).tipo());
    }
    @Test void envioUsaTokenENumerosSemCamposDeAutoridade() {
        var f=api.enviar(SESSAO,new ServicoOnline.Resultado("DIFICIL","DERROTA",-2,25,30));
        assertEquals("Bearer token-ficticio", t.headers.get("Authorization"));
        var j=new JsonReader().parse(t.corpo);
        assertEquals(-2,j.getInt("pontuacao")); assertFalse(j.has("usuario")); assertFalse(j.has("id"));
        t.responder(201,"{\"id\":1,\"dificuldade\":\"DIFICIL\",\"resultado\":\"DERROTA\",\"pontuacao\":-2,\"duracaoSegundos\":25,\"movimentos\":30,\"dataHora\":\"2026-11-30T12:00:00Z\"}"); f.join();
    }
    @Test void historicoVazioEPaginacao() {
        var f=api.historico(SESSAO,2); assertTrue(t.url.endsWith("?pagina=2&tamanho=10"));
        t.responder(200,"{\"conteudo\":[],\"pagina\":2,\"tamanho\":10,\"totalElementos\":0,\"totalPaginas\":0}");
        assertTrue(f.join().linhas().isEmpty()); assertEquals(2,f.join().pagina());
    }
    @Test void rankingVazioValido() { var f=api.ranking(SESSAO);t.responder(200,"[]");assertEquals(List.of(),f.join()); }
    @ParameterizedTest @ValueSource(strings={"{}","[{}]","[{\"usuarioId\":\"1\"}]","null"})
    void rankingInvalido(String corpo) { var f=api.ranking(SESSAO);t.responder(200,corpo);assertEquals(FalhaOnline.Tipo.RESPOSTA_INVALIDA,falha(f).tipo()); }
    @ParameterizedTest @ValueSource(ints={400,401,403,409,500,302})
    void errosNaoExibemCorpoRemoto(int status) {
        var f=api.ranking(SESSAO);t.responder(status,"senha=segredo token=segredo stacktrace");
        var erro=falha(f);assertFalse(erro.getMessage().contains("segredo"));
        if(status==401)assertEquals(FalhaOnline.Tipo.SESSAO,erro.tipo());
    }
    @Test void redeOuTimeoutTemMensagemSegura() {
        var f=api.ranking(SESSAO);t.resposta.completeExceptionally(new java.net.SocketTimeoutException("segredo"));
        assertEquals(FalhaOnline.Tipo.REDE,falha(f).tipo());assertFalse(falha(f).getMessage().contains("segredo"));
    }
    @Test void statusInexistenteDoBackendRepresentaFalhaDeRede() {
        var f=api.ranking(SESSAO);t.responder(-1,"");
        assertEquals(FalhaOnline.Tipo.REDE,falha(f).tipo());
    }
    @Test void tokenExpiradoNaoSaiPelaRede() {
        var f=api.ranking(new ServicoOnline.Sessao("P","x",AGORA));
        assertEquals(FalhaOnline.Tipo.SESSAO,falha(f).tipo());assertNull(t.url);
    }
    static FalhaOnline falha(CompletableFuture<?> f) { return (FalhaOnline)assertThrows(CompletionException.class,f::join).getCause(); }
}