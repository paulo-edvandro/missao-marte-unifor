package missaomarte.aplicacao;

import java.util.Random;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Passageiro;

public class SessaoPartida {
    private final Missao missao;
    private final Random sorteio;
    private int pontos;
    private int movimentos;
    private Situacao situacao = Situacao.EM_ANDAMENTO;
    private Aviso aviso = Aviso.NENHUM;

    public SessaoPartida(Missao missao, int pontosIniciais, Random sorteio) {
        this.missao = missao;
        this.pontos = pontosIniciais;
        this.sorteio = sorteio;
    }

    public Missao getMissao() {
        return missao;
    }

    public int getPontos() {
        return pontos;
    }

    public int getMovimentos() {
        return movimentos;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    public Aviso getAviso() {
        return aviso;
    }

    public void executar(Acao acao) {
        aviso = Aviso.NENHUM;
        if (acao == Acao.ABANDONAR) {
            situacao = Situacao.ABANDONO;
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
        missao.getNave().mover(acao.getDx(), acao.getDy(), missao.getLimite());
        pontos--;
        movimentos++;
        missao.moverPerigos(sorteio);
        if (missao.colidiu()) {
            missao.getNave().perderVida();
            aviso = Aviso.COLISAO;
            if (missao.getNave().getVidas() == 0) {
                situacao = Situacao.DERROTA;
                return;
            }
        }
        if (pontos <= 0) {
            situacao = Situacao.DERROTA;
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
        pontos += passageiro.getPontos();
        aviso = Aviso.EMBARQUE;
    }

    private void conferirBase() {
        if (missao.getNave().naBase() && missao.getABordo() > 0) {
            missao.desembarcar();
            aviso = Aviso.ENTREGA;
        }
        if (missao.todosEntregues()) {
            situacao = Situacao.VITORIA;
        }
    }
}
