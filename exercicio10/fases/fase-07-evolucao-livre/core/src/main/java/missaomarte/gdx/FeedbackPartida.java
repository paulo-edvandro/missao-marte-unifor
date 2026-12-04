package missaomarte.gdx;

import missaomarte.aplicacao.Aviso;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;

public class FeedbackPartida {
    public static final float DURACAO_EFEITO_COLISAO = 0.45f;
    public static final float DURACAO_EFEITO_DESTAQUE = 0.38f;
    private static final float AMPLITUDE_TREMOR_PX = 7.0f;

    public enum TipoEfeitoVisual {
        NENHUM,
        COLISAO,
        EMBARQUE,
        RESGATE
    }

    private final SessaoPartida sessao;
    private final ReprodutorAudio audio;
    private int vidasAnteriores;
    private int movimentosAnteriores;
    private Situacao situacaoAnterior;

    private TipoEfeitoVisual efeitoAtual = TipoEfeitoVisual.NENHUM;
    private float tempoRestanteEfeito;
    private float duracaoTotalEfeito;
    private float faseTremor;

    public FeedbackPartida(SessaoPartida sessao, ReprodutorAudio audio) {
        this.sessao = sessao;
        this.audio = audio != null ? audio : new AudioSilencioso();
        sincronizarEstadoAnterior();
    }

    private void sincronizarEstadoAnterior() {
        this.vidasAnteriores = sessao.getMissao().getNave().getVidas();
        this.movimentosAnteriores = sessao.getMovimentos();
        this.situacaoAnterior = sessao.getSituacao();
    }

    public void registrarAntesDaAcao() {
        sincronizarEstadoAnterior();
    }

    public void reagirAposAcao() {
        Aviso aviso = sessao.getAviso();
        Situacao situacao = sessao.getSituacao();
        int vidasAtuais = sessao.getMissao().getNave().getVidas();
        int movimentosAtuais = sessao.getMovimentos();

        boolean houveColisao = aviso == Aviso.COLISAO || vidasAtuais < vidasAnteriores;
        boolean houveEntrega = aviso == Aviso.ENTREGA;
        boolean houveEmbarque = aviso == Aviso.EMBARQUE;
        boolean houveMovimento = movimentosAtuais > movimentosAnteriores;

        if (houveColisao) {
            ativarEfeito(TipoEfeitoVisual.COLISAO, DURACAO_EFEITO_COLISAO);
            audio.tocarColisao();
        } else if (houveEntrega) {
            ativarEfeito(TipoEfeitoVisual.RESGATE, DURACAO_EFEITO_DESTAQUE);
            audio.tocarResgate();
        } else if (houveEmbarque) {
            ativarEfeito(TipoEfeitoVisual.EMBARQUE, DURACAO_EFEITO_DESTAQUE);
            audio.tocarEmbarque();
        } else if (houveMovimento) {
            audio.tocarMovimento();
        }

        if (situacaoAnterior == Situacao.EM_ANDAMENTO && situacao != Situacao.EM_ANDAMENTO) {
            if (situacao == Situacao.VITORIA) {
                audio.tocarVitoria();
            } else if (situacao == Situacao.DERROTA) {
                audio.tocarDerrota();
            }
        }

        sincronizarEstadoAnterior();
    }

    public boolean reagirAposTick() {
        Situacao situacao = sessao.getSituacao();
        int vidasAtuais = sessao.getMissao().getNave().getVidas();

        boolean houveColisao = vidasAtuais < vidasAnteriores;
        if (houveColisao) {
            ativarEfeito(TipoEfeitoVisual.COLISAO, DURACAO_EFEITO_COLISAO);
            audio.tocarColisao();
        }

        if (situacaoAnterior == Situacao.EM_ANDAMENTO && situacao == Situacao.DERROTA) {
            audio.tocarDerrota();
        }

        sincronizarEstadoAnterior();
        return houveColisao;
    }

    private void ativarEfeito(TipoEfeitoVisual tipo, float duracao) {
        this.efeitoAtual = tipo;
        this.duracaoTotalEfeito = duracao;
        this.tempoRestanteEfeito = duracao;
        this.faseTremor = 0f;
    }

    public void atualizar(float delta) {
        if (tempoRestanteEfeito <= 0f || delta <= 0f) {
            return;
        }
        tempoRestanteEfeito = Math.max(0f, tempoRestanteEfeito - delta);
        faseTremor += delta * 55f;
        if (tempoRestanteEfeito == 0f) {
            efeitoAtual = TipoEfeitoVisual.NENHUM;
            duracaoTotalEfeito = 0f;
        }
    }

    public boolean temEfeitoAtivo() {
        return efeitoAtual != TipoEfeitoVisual.NENHUM && tempoRestanteEfeito > 0f;
    }

    public TipoEfeitoVisual getEfeitoAtual() {
        return temEfeitoAtivo() ? efeitoAtual : TipoEfeitoVisual.NENHUM;
    }

    public float getIntensidadeEfeito() {
        if (!temEfeitoAtivo() || duracaoTotalEfeito <= 0f) {
            return 0f;
        }
        return tempoRestanteEfeito / duracaoTotalEfeito;
    }

    public float getDeslocamentoTremorX() {
        if (getEfeitoAtual() != TipoEfeitoVisual.COLISAO) {
            return 0f;
        }
        return (float) Math.sin(faseTremor + 1.1f) * AMPLITUDE_TREMOR_PX * getIntensidadeEfeito();
    }

    public float getDeslocamentoTremorY() {
        if (getEfeitoAtual() != TipoEfeitoVisual.COLISAO) {
            return 0f;
        }
        return (float) Math.cos(faseTremor + 0.7f) * AMPLITUDE_TREMOR_PX * getIntensidadeEfeito();
    }

    public ReprodutorAudio getAudio() {
        return audio;
    }
}
