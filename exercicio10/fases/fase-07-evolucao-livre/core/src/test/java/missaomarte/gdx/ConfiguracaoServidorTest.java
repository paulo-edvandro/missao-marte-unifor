package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.CompletableFuture;
import missaomarte.infra.online.ApiHttp;
import missaomarte.infra.online.TransporteHttp;
import org.junit.jupiter.api.Test;

class ConfiguracaoServidorTest {
    @Test void aceitaEnderecoLocalOuHttpsSemRecurso() {
        assertEquals("http://192.168.1.20:8080", ConfiguracaoServidor.validar(" http://192.168.1.20:8080/ "));
        assertEquals("https://api.exemplo.com", ConfiguracaoServidor.validar("https://api.exemplo.com"));
    }

    @Test void normalizaEsquemaParaMinusculoCompativelComApiHttp() {
        String render = ConfiguracaoServidor.validar("  HTTPS://meu-app.onrender.com/  ");
        assertEquals("https://meu-app.onrender.com", render);
        assertEquals("http://192.168.1.20:8080", ConfiguracaoServidor.validar("Http://192.168.1.20:8080/"));

        TransporteHttp stub = (m, u, c, corpo) -> CompletableFuture.completedFuture(new TransporteHttp.Resposta(200, "{}"));
        assertDoesNotThrow(() -> new ApiHttp(render, stub));
    }

    @Test void rejeitaCredenciaisCaminhosEEsquemasInseguros() {
        for (String endereco : new String[] {"", "localhost:8080", "ftp://servidor", "http://usuario:senha@servidor",
                "https://servidor/api", "https://servidor?token=abc", "http://servidor:0"}) {
            assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.validar(endereco), endereco);
        }
    }
}
