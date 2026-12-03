package missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import java.util.concurrent.atomic.AtomicInteger;
import missaomarte.dominio.Dificuldade;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuHangarTest {
    @Test void ajudaVoltaSemIniciarEConservaDificuldade() {
        AtomicInteger iniciadas=new AtomicInteger();
        TelaInicio tela=new TelaInicio(Dificuldade.MEDIO,d->iniciadas.incrementAndGet());
        tela.executarAcaoMenu(TelaInicio.AcaoMenu.DIFICULDADE_DIFICIL);
        tela.processarTecla(Keys.H);
        assertTrue(tela.isAjudaAberta());
        assertTrue(tela.getPainelToque().buscarBotao(TelaInicio.AcaoMenu.VOLTAR).isPresent());
        tela.processarTecla(Keys.ENTER);
        assertFalse(tela.isAjudaAberta());
        assertEquals(0,iniciadas.get());
        assertEquals(Dificuldade.DIFICIL,tela.getDificuldadeSelecionada());
        tela.processarTecla(Keys.ENTER);
        assertEquals(1,iniciadas.get());
    }

    @Test void voltarDoAndroidFechaAjudaAntesDeSair() {
        TelaInicio tela=new TelaInicio(Dificuldade.FACIL,d->{});
        tela.executarAcaoMenu(TelaInicio.AcaoMenu.COMO_JOGAR);
        tela.processarTecla(Keys.BACK);
        assertFalse(tela.isAjudaAberta());
        assertFalse(tela.isSaidaSolicitada());
    }

    @Test void controlesCabemSemSobreposicaoEmRetratoEPaisagem() {
        TelaInicio tela=new TelaInicio(Dificuldade.FACIL,d->{});
        for(int[] tamanho:new int[][]{{320,640},{800,600},{640,360},{1200,720}}) {
            tela.resize(tamanho[0],tamanho[1]);
            var botoes=tela.getPainelToque().getBotoes();
            for(var botao:botoes) {
                assertTrue(botao.getX()>=0 && botao.getY()>=0);
                assertTrue(botao.getX()+botao.getLargura()<=tamanho[0]);
                assertTrue(botao.getY()+botao.getAltura()<=tamanho[1]);
            }
            for(int i=0;i<botoes.size();i++) for(int j=i+1;j<botoes.size();j++) {
                var a=botoes.get(i); var b=botoes.get(j);
                assertFalse(a.getX()<b.getX()+b.getLargura() && a.getX()+a.getLargura()>b.getX()
                        && a.getY()<b.getY()+b.getAltura() && a.getY()+a.getAltura()>b.getY());
            }
        }
    }
}
