package missaomarte.console;

import missaomarte.aplicacao.SessaoPartida;
import missaomarte.dominio.Missao;
import missaomarte.dominio.Nave;
import missaomarte.dominio.Passageiro;
import missaomarte.dominio.Perigo;

public class DesenhoMapa {

    public static void desenhar(SessaoPartida sessao, String piloto) {
        Missao missao = sessao.getMissao();
        Nave nave = missao.getNave();
        int limite = missao.getLimite();

        System.out.println();
        System.out.println("Piloto: " + piloto + " | Pontuacao: " + sessao.getPontos() + " | Vidas: " + nave.getVidas());
        for (int y = -limite; y <= limite; y++) {
            StringBuilder linha = new StringBuilder();
            for (int x = -limite; x <= limite; x++) {
                linha.append(simbolo(missao, x, y)).append(' ');
            }
            System.out.println(linha.toString().trim());
        }
        System.out.println("N = nave   P = passageiro   A = perigo   L = base   . = vazio");
        for (Passageiro passageiro : missao.getPassageiros()) {
            System.out.println(" - " + passageiro.getNome() + " em (" + passageiro.getX() + "," + passageiro.getY() + ")");
        }
        System.out.println("Nave em (" + nave.getX() + "," + nave.getY() + ") | A bordo: " + missao.getABordo()
                + "/" + nave.getCapacidade() + " | Entregues: " + missao.getEntregues()
                + " | Restantes: " + missao.getPassageiros().size());
    }

    private static char simbolo(Missao missao, int x, int y) {
        Nave nave = missao.getNave();
        if (nave.getX() == x && nave.getY() == y) {
            return 'N';
        }
        for (Passageiro passageiro : missao.getPassageiros()) {
            if (passageiro.getX() == x && passageiro.getY() == y) {
                return 'P';
            }
        }
        for (Perigo perigo : missao.getPerigos()) {
            if (perigo.getX() == x && perigo.getY() == y) {
                return 'A';
            }
        }
        if (x == 0 && y == 0) {
            return 'L';
        }
        return '.';
    }
}
