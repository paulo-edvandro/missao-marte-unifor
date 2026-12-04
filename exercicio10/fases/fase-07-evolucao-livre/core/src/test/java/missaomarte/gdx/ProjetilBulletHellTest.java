package missaomarte.gdx;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.dominio.Projetil;
import missaomarte.gdx.FeedbackPartida.TipoEfeitoVisual;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjetilBulletHellTest {

    private static final Random SORTEIO_PARADO = new Random(0) {
        @Override
        public int nextInt(int bound) {
            return 1; // dx = 0, dy = 0
        }
    };

    @Test
    void facilEMedioNaoDisparamProjeteis() {
        assertFalse(Dificuldade.FACIL.inimigosAtiram());
        assertFalse(Dificuldade.MEDIO.inimigosAtiram());
        assertTrue(Dificuldade.DIFICIL.inimigosAtiram());

        for (Dificuldade dificuldade : new Dificuldade[]{Dificuldade.FACIL, Dificuldade.MEDIO}) {
            Missao missao = new Missao(new Nave(2), 5);
            missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
            missao.adicionarPerigo(new Perigo(-3, 0));
            SessaoPartida sessao = new SessaoPartida(missao, dificuldade, SORTEIO_PARADO, () -> 0L, turno -> 1, 5.0f);

            sessao.executar(Acao.DIREITA); // sai da base para (1, 0)
            for (int i = 0; i < 40; i++) {
                sessao.atualizar(0.1f);
            }

            assertTrue(missao.getProjeteis().isEmpty(), "Nao deveria haver projeteis em " + dificuldade);
            assertEquals(3, missao.getNave().getVidas());
        }
    }

    @Test
    void dificilDisparaMirandoNaveEPermiteDesviarSeSairDoLugar() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        missao.adicionarPerigo(new Perigo(-3, 0));
        // Intervalo de perigos alto (10s) isola o disparo cadenciado
        SessaoPartida sessao = new SessaoPartida(missao, Dificuldade.DIFICIL, SORTEIO_PARADO, () -> 0L, turno -> 1, 10.0f);

        // Protecao contra distancia zero
        assertNull(Projetil.mirando(2f, 2f, 2f, 2f, 3.2f));

        // Move a nave para (2, 0) antes do disparo
        sessao.executar(Acao.DIREITA);
        sessao.executar(Acao.DIREITA);
        assertEquals(2, missao.getNave().getX());
        assertEquals(0, missao.getNave().getY());

        // Avanca ate o disparo em INTERVALO_DISPARO_PADRAO (1.4s)
        sessao.atualizar(SessaoPartida.INTERVALO_DISPARO_PADRAO);
        assertEquals(1, missao.getProjeteis().size());

        Projetil tiro = missao.getProjeteis().get(0);
        assertEquals(-3f, tiro.getX(), 0.001f);
        assertEquals(0f, tiro.getY(), 0.001f);
        assertEquals(SessaoPartida.VELOCIDADE_PROJETIL_PADRAO, tiro.getVx(), 0.01f);
        assertEquals(0f, tiro.getVy(), 0.01f);

        // Jogador desvia para cima (2, -1) antes do projetil cruzar x = 2
        sessao.executar(Acao.CIMA);
        assertEquals(2, missao.getNave().getX());
        assertEquals(-1, missao.getNave().getY());

        // Deixa o projetil percorrer todo o mapa (de x=-3 ate x>5.5 leva ~2.7s) sem novos disparos interferirem no desvio
        missao.atualizarProjeteis(3.0f);
        assertEquals(3, missao.getNave().getVidas());
        assertTrue(missao.getProjeteis().isEmpty());
    }

    @Test
    void impactoForaDaBaseTiraExatamenteUmaVidaDestroiProjetilELevaADerrota() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 1, 0, 10));
        Perigo perigo = new Perigo(-2, 0);
        missao.adicionarPerigo(perigo);
        SessaoPartida sessao = new SessaoPartida(missao, Dificuldade.DIFICIL, SORTEIO_PARADO, () -> 0L, turno -> 1, 10.0f);

        // Sai da base para (1, 0) e embarca passageiro
        sessao.executar(Acao.DIREITA);
        sessao.executar(Acao.EMBARCAR);
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());

        // Dispara 1º projetil de (-2,0) mirando (1,0) — distancia = 3 celulas
        assertTrue(missao.dispararProjetil(perigo, SessaoPartida.VELOCIDADE_PROJETIL_PADRAO));
        assertEquals(1, missao.getProjeteis().size());

        // Frame intermediario sem impacto preserva Aviso.EMBARQUE
        assertFalse(sessao.atualizar(0.2f));
        assertEquals(Aviso.EMBARQUE, sessao.getAviso());
        assertEquals(3, missao.getNave().getVidas());

        // Avanca ate o impacto (~0.8s a mais)
        assertTrue(sessao.atualizar(0.8f));
        assertEquals(2, missao.getNave().getVidas());
        assertEquals(Aviso.COLISAO, sessao.getAviso());
        assertTrue(missao.getProjeteis().isEmpty(), "Projetil deve ser destruido imediatamente apos 1 impacto");
        assertEquals(Situacao.EM_ANDAMENTO, sessao.getSituacao());

        // 2º e 3º impactos levam a DERROTA com 0 vidas
        assertTrue(missao.dispararProjetil(perigo, SessaoPartida.VELOCIDADE_PROJETIL_PADRAO));
        assertTrue(sessao.atualizar(1.0f));
        assertEquals(1, missao.getNave().getVidas());
        assertEquals(Situacao.EM_ANDAMENTO, sessao.getSituacao());

        assertTrue(missao.dispararProjetil(perigo, SessaoPartida.VELOCIDADE_PROJETIL_PADRAO));
        assertTrue(sessao.atualizar(1.0f));
        assertEquals(0, missao.getNave().getVidas());
        assertEquals(Situacao.DERROTA, sessao.getSituacao());
        assertTrue(missao.getProjeteis().isEmpty());
    }

    @Test
    void baseProtegeContraProjeteisEProjeteisForaDoMapaSaoRemovidos() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        Perigo perigo = new Perigo(-2, 0);
        missao.adicionarPerigo(perigo);
        SessaoPartida sessao = new SessaoPartida(missao, Dificuldade.DIFICIL, SORTEIO_PARADO, () -> 0L, turno -> 1, 10.0f);

        // Nave esta na Base (0,0): tiro de (-2,0) chega na Base e se dissipa sem dano
        assertTrue(missao.getNave().naBase());
        assertTrue(missao.dispararProjetil(perigo, SessaoPartida.VELOCIDADE_PROJETIL_PADRAO));
        assertEquals(1, missao.getProjeteis().size());

        assertFalse(sessao.atualizar(0.8f));
        assertTrue(missao.getProjeteis().isEmpty());
        assertEquals(3, missao.getNave().getVidas());
        assertEquals(Aviso.NENHUM, sessao.getAviso());

        // Respeita o teto MAX_PROJETEIS e remove os que saem do mapa
        for (int i = 0; i < Missao.MAX_PROJETEIS + 3; i++) {
            missao.dispararProjetil(new Perigo(4, 4), 4.0f);
        }
        assertEquals(Missao.MAX_PROJETEIS, missao.getProjeteis().size());

        // Projetil fora do mapa eh removido ao avancar
        Projetil saindo = new Projetil(5.4f, 0f, 3.0f, 0f);
        saindo.avancar(0.1f);
        assertTrue(saindo.foraDoMapa(5));
    }

    @Test
    void pausaNaTelaPartidaCongelaProjeteisEImpedeNovosDisparos() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        Perigo perigo = new Perigo(-3, 0);
        missao.adicionarPerigo(perigo);
        SessaoPartida sessao = new SessaoPartida(missao, Dificuldade.DIFICIL, SORTEIO_PARADO, () -> 0L, turno -> 1, 10.0f);
        TelaPartida tela = new TelaPartida(sessao, new AudioSilencioso());

        tela.encaminharAcao(Acao.DIREITA); // nave em (1, 0)
        assertTrue(missao.dispararProjetil(perigo, SessaoPartida.VELOCIDADE_PROJETIL_PADRAO));
        float xAntes = missao.getProjeteis().get(0).getX();
        float yAntes = missao.getProjeteis().get(0).getY();

        tela.pausar();
        for (int i = 0; i < 30; i++) {
            assertFalse(tela.atualizarSimulacao(0.1f));
        }

        assertEquals(1, missao.getProjeteis().size());
        assertEquals(xAntes, missao.getProjeteis().get(0).getX(), 0.0001f);
        assertEquals(yAntes, missao.getProjeteis().get(0).getY(), 0.0001f);

        tela.retomar();
        tela.atualizarSimulacao(0.1f);
        assertTrue(missao.getProjeteis().get(0).getX() > xAntes);

        tela.dispose();
    }

    @Test
    void feedbackPartidaDisparaNoImpactoDoProjetilEmFrameSemPassoDePerigo() {
        Missao missao = new Missao(new Nave(2), 5);
        missao.adicionarPassageiro(new Passageiro("Ana", 4, 4, 10));
        Perigo perigo = new Perigo(0, 0);
        missao.adicionarPerigo(perigo);
        // Intervalo de perigos = 10s garante que o frame do impacto nao tem passo de perigo
        SessaoPartida sessao = new SessaoPartida(missao, Dificuldade.DIFICIL, SORTEIO_PARADO, () -> 0L, turno -> 1, 10.0f);
        AudioSilencioso audio = new AudioSilencioso();
        AtomicInteger encerramentos = new AtomicInteger();
        TelaPartida tela = new TelaPartida(s -> encerramentos.incrementAndGet(), sessao, audio);

        // Move nave para (1, 0) — distancia = 1 celula do perigo em (0, 0)
        tela.encaminharAcao(Acao.DIREITA);
        assertEquals(1, audio.getMovimentos());

        // 3 impactos sequenciais via projetil em frames de 0.1s (sem tick de perigo)
        for (int impacto = 1; impacto <= 3; impacto++) {
            assertTrue(missao.dispararProjetil(perigo, SessaoPartida.VELOCIDADE_PROJETIL_PADRAO));
            boolean acertou = false;
            for (int f = 0; f < 5 && !acertou; f++) {
                acertou = tela.atualizarSimulacao(0.1f);
            }
            assertTrue(acertou, "Impacto " + impacto + " deveria retornar evento true");
            assertEquals(impacto, audio.getColisoes());
            assertEquals(TipoEfeitoVisual.COLISAO, tela.getFeedback().getEfeitoAtual());
        }

        assertEquals(Situacao.DERROTA, sessao.getSituacao());
        assertEquals(1, audio.getDerrotas());
        assertEquals(1, encerramentos.get());

        tela.dispose();
    }
}
