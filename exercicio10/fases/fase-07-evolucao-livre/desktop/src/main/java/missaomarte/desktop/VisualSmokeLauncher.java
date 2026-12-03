package missaomarte.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import missaomarte.aplicacao.Acao;
import missaomarte.dominio.Dificuldade;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.TelaPartida;

/** Captura o framebuffer do proprio jogo, sem fotografar outras janelas do usuario. */
public final class VisualSmokeLauncher {
    public static void main(String[] args) {
        if (args.length != 1) throw new IllegalArgumentException("Informe a pasta de capturas.");
        String pasta = args[0];
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Missao Marte - Verificacao visual");
        config.setWindowedMode(1200, 720);
        config.setForegroundFPS(30);
        config.setIdleFPS(30);
        new Lwjgl3Application(new MissaoMarteGame() {
            private int quadro;
            private void capturar(String nome) {
                Pixmap pm = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
                try { PixmapIO.writePNG(Gdx.files.absolute(pasta+"/"+nome+".png"), pm, -1, true); }
                finally { pm.dispose(); }
            }
            @Override public void render() {
                super.render();
                quadro++;
                switch (quadro) {
                    case 30 -> { capturar("01-menu-desktop"); iniciarNovaPartida(Dificuldade.FACIL); }
                    case 60 -> { capturar("02-partida-desktop"); ((TelaPartida)getScreen()).encaminharAcao(Acao.DIREITA); }
                    case 80 -> ((TelaPartida)getScreen()).pausar();
                    case 90 -> { capturar("03-pausa"); ((TelaPartida)getScreen()).retomar(); }
                    case 100 -> Gdx.graphics.setWindowedMode(320,640);
                    case 110 -> ((TelaPartida)getScreen()).pausar();
                    case 115 -> capturar("08-pausa-retrato");
                    case 120 -> ((TelaPartida)getScreen()).retomar();
                    case 125 -> { capturar("04-partida-retrato"); ((TelaPartida)getScreen()).encaminharAcao(Acao.ABANDONAR); }
                    case 145 -> { capturar("05-resultado-retrato"); abrirTelaInicio(); }
                    case 165 -> { capturar("06-menu-retrato"); abrirConta(); }
                    case 185 -> { capturar("07-conta-retrato"); abrirTelaInicio();
                        ((missaomarte.gdx.TelaInicio)getScreen()).executarAcaoMenu(missaomarte.gdx.TelaInicio.AcaoMenu.COMO_JOGAR); }
                    case 205 -> { capturar("09-ajuda-retrato"); Gdx.graphics.setWindowedMode(640,360); }
                    case 225 -> { capturar("10-ajuda-paisagem"); abrirTelaInicio(); }
                    case 245 -> { capturar("11-menu-paisagem"); Gdx.app.exit(); }
                    default -> { }
                }
            }
        }, config);
    }
}
