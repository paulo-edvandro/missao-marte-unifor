package missaomarte.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Missao {
    public static final int MAX_PROJETEIS = 6;
    public static final float RAIO_COLISAO_PROJETIL = 0.42f;
    private static final float PASSO_MAXIMO_PROJETIL = 0.05f;

    private final Nave nave;
    private final int limite;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Perigo> perigos = new ArrayList<>();
    private final List<Projetil> projeteis = new ArrayList<>();
    private final List<Passageiro> aBordo = new ArrayList<>();
    private int entregues;

    public Missao(Nave nave, int limite) {
        this.nave = nave;
        this.limite = limite;
    }

    public Nave getNave() {
        return nave;
    }

    public int getLimite() {
        return limite;
    }

    public List<Passageiro> getPassageiros() {
        return passageiros;
    }

    public List<Perigo> getPerigos() {
        return perigos;
    }

    public List<Projetil> getProjeteis() {
        return Collections.unmodifiableList(projeteis);
    }

    public boolean dispararProjetil(Perigo origem, float velocidade) {
        if (origem == null || projeteis.size() >= MAX_PROJETEIS) {
            return false;
        }
        Projetil projetil = Projetil.mirando(origem, nave, velocidade);
        if (projetil == null) {
            return false;
        }
        projeteis.add(projetil);
        return true;
    }

    public boolean atualizarProjeteis(float deltaSegundos) {
        if (!Float.isFinite(deltaSegundos) || deltaSegundos <= 0f || projeteis.isEmpty()) {
            return false;
        }
        float restante = deltaSegundos;
        boolean atingiuNave = false;
        while (restante > 0f) {
            float dt = Math.min(restante, PASSO_MAXIMO_PROJETIL);
            restante -= dt;
            Iterator<Projetil> it = projeteis.iterator();
            while (it.hasNext()) {
                Projetil projetil = it.next();
                projetil.avancar(dt);
                if (projetil.foraDoMapa(limite)) {
                    it.remove();
                    continue;
                }
                if (projetil.atingiu(nave, RAIO_COLISAO_PROJETIL)) {
                    it.remove();
                    if (!nave.naBase()) {
                        atingiuNave = true;
                    }
                }
            }
        }
        return atingiuNave;
    }

    public int getABordo() {
        return aBordo.size();
    }

    public int getEntregues() {
        return entregues;
    }

    public int getTotal() {
        return entregues + aBordo.size() + passageiros.size();
    }

    public void adicionarPassageiro(Passageiro passageiro) {
        passageiros.add(passageiro);
    }

    public void adicionarPerigo(Perigo perigo) {
        perigos.add(perigo);
    }

    public Passageiro passageiroNaPosicao() {
        for (Passageiro passageiro : passageiros) {
            if (passageiro.getX() == nave.getX() && passageiro.getY() == nave.getY()) {
                return passageiro;
            }
        }
        return null;
    }

    public boolean embarcar(Passageiro passageiro) {
        if (aBordo.size() >= nave.getCapacidade()) {
            return false;
        }
        passageiros.remove(passageiro);
        aBordo.add(passageiro);
        return true;
    }

    public void desembarcar() {
        entregues += aBordo.size();
        aBordo.clear();
    }

    public boolean colidiu() {
        for (Perigo perigo : perigos) {
            if (perigo.estaEm(nave.getX(), nave.getY())) {
                return true;
            }
        }
        return false;
    }

    public void moverPerigos(Random sorteio, int passos) {
        for (Perigo perigo : perigos) {
            for (int i = 0; i < passos; i++) {
                perigo.mover(sorteio, limite);
            }
        }
    }

    public boolean todosEntregues() {
        return entregues == getTotal();
    }

    public boolean posicaoLivre(int x, int y) {
        if (x == 0 && y == 0) {
            return false;
        }
        for (Passageiro passageiro : passageiros) {
            if (passageiro.getX() == x && passageiro.getY() == y) {
                return false;
            }
        }
        for (Perigo perigo : perigos) {
            if (perigo.getX() == x && perigo.getY() == y) {
                return false;
            }
        }
        return true;
    }
}
