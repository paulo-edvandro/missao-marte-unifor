package missaomarte.gdx;

import com.badlogic.gdx.utils.Disposable;

public interface ReprodutorAudio extends Disposable {
    void tocarMovimento();

    void tocarEmbarque();

    void tocarResgate();

    void tocarColisao();

    void tocarVitoria();

    void tocarDerrota();

    @Override
    void dispose();
}
