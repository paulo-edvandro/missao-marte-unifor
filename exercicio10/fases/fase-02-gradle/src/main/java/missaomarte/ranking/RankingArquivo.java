package missaomarte.ranking;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RankingArquivo implements RepositorioRanking {
    private final Path arquivo;

    public RankingArquivo(Path arquivo) {
        this.arquivo = arquivo;
    }

    @Override
    public void salvar(RegistroRanking registro) {
        List<String> linhas = lerLinhas();
        linhas.add(registro.nome() + ";" + registro.pontos());
        gravar(linhas);
    }

    @Override
    public List<RegistroRanking> melhores(int limite) {
        List<RegistroRanking> registros = new ArrayList<>();
        for (String linha : lerLinhas()) {
            String[] partes = linha.split(";");
            if (partes.length == 2) {
                registros.add(new RegistroRanking(partes[0], Integer.parseInt(partes[1])));
            }
        }
        registros.sort((a, b) -> Integer.compare(b.pontos(), a.pontos()));
        return registros.subList(0, Math.min(limite, registros.size()));
    }

    @Override
    public void limpar() {
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private List<String> lerLinhas() {
        try {
            if (!Files.exists(arquivo)) {
                return new ArrayList<>();
            }
            return new ArrayList<>(Files.readAllLines(arquivo, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void gravar(List<String> linhas) {
        try {
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
