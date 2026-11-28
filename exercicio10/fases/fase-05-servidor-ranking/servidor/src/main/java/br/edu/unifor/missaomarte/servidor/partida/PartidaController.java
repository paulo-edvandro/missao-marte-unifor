package br.edu.unifor.missaomarte.servidor.partida;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/partidas")
public class PartidaController {
    private final PartidaService service;
    public PartidaController(PartidaService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public PartidaResposta registrar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody NovaPartida entrada) {
        return service.registrar(Long.parseLong(jwt.getSubject()), entrada);
    }
    @GetMapping("/minhas")
    public PaginaPartidas minhas(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
        return service.minhas(Long.parseLong(jwt.getSubject()), pagina, tamanho);
    }
}
