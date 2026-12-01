package missaomarte.ranking;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RankingArquivoTest {

    @TempDir
    Path pasta;

    @Test
    void guardaOMelhorPrimeiro() {
        RankingArquivo ranking = new RankingArquivo(pasta.resolve("ranking.txt"));

        ranking.salvar(new RegistroRanking("Lucas", 50));
        ranking.salvar(new RegistroRanking("Ana", 90));

        List<RegistroRanking> melhores = ranking.melhores(5);
        assertEquals("Ana", melhores.get(0).nome());
        assertEquals(90, melhores.get(0).pontos());
    }

    @Test
    void respeitaOLimite() {
        RankingArquivo ranking = new RankingArquivo(pasta.resolve("ranking.txt"));
        ranking.salvar(new RegistroRanking("Lucas", 50));
        ranking.salvar(new RegistroRanking("Ana", 90));

        assertEquals(1, ranking.melhores(1).size());
    }

    @Test
    void apagarDeixaVazio() {
        RankingArquivo ranking = new RankingArquivo(pasta.resolve("ranking.txt"));
        ranking.salvar(new RegistroRanking("Lucas", 50));

        ranking.limpar();

        assertTrue(ranking.melhores(5).isEmpty());
    }
}
