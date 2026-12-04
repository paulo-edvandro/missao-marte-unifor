package missaomarte.gdx;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import java.nio.file.Path;
import java.util.Random;
import java.util.function.Consumer;
import missaomarte.aplicacao.FabricaMissao;
import missaomarte.aplicacao.Relogio;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;

public class MissaoMarteGame extends Game {
    private static final int LIMITE_PADRAO = 5;

    private final FabricaMissao fabrica;
    private final Random sorteio;
    private final Relogio relogio;
    private ReprodutorAudio audio;
    private Dificuldade dificuldadeAtual = Dificuldade.MEDIO;
    private SessaoPartida sessaoAtual;
    private missaomarte.aplicacao.online.ContaOnline conta;
    private static final String PREFERENCIAS = "missao-marte-servidor";
    private static final String CHAVE_API = "endereco-api";

    protected String enderecoPadraoApi() {
        return System.getenv().getOrDefault("MISSAOMARTE_API_URL", "http://127.0.0.1:8080");
    }

    protected Path caminhoRanking() {
        return Path.of("ranking-local.txt");
    }

    public String enderecoApi() {
        String padrao = enderecoPadraoApi();
        return Gdx.app == null ? padrao : Gdx.app.getPreferences(PREFERENCIAS).getString(CHAVE_API, padrao);
    }

    public void configurarServidor(Consumer<String> avisar) {
        if (Gdx.input == null || Gdx.app == null) return;
        Gdx.input.getTextInput(new Input.TextInputListener() {
            @Override public void input(String texto) {
                Gdx.app.postRunnable(() -> {
                    try {
                        String novo = ConfiguracaoServidor.validar(texto);
                        if (!novo.equals(enderecoApi())) {
                            Gdx.app.getPreferences(PREFERENCIAS).putString(CHAVE_API, novo).flush();
                            if (conta != null) conta.sair();
                            conta = null;
                        }
                        abrirConta();
                    } catch (IllegalArgumentException e) {
                        avisar.accept(e.getMessage());
                    }
                });
            }
            @Override public void canceled() { }
        }, "Endereco do servidor", enderecoApi(), "https://seu-app.onrender.com ou http://IP:8080");
    }

    public missaomarte.aplicacao.online.ContaOnline getConta() {
        if (conta == null) {
            String base = enderecoApi();
            var api = new missaomarte.infra.online.ApiHttp(base, new missaomarte.infra.online.TransporteGdx());
            conta = new missaomarte.aplicacao.online.ContaOnline(api, tarefa -> Gdx.app.postRunnable(tarefa),
                    new missaomarte.ranking.RankingArquivo(caminhoRanking()));
        }
        return conta;
    }
    public void abrirConta() { trocarTela(new TelaConta(this)); }
    private int largura;
    private int altura;
    private boolean pausado;

    public MissaoMarteGame() {
        this(null, Relogio.sistema(), new Random(), new FabricaMissao());
    }

    public MissaoMarteGame(ReprodutorAudio audio) {
        this(audio, Relogio.sistema(), new Random(), new FabricaMissao());
    }

    public MissaoMarteGame(ReprodutorAudio audio, Relogio relogio) {
        this(audio, relogio, new Random(), new FabricaMissao());
    }

    public MissaoMarteGame(ReprodutorAudio audio, Relogio relogio, Random sorteio, FabricaMissao fabrica) {
        this.audio = audio;
        this.relogio = relogio != null ? relogio : Relogio.sistema();
        this.sorteio = sorteio != null ? sorteio : new Random();
        this.fabrica = fabrica != null ? fabrica : new FabricaMissao();
    }

    @Override
    public void create() {
        if (Gdx.graphics != null) {
            largura = Gdx.graphics.getWidth();
            altura = Gdx.graphics.getHeight();
        }
        configurarCapturaBotaoVoltar();
        if (audio == null) {
            audio = new AudioProceduralGdx();
        }
        abrirTelaInicio();
    }

    private void configurarCapturaBotaoVoltar() {
        if (Gdx.input != null) {
            Gdx.input.setCatchKey(Input.Keys.BACK, true);
        }
    }

    public ReprodutorAudio getAudio() {
        if (audio == null) {
            audio = new AudioProceduralGdx();
        }
        return audio;
    }

    public void abrirTelaInicio() {
        trocarTela(new TelaInicio(this));
    }

    public void iniciarNovaPartida() {
        iniciarNovaPartida(dificuldadeAtual);
    }

    public void iniciarNovaPartida(Dificuldade dificuldade) {
        if (dificuldade != null) {
            this.dificuldadeAtual = dificuldade;
        }
        Missao missao = fabrica.criar(LIMITE_PADRAO, sorteio);
        iniciarPartidaComMissao(missao, dificuldadeAtual);
    }

    public void iniciarPartidaComMissao(Missao missao, Dificuldade dificuldade) {
        if (dificuldade != null) {
            this.dificuldadeAtual = dificuldade;
        }
        sessaoAtual = new SessaoPartida(missao, dificuldadeAtual, sorteio, relogio);
        getConta().iniciar(sessaoAtual);
        trocarTela(new TelaPartida(this, sessaoAtual, getAudio()));
    }

    public void abrirTelaFimPartida(SessaoPartida sessaoEncerrada) {
        getConta().finalizar(sessaoEncerrada);
        trocarTela(new TelaFimPartida(this, sessaoEncerrada));
    }

    @Override
    public void setScreen(Screen screen) {
        if (this.screen != null) {
            this.screen.hide();
        }
        this.screen = screen;
        if (this.screen != null) {
            this.screen.show();
            if (Gdx.graphics != null) {
                this.screen.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            }
        }
    }

    public void trocarTela(Screen novaTela) {
        Screen anterior = getScreen();
        setScreen(novaTela);
        if (anterior != null && anterior != novaTela) {
            anterior.dispose();
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        largura = width;
        altura = height;
    }

    @Override
    public void pause() {
        pausado = true;
        super.pause();
    }

    @Override
    public void resume() {
        pausado = false;
        configurarCapturaBotaoVoltar();
        super.resume();
    }

    public boolean isPausado() {
        return pausado;
    }

    @Override
    public void dispose() {
        if (conta != null) conta.sair();
        Screen atual = getScreen();
        screen = null;
        if (atual != null) {
            atual.hide();
            atual.dispose();
        }
        if (audio != null) {
            audio.dispose();
            audio = null;
        }
    }

    public Dificuldade getDificuldadeAtual() {
        return dificuldadeAtual;
    }

    public SessaoPartida getSessaoAtual() {
        return sessaoAtual;
    }

    public int getLargura() {
        return largura;
    }

    public int getAltura() {
        return altura;
    }
}
