package br.edu.unifor.missaomarte.servidor.auth;

import br.edu.unifor.missaomarte.servidor.usuario.*;
import br.edu.unifor.missaomarte.servidor.erro.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.time.*;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final JwtEncoder emissor;
    private final Clock relogio;
    private final String hashFalso;
    public AuthService(UsuarioRepository usuarios, PasswordEncoder senhas, JwtEncoder emissor, Clock relogio) {
        this.usuarios = usuarios; this.senhas = senhas; this.emissor = emissor; this.relogio = relogio;
        this.hashFalso = senhas.encode("valor-ficticio-para-comparacao");
    }
    public LoginResposta entrar(Credenciais entrada) {
        var usuario = usuarios.findByNomeNormalizado(Usuario.normalizar(entrada.nome()));
        boolean senhaCorreta = senhas.matches(entrada.senha(),
                usuario.map(Usuario::getHashSenha).orElse(hashFalso));
        if (usuario.isEmpty() || !senhaCorreta)
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Usuario ou senha invalidos.");
        Instant agora = relogio.instant();
        Instant expira = agora.plus(Duration.ofHours(2));
        var claims = JwtClaimsSet.builder().issuer("missao-marte")
                .subject(usuario.get().getId().toString()).issuedAt(agora).expiresAt(expira).build();
        String token = emissor.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new LoginResposta(token, "Bearer", expira);
    }
}
