package missaomarte;

import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;
import missaomarte.console.ConsoleJogo;
import missaomarte.ranking.RankingArquivo;

public class Main {
    public static void main(String[] args) {
        RankingArquivo ranking = new RankingArquivo(Path.of("ranking.txt"));
        ConsoleJogo console = new ConsoleJogo(new Scanner(System.in), new Random(), ranking);
        console.iniciar();
    }
}
