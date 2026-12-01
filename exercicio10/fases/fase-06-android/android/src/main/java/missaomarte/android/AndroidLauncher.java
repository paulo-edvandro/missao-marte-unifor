package missaomarte.android;

import android.os.Bundle;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import java.io.File;
import missaomarte.aplicacao.online.ContaOnline;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.infra.online.ApiHttp;
import missaomarte.infra.online.TransporteGdx;
import missaomarte.ranking.RankingArquivo;

public class AndroidLauncher extends AndroidApplication {
    private static final String API_URL_PADRAO_ANDROID = "http://10.0.2.2:8080";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useAccelerometer = false;
        config.useCompass = false;

        String apiUrl = resolverUrlApi();
        File arquivoRanking = new File(getFilesDir(), "ranking-local.txt");

        MissaoMarteGame jogo = new MissaoMarteGame() {
            private ContaOnline contaAndroid;

            @Override
            public ContaOnline getConta() {
                if (contaAndroid == null) {
                    ApiHttp api = new ApiHttp(apiUrl, new TransporteGdx());
                    contaAndroid = new ContaOnline(
                            api,
                            tarefa -> Gdx.app.postRunnable(tarefa),
                            new RankingArquivo(arquivoRanking.toPath())
                    );
                }
                return contaAndroid;
            }

            @Override
            public void dispose() {
                if (contaAndroid != null) {
                    contaAndroid.sair();
                }
                super.dispose();
            }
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
