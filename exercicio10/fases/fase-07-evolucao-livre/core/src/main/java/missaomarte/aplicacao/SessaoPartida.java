package missaomarte.aplicacao;

import java.util.List;
import java.util.Random;
import missaomarte.dominio.Dificuldade;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.dominio.RitmoDosPerigos;
import missaomarte.dominio.RitmoProgressivo;

public class SessaoPartida {
    public static final float INTERVALO_PERIGOS_PADRAO = 1.0f;
    public static final float INTERVALO_DISPARO_PADRAO = 1.4f;
    public static final float VELOCIDADE_PROJETIL_PADRAO = 3.2f;

    private final Missao missao;
    private final Dificuldade dificuldade;
    private final Random sorteio;
    private final Relogio relogio;
    private final RitmoDosPerigos ritmo;
    private final float intervaloPerigosSegundos;
    private final long inicioMillis;
    private Long fimMillis;
    private float acumuladorPerigos;
    private float acumuladorDisparo;
    private int indicePerigoAtirador;
    private int pontos;
    private int movimentos;
    private int turnos;
    private Situacao situacao = Situacao.EM_ANDAMENTO;
    private Aviso aviso = Aviso.NENHUM;

    public SessaoPartida(Missao missao, Dificuldade dificuldade, Random sorteio) {
        this(missao, dificuldade, sorteio, Relogio.sistema());
    }

    public SessaoPartida(Missao missao, Dificuldade dificuldade, Random sorteio, Relogio relogio) {
        this(missao, dificuldade, sorteio, relogio, new RitmoProgressivo());
    }

    public SessaoPartida(Missao missao, Dificuldade dificuldade, Random sorteio, Relogio relogio, RitmoDosPerigos ritmo) {
        this(missao, dificuldade, sorteio, relogio, ritmo, INTERVALO_PERIGOS_PADRAO);
    }

    public SessaoPartida(Missao missao, Dificuldade dificuldade, Random sorteio, Relogio relogio,
                         RitmoDosPerigos ritmo, float intervaloPerigosSegundos) {
        this(missao,
                dificuldade != null ? dificuldade : Dificuldade.MEDIO,
                (dificuldade != null ? dificuldade : Dificuldade.MEDIO).getPontosIniciais(),
                sorteio,
                relogio,
                ritmo,
                intervaloPerigosSegundos);
    }

    public SessaoPartida(Missao missao, int pontosIniciais, Random sorteio) {
        this(missao, pontosIniciais, sorteio, Relogio.sistema());
    }

    public SessaoPartida(Missao missao, int pontosIniciais, Random sorteio, Relogio relogio) {
        this(missao, pontosIniciais, sorteio, relogio, new RitmoProgressivo());
    }

    public SessaoPartida(Missao missao, int pontosIniciais, Random sorteio, Relogio relogio, RitmoDosPerigos ritmo) {
        this(missao, pontosIniciais, sorteio, relogio, ritmo, INTERVALO_PERIGOS_PADRAO);
    }

    public SessaoPartida(Missao missao, int pontosIniciais, Random sorteio, Relogio relogio,
                         RitmoDosPerigos ritmo, float intervaloPerigosSegundos) {
        this(missao, resolverDificuldade(pontosIniciais), pontosIniciais, sorteio, relogio, ritmo, intervaloPerigosSegundos);
    }

    private SessaoPartida(Missao missao, Dificuldade dificuldade, int pontosIniciais, Random sorteio,
                          Relogio relogio, RitmoDosPerigos ritmo, float intervaloPerigosSegundos) {
        this.missao = missao;
        this.dificuldade = dificuldade != null ? dificuldade : Dificuldade.MEDIO;
        this.pontos = pontosIniciais;
        this.sorteio = sorteio;
        this.relogio = relogio != null ? relogio : Relogio.sistema();
        this.ritmo = ritmo != null ? ritmo : new RitmoProgressivo();
        this.intervaloPerigosSegundos = (Float.isFinite(intervaloPerigosSegundos) && intervaloPerigosSegundos > 0f)
                ? intervaloPerigosSegundos
                : INTERVALO_PERIGOS_PADRAO;
        this.inicioMillis = this.relogio.agoraMillis();
    }

    private static Dificuldade resolverDificuldade(int pontosIniciais) {
        for (Dificuldade d : Dificuldade.values()) {
            if (d.getPontosIniciais() == pontosIniciais) {
                return d;
            }
        }
        return Dificuldade.MEDIO;
    }

    public Missao getMissao() {
        return missao;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public int getPontos() {
        return pontos;
    }

    public int getMovimentos() {
        return movimentos;
    }

    public int getTurnos() {
        return turnos;
    }

    public int getPassosDosPerigos() {
        return ritmo.passos(turnos);
    }

    public float getIntervaloPerigosSegundos() {
        return intervaloPerigosSegundos;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    public Aviso getAviso() {
        return aviso;
    }

    public long getDuracaoSegundos() {
        long referencia = fimMillis != null ? fimMillis : relogio.agoraMillis();
        return Math.max(0L, (referencia - inicioMillis) / 1000L);
    }

    public boolean atualizar(float deltaSegundos) {
        if (situacao != Situacao.EM_ANDAMENTO
                || !Float.isFinite(deltaSegundos)
                || deltaSegundos <= 0f) {
            return false;
        }
        boolean houveEvento = false;
        if (missao.atualizarProjeteis(deltaSegundos)) {
            aplicarDanoColisao();
            houveEvento = true;
        }
        if (situacao != Situacao.EM_ANDAMENTO) {
            return houveEvento;
        }
        acumuladorPerigos += deltaSegundos;
        while (acumuladorPerigos >= intervaloPerigosSegundos && situacao == Situacao.EM_ANDAMENTO) {
            acumuladorPerigos -= intervaloPerigosSegundos;
            houveEvento = true;
            missao.moverPerigos(sorteio, ritmo.passos(turnos));
            verificarColisao();
        }
        if (dificuldade.inimigosAtiram() && situacao == Situacao.EM_ANDAMENTO) {
            acumuladorDisparo += deltaSegundos;
            while (acumuladorDisparo >= INTERVALO_DISPARO_PADRAO && situacao == Situacao.EM_ANDAMENTO) {
                acumuladorDisparo -= INTERVALO_DISPARO_PADRAO;
                dispararProximoPerigo();
            }
        }
        return houveEvento;
    }

    private void dispararProximoPerigo() {
        List<Perigo> perigos = missao.getPerigos();
        int total = perigos.size();
        if (total == 0) {
            return;
        }
        for (int tentativa = 0; tentativa < total; tentativa++) {
            int idx = (indicePerigoAtirador + tentativa) % total;
            if (missao.dispararProjetil(perigos.get(idx), VELOCIDADE_PROJETIL_PADRAO)) {
                indicePerigoAtirador = (idx + 1) % total;
                return;
            }
        }
        indicePerigoAtirador = (indicePerigoAtirador + 1) % total;
    }

    public void executar(Acao acao) {
        if (situacao != Situacao.EM_ANDAMENTO) {
            return;
        }
        aviso = Aviso.NENHUM;
        if (acao == Acao.ABANDONAR) {
            encerrar(Situacao.ABANDONO);
            return;
        }
        if (acao == Acao.INVALIDA) {
            aviso = Aviso.COMANDO_INVALIDO;
            return;
        }
        if (acao == Acao.EMBARCAR) {
            embarcar();
        } else {
            mover(acao);
        }
        if (situacao == Situacao.EM_ANDAMENTO) {
            conferirBase();
        }
    }

    private void mover(Acao acao) {
        turnos++;
        missao.getNave().mover(acao.getDx(), acao.getDy(), missao.getLimite());
        pontos--;
        movimentos++;
        verificarColisao();
        if (situacao == Situacao.EM_ANDAMENTO && pontos <= 0) {
            encerrar(Situacao.DERROTA);
        }
    }

    private void verificarColisao() {
        if (missao.colidiu()) {
            aplicarDanoColisao();
        }
    }

    private void aplicarDanoColisao() {
        missao.getNave().perderVida();
        aviso = Aviso.COLISAO;
        if (missao.getNave().getVidas() == 0) {
            encerrar(Situacao.DERROTA);
        }
    }

    private void embarcar() {
        Passageiro passageiro = missao.passageiroNaPosicao();
        if (passageiro == null) {
            aviso = Aviso.SEM_PASSAGEIRO;
            return;
        }
        if (!missao.embarcar(passageiro)) {
            aviso = Aviso.NAVE_CHEIA;
            return;
        }
        turnos++;
        pontos += passageiro.getPontos();
        aviso = Aviso.EMBARQUE;
    }

    private void conferirBase() {
        if (missao.getNave().naBase() && missao.getABordo() > 0) {
            missao.desembarcar();
            aviso = Aviso.ENTREGA;
        }
        if (missao.todosEntregues()) {
            encerrar(Situacao.VITORIA);
        }
    }

    private void encerrar(Situacao novaSituacao) {
        this.situacao = novaSituacao;
        if (this.fimMillis == null) {
            this.fimMillis = relogio.agoraMillis();
        }
    }
}
