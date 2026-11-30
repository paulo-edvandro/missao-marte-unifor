package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import java.util.Random;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TelaPartidaTest {

    @Test
    void encaminhaAcaoDiretamenteParaSessao() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 20, new Random(1));
        TelaPartida tela = new TelaPartida(sessao);

        tela.encaminharAcao(Acao.DIREITA);
        tela.encaminharAcao(Acao.EMBARCAR);

        assertSame(sessao, tela.getSessao());
        assertEquals(29, sessao.getPontos());
        assertEquals(1, sessao.getMissao().getABordo());
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
    }

    @Test
    void controleTecladoDaTelaRepassaTeclasParaSessao() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 20, new Random(1));
        TelaPartida tela = new TelaPartida(sessao);

        tela.getControleTeclado().keyDown(Keys.D);
        tela.getControleTeclado().keyDown(Keys.C);

        assertEquals(29, sessao.getPontos());
        assertEquals(1, sessao.getMissao().getABordo());
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
    }
}

