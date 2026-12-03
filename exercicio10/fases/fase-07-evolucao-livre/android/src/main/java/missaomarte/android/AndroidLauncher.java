package missaomarte.android;

import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import java.nio.file.Path;
import missaomarte.gdx.MissaoMarteGame;

public class AndroidLauncher extends AndroidApplication {
    private static final String API_URL_PADRAO_ANDROID = "http://10.0.2.2:8080";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useAccelerometer = false;
        config.useCompass = false;

        MissaoMarteGame jogo = new MissaoMarteGame() {
            @Override protected String enderecoPadraoApi() { return resolverUrlApi(); }
            @Override protected Path caminhoRanking() { return getFilesDir().toPath().resolve("ranking-local.txt"); }
        };

        initialize(jogo, config);
    }

    private String resolverUrlApi() {
        String extra = getIntent() != null ? getIntent().getStringExtra("MISSAOMARTE_API_URL") : null;
        if (extra != null && !extra.isBlank()) {
            return extra.trim();
        }
        String env = System.getenv("MISSAOMARTE_API_URL");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return API_URL_PADRAO_ANDROID;
    }
}
