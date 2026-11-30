package br.edu.unifor.missaomarte.servidor.config;

import br.edu.unifor.missaomarte.servidor.erro.ErrosApi;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.ObjectMapper;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.*;

@Configuration
public class SegurancaConfig {
    private static boolean idValido(String subject) {
        try { return subject.matches("[1-9][0-9]{0,18}") && Long.parseLong(subject) > 0; }
        catch (NumberFormatException erro) { return false; }
    }

    @Bean Clock relogio() { return Clock.systemUTC(); }
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(10); }

    @Bean
    SecretKey chave(@Value("${missaomarte.jwt.segredo:}") String segredo) {
        byte[] bytes;
        if (segredo.isEmpty()) {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            LoggerFactory.getLogger(SegurancaConfig.class).warn(
                    "JWT com chave temporaria: tokens deixam de valer ao reiniciar. Configure MISSAOMARTE_JWT_SEGREDO.");
        } else {
            bytes = segredo.getBytes(StandardCharsets.UTF_8);
            if (bytes.length < 32) throw new IllegalArgumentException("Segredo JWT exige pelo menos 32 bytes UTF-8.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
    @Bean JwtEncoder jwtEncoder(SecretKey chave) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chave));
    }
    @Bean JwtDecoder jwtDecoder(SecretKey chave, Clock relogio) {
        var decoder = NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();
        var tempo = new JwtTimestampValidator(Duration.ZERO);
        tempo.setClock(relogio);
        OAuth2TokenValidator<Jwt> campos = jwt -> {
            boolean valido = jwt.getExpiresAt() != null && jwt.getSubject() != null
                    && idValido(jwt.getSubject());
            return valido ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Token invalido.", null));
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(tempo,
                new JwtIssuerValidator("missao-marte"), campos));
        return decoder;
    }
    @Bean
    SecurityFilterChain api(HttpSecurity http, ObjectMapper json) throws Exception {
        org.springframework.security.web.AuthenticationEntryPoint entrada = (req, res, erro) -> {
            res.setStatus(401);
            res.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            json.writeValue(res.getOutputStream(), ErrosApi.problema(HttpStatus.UNAUTHORIZED,
                    "Autenticacao necessaria ou token invalido."));
        };
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(c -> c.disable())
                .authorizeHttpRequests(a -> a
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/usuarios", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/saude").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint(entrada).accessDeniedHandler((req, res, erro) -> {
                    res.setStatus(403);
                    res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                    json.writeValue(res.getOutputStream(), ErrosApi.problema(HttpStatus.FORBIDDEN, "Acesso negado."));
                }))
                .oauth2ResourceServer(o -> o.jwt(j -> {}).authenticationEntryPoint(entrada))
                .build();
    }
}
