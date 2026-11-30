package br.edu.unifor.missaomarte.servidor.auth;

import java.time.Instant;

public record LoginResposta(String token, String tipo, Instant expiraEm) {
    @Override public String toString() { return "LoginResposta[token omitido, tipo=" + tipo + "]"; }
}
