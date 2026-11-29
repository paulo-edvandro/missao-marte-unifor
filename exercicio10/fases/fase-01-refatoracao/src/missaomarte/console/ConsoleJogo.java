package missaomarte.console;

import java.util.List;
import java.util.Random;
import java.util.Scanner;
import missaomarte.aplicacao.Acao;
import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.FabricaMissao;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.dominio.Dificuldade;
import missaomarte.ranking.RegistroRanking;
import missaomarte.ranking.RepositorioRanking;

public class ConsoleJogo {
    private final Scanner entrada;
    private final Random sorteio;
    private final RepositorioRanking ranking;
    private final FabricaMissao fabrica = new FabricaMissao();

    public ConsoleJogo(Scanner entrada, Random sorteio, RepositorioRanking ranking) {
        this.entrada = entrada;
        this.sorteio = sorteio;
        this.ranking = ranking;
    }

    public void iniciar() {
        System.out.println("==== MISSAO MARTE ====");
        while (true) {
            System.out.println();
            System.out.println("1. Nova missao");
            System.out.println("2. Ranking");
            System.out.println("3. Apagar ranking");
            System.out.println("4. Sair");
            System.out.print("Opcao: ");
            if (!entrada.hasNextLine()) {
                return;
            }
            String opcao = entrada.nextLine().trim();
            switch (opcao) {
                case "1" -> jogar();
                case "2" -> mostrarRanking();
                case "3" -> apagarRanking();
                case "4" -> {
                    System.out.println("Fim de jogo.");
                    return;
                }
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void jogar() {
        String piloto = lerTexto("Nome do piloto: ");
        if (piloto == null) {
            return;
        }
        if (piloto.isEmpty()) {
            piloto = "Piloto anonimo";
        }
        String dificuldadeTexto = lerTexto("Dificuldade (facil/medio/dificil): ");
        if (dificuldadeTexto == null) {
            return;
        }
        Dificuldade dificuldade = Dificuldade.deTexto(dificuldadeTexto.toLowerCase());
        String tamanhoTexto = lerTexto("Tamanho do mapa (2 a 50): ");
        if (tamanhoTexto == null) {
            return;
        }

        SessaoPartida sessao = new SessaoPartida(fabrica.criar(lerLimite(tamanhoTexto), sorteio),
                dificuldade.getPontosIniciais(), sorteio);

        while (sessao.getSituacao() == Situacao.EM_ANDAMENTO) {
            DesenhoMapa.desenhar(sessao, piloto);
            String comando = lerTexto("Comando (w/s/a/d/c/q): ");
            if (comando == null) {
                sessao.executar(Acao.ABANDONAR);
                break;
            }
            sessao.executar(Acao.deTexto(comando.toLowerCase()));
            avisar(sessao.getAviso());
        }

        DesenhoMapa.desenhar(sessao, piloto);
        encerrar(sessao, piloto);
    }

    private void encerrar(SessaoPartida sessao, String piloto) {
        System.out.println();
        switch (sessao.getSituacao()) {
            case VITORIA -> System.out.println("Missao cumprida! Todos os passageiros foram entregues.");
            case DERROTA -> System.out.println("Missao encerrada sem sucesso.");
            case ABANDONO -> System.out.println("Missao abandonada pelo piloto.");
            default -> System.out.println();
        }
        System.out.println("Pontuacao final: " + sessao.getPontos());
        System.out.println("Movimentos: " + sessao.getMovimentos());
        System.out.println("Entregues: " + sessao.getMissao().getEntregues() + " de " + sessao.getMissao().getTotal());
        if (sessao.getSituacao() == Situacao.VITORIA) {
            ranking.salvar(new RegistroRanking(piloto, sessao.getPontos()));
        }
    }

    private void avisar(Aviso aviso) {
        switch (aviso) {
            case COMANDO_INVALIDO -> System.out.println("Comando invalido.");
            case SEM_PASSAGEIRO -> System.out.println("Nao ha passageiro nesta posicao.");
            case NAVE_CHEIA -> System.out.println("A nave esta cheia. Volte para a base.");
            case EMBARQUE -> System.out.println("Passageiro embarcado.");
            case ENTREGA -> System.out.println("Passageiros entregues na base.");
            case COLISAO -> System.out.println("Colisao! Voce perdeu uma vida.");
            default -> {
            }
        }
    }

    private void mostrarRanking() {
        List<RegistroRanking> melhores = ranking.melhores(5);
        if (melhores.isEmpty()) {
            System.out.println("Ranking vazio.");
            return;
        }
        for (int i = 0; i < melhores.size(); i++) {
            RegistroRanking registro = melhores.get(i);
            System.out.println((i + 1) + ". " + registro.nome() + " - " + registro.pontos() + " pontos");
        }
    }

    private void apagarRanking() {
        ranking.limpar();
        System.out.println("Ranking apagado.");
    }

    private String lerTexto(String pergunta) {
        System.out.print(pergunta);
        if (!entrada.hasNextLine()) {
            return null;
        }
        return entrada.nextLine().trim();
    }

    private int lerLimite(String texto) {
        try {
            int tamanho = Integer.parseInt(texto);
            if (tamanho >= 2 && tamanho <= 50) {
                return tamanho;
            }
        } catch (NumberFormatException e) {
            System.out.println("Tamanho invalido.");
        }
        System.out.println("Tamanho invalido. Usando 5.");
        return 5;
    }
}
