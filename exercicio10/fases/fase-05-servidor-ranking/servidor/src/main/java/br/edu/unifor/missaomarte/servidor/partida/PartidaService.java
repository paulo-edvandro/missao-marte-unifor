package br.edu.unifor.missaomarte.servidor.partida;

import br.edu.unifor.missaomarte.servidor.usuario.UsuarioRepository;
import br.edu.unifor.missaomarte.servidor.erro.ApiException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;

@Service
public class PartidaService {
    private final PartidaRepository partidas;
    private final UsuarioRepository usuarios;
    private final Clock relogio;
    public PartidaService(PartidaRepository partidas, UsuarioRepository usuarios, Clock relogio) {
        this.partidas = partidas; this.usuarios = usuarios; this.relogio = relogio;
    }
    @Transactional
    public PartidaResposta registrar(long usuarioId, NovaPartida entrada) {
        var usuario = usuarios.findById(usuarioId).orElseThrow(() ->
                new ApiException(HttpStatus.UNAUTHORIZED, "Usuario do token indisponivel."));
        return PartidaResposta.de(partidas.save(new Partida(usuario, entrada, relogio.instant())));
    }
    @Transactional(readOnly = true)
    public PaginaPartidas minhas(long usuarioId, int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 50)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Pagina deve ser >= 0 e tamanho entre 1 e 50.");
        return PaginaPartidas.de(partidas.findByUsuarioIdOrderByDataHoraDescIdDesc(
                usuarioId, PageRequest.of(pagina, tamanho)));
    }
}
