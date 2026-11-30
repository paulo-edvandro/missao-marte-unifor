package missaomarte.ranking;

import java.util.List;

public interface RepositorioRanking {
    void salvar(RegistroRanking registro);

    List<RegistroRanking> melhores(int limite);

    void limpar();
}
