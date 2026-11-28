package br.edu.unifor.missaomarte.servidor.validacao;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

public class SenhaValidator implements ConstraintValidator<SenhaValida, String> {
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        return valor != null && !valor.isBlank()
                && valor.codePointCount(0, valor.length()) >= 8
                && valor.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
