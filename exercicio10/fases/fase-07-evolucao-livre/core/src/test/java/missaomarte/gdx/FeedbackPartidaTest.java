package missaomarte.gdx;

import java.util.List;
import java.util.Random;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.gdx.FeedbackPartida.TipoEfeitoVisual;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeedbackPartidaTest {

    private static final Random SORTEIO_PARADO = new Random(0) {
        @Override
        public int nextInt(int bound) {
            return 1; // dx = 0, dy = 0 em Perigo.mover (nextInt(3) - 1 == 0)
        }
    };

    @Test
    void embarqueResgateEVitoriaAcionamEfeitosVisuaisEAudiosAPartirDoDominio() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 20, SORTEIO_PARADO);
        AudioSilencioso audio = new AudioSilencioso();
        TelaPartida tela = new TelaPartida(sessao, audio);

        // 1. Movimento para (1,0)
        tela.encaminharAcao(Acao.DIREITA);
        assertEquals(1, audio.getMovimentos());
        assertEquals(TipoEfeitoVisual.NENHUM, tela.getFeedback().getEfeitoAtual());

        // 2. Embarque do passageiro em (1,0)
        tela.encaminharAcao(Acao.EMBARCAR);
        assertEquals(1, audio.getEmbarques());
        assertEquals(TipoEfeitoVisual.EMBARQUE, tela.getFeedback().getEfeitoAtual());
        assertTrue(tela.getFeedback().getIntensidadeEfeito() > 0f);

        // 3. Retorno à base (0,0) -> entrega do único passageiro e vitória
        tela.encaminharAcao(Acao.ESQUERDA);
        assertEquals(Situacao.VITORIA, sessao.getSituacao());
        assertEquals(1, audio.getResgates());
        assertEquals(1, audio.getVitorias());
        assertEquals(TipoEfeitoVisual.RESGATE, tela.getFeedback().getEfeitoAtual());
        assertEquals(List.of("MOVIMENTO", "EMBARQUE", "RESGATE", "VITORIA"), audio.getEventos());

        // 4. Expiração do efeito visual com delta
        tela.getFeedback().atualizar(1.0f);
        assertFalse(tela.getFeedback().temEfeitoAtivo());
        assertEquals(TipoEfeitoVisual.NENHUM, tela.getFeedback().getEfeitoAtual());
    }

    @Test
    void colisaoEDerrotaAcionamTremorFlashEAudiosReativosAoDominio() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 2, 2, 10));
        missao.adicionarPerigo(new Perigo(1, 0));
        SessaoPartida sessao = new SessaoPartida(missao, 20, SORTEIO_PARADO);
        AudioSilencioso audio = new AudioSilencioso();
        TelaPartida tela = new TelaPartida(sessao, audio);

        // 1ª colisão em (1,0)
        tela.encaminharAcao(Acao.DIREITA);
        assertEquals(2, sessao.getMissao().getNave().getVidas());
        assertEquals(1, audio.getColisoes());
        assertEquals(TipoEfeitoVisual.COLISAO, tela.getFeedback().getEfeitoAtual());
        assertNotEquals(0f, tela.getFeedback().getDeslocamentoTremorX());

        // Sai e colide mais 2 vezes até perder todas as vidas
        tela.encaminharAcao(Acao.ESQUERDA);
        tela.encaminharAcao(Acao.DIREITA); // 2ª colisão (1 vida restante)
        tela.encaminharAcao(Acao.ESQUERDA);
        tela.encaminharAcao(Acao.DIREITA); // 3ª colisão (0 vidas -> DERROTA)

        assertEquals(Situacao.DERROTA, sessao.getSituacao());
        assertEquals(2, audio.getColisoes());
        assertEquals(1, audio.getDestruicoes());
        assertEquals(0, audio.getDerrotas());

        tela.dispose();
        assertTrue(audio.isDescartado());
    }

    @Test
    void derrotaPorPontosMantemSomDeDerrotaSemChinelada() {
        Missao missao = new Missao(new Nave(2), 3);
        missao.adicionarPassageiro(new Passageiro("Ana", 2, 2, 10));
        SessaoPartida sessao = new SessaoPartida(missao, 1, SORTEIO_PARADO);
        AudioSilencioso audio = new AudioSilencioso();
        TelaPartida tela = new TelaPartida(sessao, audio);

        tela.encaminharAcao(Acao.DIREITA);

        assertEquals(Situacao.DERROTA, sessao.getSituacao());
        assertEquals(0, audio.getDestruicoes());
        assertEquals(1, audio.getDerrotas());
    }

    @Test
    void sintetizadorWavGeraCabecalhoRiffValidoEDescartaSemGdxAudio() {
        byte[] wav = AudioProceduralGdx.gerarWavTons(new double[]{440.0}, new double[]{0.05}, 0.5);
        assertTrue(wav.length > 44);
        assertEquals('R', (char) wav[0]);
        assertEquals('I', (char) wav[1]);
        assertEquals('F', (char) wav[2]);
        assertEquals('F', (char) wav[3]);

        byte[] chinelada = AudioProceduralGdx.gerarWavChinelada();
        assertEquals('R', (char) chinelada[0]);
        assertEquals('I', (char) chinelada[1]);
        assertEquals('F', (char) chinelada[2]);
        assertEquals('F', (char) chinelada[3]);
        int pico = 0;
        for (int i = 44; i < chinelada.length; i += 2) {
            int amostra = (chinelada[i] & 0xFF) | (chinelada[i + 1] << 8);
            pico = Math.max(pico, Math.abs((short) amostra));
        }
        assertTrue(pico > 20_000);

        AudioProceduralGdx audioProcedural = new AudioProceduralGdx();
        audioProcedural.tocarMovimento();
        audioProcedural.tocarColisao();
        audioProcedural.tocarDestruicao();
        audioProcedural.dispose();
        assertTrue(audioProcedural.isDescartado());
    }
}
