package br.edu.unifor.missaomarte.servidor.usuario;

import br.edu.unifor.missaomarte.servidor.validacao.SenhaValida;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record Credenciais(
        @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{3,20}", message = "deve ter 3 a 20 letras ASCII, numeros, _ ou -")
        String nome,
        @SenhaValida String senha) {
    @Override public String toString() { return "Credenciais[conteudo omitido]"; }
}
