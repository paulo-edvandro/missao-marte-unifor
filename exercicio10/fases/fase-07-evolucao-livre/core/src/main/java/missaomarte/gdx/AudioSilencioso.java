package missaomarte.gdx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AudioSilencioso implements ReprodutorAudio {
    private final List<String> eventos = new ArrayList<>();
    private int movimentos;
    private int embarques;
    private int resgates;
    private int colisoes;
    private int destruicoes;
    private int vitorias;
    private int derrotas;
    private boolean descartado;

    @Override
    public void tocarMovimento() {
        movimentos++;
        eventos.add("MOVIMENTO");
    }

    @Override
    public void tocarEmbarque() {
        embarques++;
        eventos.add("EMBARQUE");
    }

    @Override
    public void tocarResgate() {
        resgates++;
        eventos.add("RESGATE");
    }

    @Override
    public void tocarColisao() {
        colisoes++;
        eventos.add("COLISAO");
    }

    @Override
    public void tocarDestruicao() {
        destruicoes++;
        eventos.add("DESTRUICAO");
    }

    @Override
    public void tocarVitoria() {
        vitorias++;
        eventos.add("VITORIA");
    }

    @Override
    public void tocarDerrota() {
        derrotas++;
        eventos.add("DERROTA");
    }

    public List<String> getEventos() {
        return Collections.unmodifiableList(eventos);
    }

    public int getMovimentos() {
        return movimentos;
    }

    public int getEmbarques() {
        return embarques;
    }

    public int getResgates() {
        return resgates;
    }

    public int getColisoes() {
        return colisoes;
    }

    public int getDestruicoes() {
        return destruicoes;
    }

    public int getVitorias() {
        return vitorias;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public boolean isDescartado() {
        return descartado;
    }

    @Override
    public void dispose() {
        descartado = true;
    }
}
