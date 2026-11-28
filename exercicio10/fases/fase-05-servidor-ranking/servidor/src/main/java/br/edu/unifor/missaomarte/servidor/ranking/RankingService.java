package br.edu.unifor.missaomarte.servidor.ranking;

import br.edu.unifor.missaomarte.servidor.partida.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RankingService {
    private final PartidaRepository partidas;
    public RankingService(PartidaRepository partidas) { this.partidas = partidas; }
    @Transactional(readOnly = true)
    public List<RankingItem> top10() {
        return partidas.melhoresVitorias(Resultado.VITORIA, PageRequest.of(0, 10))
                .stream().map(RankingItem::de).toList();
    }
}
