package br.edu.unifor.missaomarte.servidor.usuario;

import br.edu.unifor.missaomarte.servidor.erro.ApiException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final Clock relogio;
    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder senhas, Clock relogio) {
        this.usuarios = usuarios; this.senhas = senhas; this.relogio = relogio;
    }
    @Transactional
    public UsuarioResposta cadastrar(Credenciais entrada) {
        try {
            // O flush faz a constraint atuar aqui, inclusive em cadastros simultaneos.
            return UsuarioResposta.de(usuarios.saveAndFlush(new Usuario(
                    entrada.nome(), senhas.encode(entrada.senha()), relogio.instant())));
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "Nome ja cadastrado.");
        }
    }
}
