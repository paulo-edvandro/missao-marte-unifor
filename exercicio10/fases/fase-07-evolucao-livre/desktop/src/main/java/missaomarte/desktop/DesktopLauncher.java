package missaomarte.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import missaomarte.gdx.MissaoMarteGame;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Missao Marte - Expedicao 2D");
        config.setWindowedMode(1200, 800);
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new MissaoMarteGame(), config);
    }
}
