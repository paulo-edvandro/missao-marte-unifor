package br.edu.unifor.missaomarte.servidor.partida;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface PartidaRepository extends JpaRepository<Partida, Long> {
    Page<Partida> findByUsuarioIdOrderByDataHoraDescIdDesc(Long usuarioId, Pageable pagina);

    // Nao existe outra vitoria elegivel melhor do mesmo jogador.
    // A ordem abaixo repete os criterios da subconsulta para ordenar os jogadores.
    @Query("""
            select p from Partida p join fetch p.usuario
            where p.resultado = :vitoria and p.pontuacao > 0
            and not exists (
                select q.id from Partida q where q.usuario = p.usuario
                and q.resultado = :vitoria and q.pontuacao > 0
                and (q.pontuacao > p.pontuacao
                    or (q.pontuacao = p.pontuacao and q.duracaoSegundos < p.duracaoSegundos)
                    or (q.pontuacao = p.pontuacao and q.duracaoSegundos = p.duracaoSegundos
                        and q.dataHora < p.dataHora)
                    or (q.pontuacao = p.pontuacao and q.duracaoSegundos = p.duracaoSegundos
                        and q.dataHora = p.dataHora and q.id < p.id))
            )
            order by p.pontuacao desc, p.duracaoSegundos asc, p.dataHora asc, p.id asc
            """)
    List<Partida> melhoresVitorias(Resultado vitoria, Pageable limite);
}
