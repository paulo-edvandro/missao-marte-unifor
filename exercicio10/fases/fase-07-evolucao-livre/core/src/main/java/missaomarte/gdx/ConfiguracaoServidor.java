package missaomarte.gdx;

import java.net.URI;
import java.util.Locale;

/** Endereco base da API, sem credenciais ou caminhos de recurso. */
public final class ConfiguracaoServidor {
    private ConfiguracaoServidor() {}

    public static String validar(String endereco) {
        if (endereco == null) throw new IllegalArgumentException("Informe o endereco do servidor.");
        String valor = endereco.trim();
        try {
            URI uri = URI.create(valor);
            String esquema = uri.getScheme();
            if (!("http".equalsIgnoreCase(esquema) || "https".equalsIgnoreCase(esquema))
                    || uri.getHost() == null || uri.getHost().isBlank() || uri.getUserInfo() != null
                    || uri.getQuery() != null || uri.getFragment() != null
                    || (uri.getRawPath() != null && !uri.getRawPath().isEmpty() && !"/".equals(uri.getRawPath()))
                    || uri.getPort() == 0 || uri.getPort() > 65535) {
                throw new IllegalArgumentException("Use http:// ou https:// com host e porta opcional.");
            }
            String semBarraFinal = valor.endsWith("/") ? valor.substring(0, valor.length() - 1) : valor;
            return esquema.toLowerCase(Locale.ROOT) + semBarraFinal.substring(esquema.length());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Use http:// ou https:// com host e porta opcional.");
        }
    }
}
