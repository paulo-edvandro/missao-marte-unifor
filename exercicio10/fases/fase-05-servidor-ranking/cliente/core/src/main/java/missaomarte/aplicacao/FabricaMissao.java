package missaomarte.aplicacao;

import java.util.Random;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;

public class FabricaMissao {
    private static final String[] NOMES = {"Ast. Maria", "Eng. Rosa", "Dr. Silva", "Eng. Carlos", "Dr. Lima"};
    private static final int PERIGOS = 3;

    public Missao criar(int limite, Random sorteio) {
        Missao missao = new Missao(new Nave(2), limite);
        for (String nome : NOMES) {
            int[] ponto = posicaoLivre(missao, limite, sorteio);
            missao.adicionarPassageiro(new Passageiro(nome, ponto[0], ponto[1], 10));
        }
        for (int i = 0; i < PERIGOS; i++) {
            int[] ponto = posicaoLivre(missao, limite, sorteio);
            missao.adicionarPerigo(new Perigo(ponto[0], ponto[1]));
        }
        return missao;
    }

    private int[] posicaoLivre(Missao missao, int limite, Random sorteio) {
        int x;
        int y;
        do {
            x = sorteio.nextInt(limite * 2 + 1) - limite;
            y = sorteio.nextInt(limite * 2 + 1) - limite;
        } while (!missao.posicaoLivre(x, y));
        return new int[]{x, y};
    }
}
