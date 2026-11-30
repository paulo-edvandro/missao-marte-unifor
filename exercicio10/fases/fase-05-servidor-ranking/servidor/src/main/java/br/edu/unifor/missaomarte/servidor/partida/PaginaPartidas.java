package br.edu.unifor.missaomarte.servidor.partida;

import java.util.List;
import org.springframework.data.domain.Page;

public record PaginaPartidas(List<PartidaResposta> conteudo, int pagina, int tamanho,
        long totalElementos, int totalPaginas) {
    public static PaginaPartidas de(Page<Partida> pagina) {
        return new PaginaPartidas(pagina.getContent().stream().map(PartidaResposta::de).toList(),
                pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(), pagina.getTotalPages());
    }
}
