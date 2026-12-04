package missaomarte.aplicacao;

import java.util.Random;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;
import missaomarte.dominio.TipoPassageiro;

public class FabricaMissao {
    private record DefinicaoPassageiro(String nome, TipoPassageiro tipo, int pontos) {}

    private static final DefinicaoPassageiro[] TRIPULACAO = {
            new DefinicaoPassageiro("Ast. Maria", TipoPassageiro.ASTRONAUTA, 10),
            new DefinicaoPassageiro("Eng. Rosa", TipoPassageiro.ENGENHEIRO, 10),
            new DefinicaoPassageiro("Prof. Silva", TipoPassageiro.PROFESSOR, 10),
            new DefinicaoPassageiro("Eng. Carlos", TipoPassageiro.ENGENHEIRO, 10),
            new DefinicaoPassageiro("Prof. Lima", TipoPassageiro.PROFESSOR, 10)
    };
    private static final int PERIGOS = 3;

    public Missao criar(int limite, Random sorteio) {
        Missao missao = new Missao(new Nave(2), limite);
        for (DefinicaoPassageiro definicao : TRIPULACAO) {
            int[] ponto = posicaoLivre(missao, limite, sorteio);
            missao.adicionarPassageiro(new Passageiro(
                    definicao.nome(), definicao.tipo(), ponto[0], ponto[1], definicao.pontos()));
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
