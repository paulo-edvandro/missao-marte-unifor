package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class AudioProceduralGdx implements ReprodutorAudio {
    private static final int TAXA_AMOSTRAGEM = 22050;

    private Sound somMovimento;
    private Sound somEmbarque;
    private Sound somResgate;
    private Sound somColisao;
    private Sound somDestruicao;
    private Sound somVitoria;
    private Sound somDerrota;
    private boolean descartado;

    public AudioProceduralGdx() {
        if (Gdx.audio != null) {
            carregarSons();
        }
    }

    public final void carregarSons() {
        if (Gdx.audio == null) {
            return;
        }
        if (somMovimento == null) {
            somMovimento = criarSomDeWav(gerarWavTons(new double[]{320.0}, new double[]{0.045}, 0.25));
        }
        if (somEmbarque == null) {
            somEmbarque = criarSomDeWav(gerarWavTons(new double[]{523.25, 659.25}, new double[]{0.07, 0.09}, 0.45));
        }
        if (somResgate == null) {
            somResgate = criarSomDeWav(gerarWavTons(new double[]{587.33, 783.99, 1046.50}, new double[]{0.07, 0.07, 0.11}, 0.50));
        }
        if (somColisao == null) {
            somColisao = criarSomDeWav(gerarWavColisao(0.18, 0.60));
        }
        if (somDestruicao == null) {
            somDestruicao = criarSomDeWav(gerarWavChinelada());
        }
        if (somVitoria == null) {
            somVitoria = criarSomDeWav(gerarWavTons(new double[]{523.25, 659.25, 783.99, 1046.50}, new double[]{0.08, 0.08, 0.08, 0.16}, 0.55));
        }
        if (somDerrota == null) {
            somDerrota = criarSomDeWav(gerarWavTons(new double[]{392.00, 311.13, 246.94}, new double[]{0.11, 0.11, 0.18}, 0.50));
        }
    }

    private Sound criarSomDeWav(byte[] wavBytes) {
        if (Gdx.audio == null) {
            return null;
        }
        Path temp = null;
        try {
            temp = Files.createTempFile("missaomarte-sfx-", ".wav");
            Files.write(temp, wavBytes);
            return Gdx.audio.newSound(new FileHandle(temp.toFile()));
        } catch (Exception e) {
            return null;
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                }
            }
        }
    }

    public static byte[] gerarWavTons(double[] frequenciasHz, double[] duracoesSeg, double volume) {
        int totalAmostras = 0;
        for (double d : duracoesSeg) {
            totalAmostras += (int) Math.round(d * TAXA_AMOSTRAGEM);
        }
        short[] pcm = new short[totalAmostras];
        int cursor = 0;
        for (int i = 0; i < frequenciasHz.length; i++) {
            int amostrasSegmento = (int) Math.round(duracoesSeg[i] * TAXA_AMOSTRAGEM);
            double freq = frequenciasHz[i];
            for (int n = 0; n < amostrasSegmento && cursor < totalAmostras; n++) {
                double t = (double) n / TAXA_AMOSTRAGEM;
                double envelope = 1.0 - ((double) n / Math.max(1, amostrasSegmento)) * 0.55;
                double onda = Math.sin(2.0 * Math.PI * freq * t);
                pcm[cursor++] = (short) Math.round(onda * envelope * volume * Short.MAX_VALUE);
            }
        }
        return empacotarWavPcm16Mono(pcm, TAXA_AMOSTRAGEM);
    }

    public static byte[] gerarWavColisao(double duracaoSeg, double volume) {
        int totalAmostras = (int) Math.round(duracaoSeg * TAXA_AMOSTRAGEM);
        short[] pcm = new short[totalAmostras];
        long semente = 0x5DEECE66DL;
        for (int n = 0; n < totalAmostras; n++) {
            double t = (double) n / TAXA_AMOSTRAGEM;
            double envelope = 1.0 - ((double) n / Math.max(1, totalAmostras));
            semente = (semente * 25214903917L + 11L) & ((1L << 48) - 1);
            double ruido = ((semente >>> 16) / (double) (1L << 31)) - 1.0;
            double grave = Math.sin(2.0 * Math.PI * (135.0 - 65.0 * (n / (double) totalAmostras)) * t);
            double amostra = (0.60 * grave + 0.40 * ruido) * envelope * volume;
            pcm[n] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(amostra * Short.MAX_VALUE)));
        }
        return empacotarWavPcm16Mono(pcm, TAXA_AMOSTRAGEM);
    }

    /** Batida curta de chinela: dois estalos de ruido e uma ressonancia grave. */
    public static byte[] gerarWavChinelada() {
        double duracaoSeg = 0.24;
        int totalAmostras = (int) Math.round(duracaoSeg * TAXA_AMOSTRAGEM);
        short[] pcm = new short[totalAmostras];
        long semente = 0x71A9C0DEL;
        double ruidoFiltrado = 0.0;
        for (int n = 0; n < totalAmostras; n++) {
            double t = (double) n / TAXA_AMOSTRAGEM;
            semente = (semente * 25214903917L + 11L) & ((1L << 48) - 1);
            double ruido = ((semente >>> 16) / (double) (1L << 31)) - 1.0;
            ruidoFiltrado += (ruido - ruidoFiltrado) * 0.12;
            double estalo = Math.exp(-Math.pow((t - 0.012) / 0.005, 2.0))
                    + 0.5 * Math.exp(-Math.pow((t - 0.043) / 0.008, 2.0));
            double corpo = t < 0.012 ? 0.0 : Math.exp(-(t - 0.012) * 22.0);
            double grave = Math.sin(2.0 * Math.PI * (175.0 - 70.0 * t / duracaoSeg) * t);
            double amostra = 0.85 * ruido * estalo
                    + 0.42 * ruidoFiltrado * corpo + 0.20 * grave * corpo;
            pcm[n] = (short) Math.round(Math.tanh(amostra * 1.8) * 0.96 * Short.MAX_VALUE);
        }
        return empacotarWavPcm16Mono(pcm, TAXA_AMOSTRAGEM);
    }

    private static byte[] empacotarWavPcm16Mono(short[] amostras, int sampleRate) {
        int tamanhoDados = amostras.length * 2;
        int tamanhoArquivoMenos8 = 36 + tamanhoDados;
        ByteArrayOutputStream out = new ByteArrayOutputStream(44 + tamanhoDados);
        escreverAscii(out, "RIFF");
        escreverIntLE(out, tamanhoArquivoMenos8);
        escreverAscii(out, "WAVE");
        escreverAscii(out, "fmt ");
        escreverIntLE(out, 16);
        escreverShortLE(out, (short) 1); // PCM
        escreverShortLE(out, (short) 1); // Mono
        escreverIntLE(out, sampleRate);
        escreverIntLE(out, sampleRate * 2);
        escreverShortLE(out, (short) 2);
        escreverShortLE(out, (short) 16);
        escreverAscii(out, "data");
        escreverIntLE(out, tamanhoDados);
        for (short amostra : amostras) {
            escreverShortLE(out, amostra);
        }
        return out.toByteArray();
    }

    private static void escreverAscii(ByteArrayOutputStream out, String texto) {
        for (int i = 0; i < texto.length(); i++) {
            out.write((byte) texto.charAt(i));
        }
    }

    private static void escreverIntLE(ByteArrayOutputStream out, int valor) {
        out.write(valor & 0xFF);
        out.write((valor >>> 8) & 0xFF);
        out.write((valor >>> 16) & 0xFF);
        out.write((valor >>> 24) & 0xFF);
    }

    private static void escreverShortLE(ByteArrayOutputStream out, short valor) {
        out.write(valor & 0xFF);
        out.write((valor >>> 8) & 0xFF);
    }

    @Override
    public void tocarMovimento() {
        if (somMovimento != null) {
            somMovimento.play(0.35f);
        }
    }

    @Override
    public void tocarEmbarque() {
        if (somEmbarque != null) {
            somEmbarque.play(0.60f);
        }
    }

    @Override
    public void tocarResgate() {
        if (somResgate != null) {
            somResgate.play(0.65f);
        }
    }

    @Override
    public void tocarColisao() {
        if (somColisao != null) {
            somColisao.play(0.75f);
        }
    }

    @Override
    public void tocarDestruicao() {
        if (somDestruicao != null) {
            somDestruicao.play(1.0f);
        }
    }

    @Override
    public void tocarVitoria() {
        if (somVitoria != null) {
            somVitoria.play(0.75f);
        }
    }

    @Override
    public void tocarDerrota() {
        if (somDerrota != null) {
            somDerrota.play(0.75f);
        }
    }

    public boolean isDescartado() {
        return descartado;
    }

    @Override
    public void dispose() {
        descartado = true;
        if (somMovimento != null) {
            somMovimento.dispose();
            somMovimento = null;
        }
        if (somEmbarque != null) {
            somEmbarque.dispose();
            somEmbarque = null;
        }
        if (somResgate != null) {
            somResgate.dispose();
            somResgate = null;
        }
        if (somColisao != null) {
            somColisao.dispose();
            somColisao = null;
        }
        if (somDestruicao != null) {
            somDestruicao.dispose();
            somDestruicao = null;
        }
        if (somVitoria != null) {
            somVitoria.dispose();
            somVitoria = null;
        }
        if (somDerrota != null) {
            somDerrota.dispose();
            somDerrota = null;
        }
    }
}
