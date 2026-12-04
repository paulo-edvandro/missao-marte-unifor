package missaomarte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.utils.GdxNativesLoader;
import java.util.Random;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.TipoPassageiro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisualPerfisPassageiroTest {

    private static int contarPixelsDiferentes(Pixmap a, Pixmap b) {
        int diferentes = 0;
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (a.getPixel(x, y) != b.getPixel(x, y)) {
                    diferentes++;
                }
            }
        }
        return diferentes;
    }

    private static int contarPixelsVisiveis(Pixmap pm) {
        int visiveis = 0;
        for (int y = 0; y < pm.getHeight(); y++) {
            for (int x = 0; x < pm.getWidth(); x++) {
                if ((pm.getPixel(x, y) & 0xFF) > 0) {
                    visiveis++;
                }
            }
        }
        return visiveis;
    }

    @Test
    void visualMarteForneceCoresDistintasParaCadaPerfil() {
        Color astronauta = VisualMarte.corDoPassageiro(TipoPassageiro.ASTRONAUTA);
        Color engenheiro = VisualMarte.corDoPassageiro(TipoPassageiro.ENGENHEIRO);
        Color professor = VisualMarte.corDoPassageiro(TipoPassageiro.PROFESSOR);

        assertNotNull(astronauta);
        assertNotNull(engenheiro);
        assertNotNull(professor);
        assertNotEquals(astronauta, engenheiro);
        assertNotEquals(astronauta, professor);
        assertNotEquals(engenheiro, professor);
        assertEquals(astronauta, VisualMarte.corDoPassageiro(null));
    }

    @Test
    void geradorSpritesProduzPixmaps64DistintosParaCadaPerfilEDescartaEmHeadless() {
        GdxNativesLoader.load();

        Pixmap astronauta = GeradorSprites.criarPixmapPassageiro(64, TipoPassageiro.ASTRONAUTA);
        Pixmap engenheiro = GeradorSprites.criarPixmapPassageiro(64, TipoPassageiro.ENGENHEIRO);
        Pixmap professor = GeradorSprites.criarPixmapPassageiro(64, TipoPassageiro.PROFESSOR);
        try {
            assertEquals(64, astronauta.getWidth());
            assertEquals(64, astronauta.getHeight());
            assertEquals(64, engenheiro.getWidth());
            assertEquals(64, engenheiro.getHeight());
            assertEquals(64, professor.getWidth());
            assertEquals(64, professor.getHeight());

            assertTrue(contarPixelsVisiveis(astronauta) > 200);
            assertTrue(contarPixelsVisiveis(engenheiro) > 200);
            assertTrue(contarPixelsVisiveis(professor) > 200);

            assertTrue(contarPixelsDiferentes(astronauta, engenheiro) > 200);
            assertTrue(contarPixelsDiferentes(astronauta, professor) > 200);
            assertTrue(contarPixelsDiferentes(engenheiro, professor) > 200);
        } finally {
            astronauta.dispose();
            engenheiro.dispose();
            professor.dispose();
        }

        GeradorSprites gerador = new GeradorSprites();
        gerador.dispose();
        assertTrue(gerador.isDescartado());
    }

    @Test
    void objetivoAtualExibePerfilDoAlvoMantendoPalavrasChaveDeOrientacao() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Eng. Rosa", TipoPassageiro.ENGENHEIRO, 1, 0, 10));
        missao.adicionarPassageiro(new Passageiro("Prof. Silva", TipoPassageiro.PROFESSOR, 4, 0, 10));
        TelaPartida tela = new TelaPartida(
                new SessaoPartida(missao, Dificuldade.FACIL, new Random(0)),
                new AudioSilencioso());

        String busca = tela.objetivoAtual();
        assertTrue(busca.startsWith("Encontre"));
        assertTrue(busca.contains("Engenheiro"));
        assertTrue(busca.contains("1 passo(s)"));

        tela.encaminharAcao(Acao.DIREITA);
        String localizado = tela.objetivoAtual();
        assertTrue(localizado.contains("Engenheiro"));
        assertTrue(localizado.contains("EMBARCAR"));

        tela.encaminharAcao(Acao.EMBARCAR);
        String proximo = tela.objetivoAtual();
        assertTrue(proximo.startsWith("Encontre"));
        assertTrue(proximo.contains("Professor"));
        assertTrue(proximo.contains("3 passo(s)"));

        tela.dispose();
    }
}
