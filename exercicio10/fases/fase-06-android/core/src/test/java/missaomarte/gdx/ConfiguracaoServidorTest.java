package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ConfiguracaoServidorTest {
    @Test void aceitaEnderecoLocalOuHttpsSemRecurso() {
        assertEquals("http://192.168.1.20:8080", ConfiguracaoServidor.validar(" http://192.168.1.20:8080/ "));
        assertEquals("https://api.exemplo.com", ConfiguracaoServidor.validar("https://api.exemplo.com"));
    }

    @Test void rejeitaCredenciaisCaminhosEEsquemasInseguros() {
        for (String endereco : new String[] {"", "localhost:8080", "ftp://servidor", "http://usuario:senha@servidor",
                "https://servidor/api", "https://servidor?token=abc", "http://servidor:0"}) {
            assertThrows(IllegalArgumentException.class, () -> ConfiguracaoServidor.validar(endereco), endereco);
        }
    }
}
