package br.edu.unifor.missaomarte.servidor.ranking;

import br.edu.unifor.missaomarte.servidor.partida.Partida;
import java.time.Instant;

public record RankingItem(Long usuarioId, String nome, int pontuacao, int duracaoSegundos, Instant dataHora) {
    public static RankingItem de(Partida p) {
        return new RankingItem(p.getUsuario().getId(), p.getUsuario().getNome(),
                p.getPontuacao(), p.getDuracaoSegundos(), p.getDataHora());
    }
}
