package missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.ArrayList;
import java.util.List;
import missaomarte.aplicacao.online.ContaOnline;

/** Tela de conta por teclado e toque com layout responsivo para retrato e paisagem. */
public final class TelaConta extends ScreenAdapter {
    public enum AcaoConta {
        ENTRAR,
        CADASTRAR,
        HISTORICO,
        RANKING,
        LOCAL,
        SAIR,
        ATUALIZAR,
        SERVIDOR,
        VOLTAR_MENU,
        PAGINA_ANTERIOR,
        PROXIMA_PAGINA,
        ROLAR_CIMA,
        ROLAR_BAIXO,
        CAMPO_NOME,
        CAMPO_SENHA,
        CONFIRMAR_FORMULARIO,
        CANCELAR_FORMULARIO
    }

    @FunctionalInterface
    public interface MedidorTexto {
        float medirAltura(String texto, float larguraMaxima);
    }

    public record ItemListaVisivel(int indice, String texto, float topoY, float baseY, float altura) {}

    public record LayoutListaConta(
            List<ItemListaVisivel> itens,
            float mensagemTopoY,
            float mensagemBaseY,
            float indicadorY,
            String textoIndicador,
            float topoListaY,
            float limiteInferiorY,
            int indiceTopo,
            int totalItens,
            boolean podeRolarCima,
            boolean podeRolarBaixo) {
        public LayoutListaConta {
            itens = List.copyOf(itens);
        }
    }

    private static final float LARGURA_PADRAO = 1000f;
    private static final float ALTURA_PADRAO = 700f;
    private static final float ALTURA_LINHA_PADRAO = 18f;
    private static final float LARGURA_CARACTERE_PADRAO = 7.5f;
    private static final float ALTURA_MINIMA_LINHA = 18f;
    private static final float ESPACAMENTO_POS_MENSAGEM = 10f;
    private static final float ESPACAMENTO_ENTRE_ITENS = 6f;
    private static final float MARGEM_ACIMA_BARRA_INFERIOR = 10f;
    private static final float OFFSET_INDICADOR_Y = 22f;
    private static final float ALTURA_FAIXA_INDICADOR = 28f;
    private static final float LIMIAR_ARRASTE_ITEM = 24f;

    private final MissaoMarteGame jogo;
    private final ContaOnline conta;
    private final PainelToque<AcaoConta> painelToque = new PainelToque<>();
    private final ControleToque<AcaoConta> controleToque;
    private final InputMultiplexer entradaCombinada;
    private final GlyphLayout layoutMedicao = new GlyphLayout();
    private MedidorTexto medidorTextoCustomizado;
    private float larguraTela = LARGURA_PADRAO;
    private float alturaTela = ALTURA_PADRAO;
    private float baseConteudoY;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont fonte;
    private String nome = "", senha = "";
    private boolean campoSenha, ignorarDigitacao, tecladoVirtualVisivel;
    private String modo = "MENU";
    private String avisoConfiguracao = "";
    private int indiceTopoLista;
    private List<String> ultimasLinhasObservadas = List.of();
    private boolean arrastandoLista;
    private int ponteiroArraste = -1;
    private float ultimoYArraste;
    private float acumuladorArrasteY;
    private final InputAdapter entrada = new InputAdapter() {
        @Override public boolean keyDown(int tecla) { return pressionar(tecla); }
        @Override public boolean keyUp(int tecla) { ignorarDigitacao = false; return false; }
        @Override public boolean keyTyped(char letra) {
            if (!formulario() || conta.ocupado() || ignorarDigitacao) return false;
            if (letra == '\b' || letra == 127) {
                if (campoSenha && !senha.isEmpty()) senha = senha.substring(0, senha.length() - 1);
                else if (!campoSenha && !nome.isEmpty()) nome = nome.substring(0, nome.length() - 1);
            } else if (!Character.isISOControl(letra)) {
                if (campoSenha && senha.length() < 128) senha += letra;
                else if (!campoSenha && nome.length() < 20) nome += letra;
            }
            atualizarLayoutToque(larguraTela, alturaTela);
            return true;
        }
        @Override public boolean scrolled(float amountX, float amountY) {
            if (formulario() || conta.ocupado() || amountY == 0f) return false;
            return rolarLista(amountY > 0f ? 1 : -1);
        }
        @Override public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            if (formulario() || conta.ocupado()) return false;
            float xUi = screenX;
            float yUi = alturaTela - screenY;
            if (painelToque.localizarAcao(xUi, yUi).isPresent()) {
                return false;
            }
            LayoutListaConta layout = calcularLayoutLista();
            if (yUi >= layout.limiteInferiorY() && yUi <= baseConteudoY) {
                arrastandoLista = true;
                ponteiroArraste = pointer;
                ultimoYArraste = screenY;
                acumuladorArrasteY = 0f;
                return true;
            }
            return false;
        }
        @Override public boolean touchDragged(int screenX, int screenY, int pointer) {
            if (!arrastandoLista || pointer != ponteiroArraste || formulario() || conta.ocupado()) {
                return false;
            }
            float deltaY = screenY - ultimoYArraste;
            ultimoYArraste = screenY;
            acumuladorArrasteY += deltaY;
            while (acumuladorArrasteY <= -LIMIAR_ARRASTE_ITEM) {
                rolarLista(1);
                acumuladorArrasteY += LIMIAR_ARRASTE_ITEM;
            }
            while (acumuladorArrasteY >= LIMIAR_ARRASTE_ITEM) {
                rolarLista(-1);
                acumuladorArrasteY -= LIMIAR_ARRASTE_ITEM;
            }
            return true;
        }
        @Override public boolean touchUp(int screenX, int screenY, int pointer, int button) {
            if (arrastandoLista && pointer == ponteiroArraste) {
                cancelarArrasteLista();
                return true;
            }
            return false;
        }
    };

    public TelaConta(MissaoMarteGame jogo) {
        this.jogo = jogo;
        this.conta = jogo.getConta();
        this.controleToque = new ControleToque<>(painelToque, this::executarAcao, () -> this.alturaTela);
        this.entradaCombinada = new InputMultiplexer(entrada, controleToque);
        atualizarLayoutToque(this.larguraTela, this.alturaTela);
    }

    private void atualizarLayoutToque(float largura, float altura) {
        if (largura <= 0f || altura <= 0f) {
            return;
        }
        this.larguraTela = largura;
        this.alturaTela = altura;

        float margem = calcularMargem(largura, altura);
        float larguraUtil = Math.max(200f, largura - 2f * margem);
        float gap = 6f;
        float altBtn = calcularAlturaBotao(altura);
        float topoBotoes = altura - margem - 36f;

        painelToque.limpar();
        AcaoConta[] acoes = {
                AcaoConta.ENTRAR, AcaoConta.CADASTRAR, AcaoConta.HISTORICO, AcaoConta.RANKING,
                AcaoConta.LOCAL, AcaoConta.SAIR, AcaoConta.ATUALIZAR, AcaoConta.SERVIDOR,
                AcaoConta.VOLTAR_MENU
        };
        String[] rotulos = {
                "Entrar", "Cadastrar", "Historico", "Ranking",
                "Local", "Sair", "Atualizar", "Servidor", "Voltar"
        };

        if (larguraUtil >= 680f) {
            float largBtn = (larguraUtil - gap * (acoes.length - 1)) / acoes.length;
            float yLinha = topoBotoes - altBtn;
            for (int i = 0; i < acoes.length; i++) {
                var cor = acoes[i] == AcaoConta.SAIR ? PainelToque.COR_PERIGO
                        : (acoes[i] == AcaoConta.VOLTAR_MENU ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);
                painelToque.adicionar(acoes[i], rotulos[i], margem + i * (largBtn + gap), yLinha, largBtn, altBtn, cor);
            }
            this.baseConteudoY = yLinha - 14f;
        } else {
            float largBtn = (larguraUtil - gap * 2f) / 3f;
            for (int i = 0; i < acoes.length; i++) {
                var cor = acoes[i] == AcaoConta.SAIR ? PainelToque.COR_PERIGO
                        : (acoes[i] == AcaoConta.VOLTAR_MENU ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO);
                float yLinha = topoBotoes - altBtn - (i / 3) * (altBtn + gap);
                painelToque.adicionar(acoes[i], rotulos[i], margem + (i % 3) * (largBtn + gap), yLinha, largBtn, altBtn, cor);
            }
            this.baseConteudoY = topoBotoes - 3f * altBtn - 2f * gap - 14f;
        }

        if (formulario()) {
            adicionarControlesFormulario(margem, larguraUtil, gap, altBtn, altura);
        }

        float largRol = Math.max(38f, Math.min(56f, (larguraUtil - gap * 3f) * 0.16f));
        float largPag = Math.min(130f, (larguraUtil - gap * 3f - largRol * 2f) / 2f);
        float xRolarBaixo = margem + larguraUtil - largRol;
        float xRolarCima = xRolarBaixo - gap - largRol;
        painelToque.adicionar(AcaoConta.PAGINA_ANTERIOR, "< Anterior", margem, margem, largPag, altBtn);
        painelToque.adicionar(AcaoConta.PROXIMA_PAGINA, "Proxima >", margem + largPag + gap, margem, largPag, altBtn);
        painelToque.adicionar(AcaoConta.ROLAR_CIMA, "^", xRolarCima, margem, largRol, altBtn);
        painelToque.adicionar(AcaoConta.ROLAR_BAIXO, "v", xRolarBaixo, margem, largRol, altBtn);
    }

    private void adicionarControlesFormulario(float margem, float larguraUtil, float gap, float altBtn, float altura) {
        float passo = Math.max(20f, Math.min(30f, altura * 0.05f));
        float topoFormulario = baseConteudoY - passo * 3.0f;
        float baseMinima = margem + altBtn + gap * 2f;
        float espacoDisponivel = Math.max(60f, topoFormulario - baseMinima);
        float gapForm = Math.min(12f, Math.max(6f, espacoDisponivel * 0.05f));
        float altMaximaLinha = Math.max(20f, (espacoDisponivel - gapForm * 2f) / 3f);
        float altCampo = Math.min(altMaximaLinha, Math.max(30f, Math.min(44f, altura * 0.08f)));
        float altAcao = Math.min(altMaximaLinha, Math.max(28f, Math.min(40f, altura * 0.08f)));

        float larguraForm = Math.min(520f, larguraUtil);
        float yNome = topoFormulario - altCampo;
        float ySenha = yNome - gapForm - altCampo;
        float yAcoes = ySenha - gapForm - altAcao;
        if (yAcoes < baseMinima) {
            float ajuste = baseMinima - yAcoes;
            yAcoes += ajuste;
            ySenha += ajuste;
            yNome += ajuste;
        }

        String rotuloNome = "Nome (3-20): " + (campoSenha ? "" : "> ") + nome;
        String rotuloSenha = "Senha (8+): " + (campoSenha ? "> " : "") + "*".repeat(Math.min(senha.length(), 24));
        var corNome = campoSenha ? PainelToque.COR_PADRAO : PainelToque.COR_DESTAQUE;
        var corSenha = campoSenha ? PainelToque.COR_DESTAQUE : PainelToque.COR_PADRAO;

        painelToque.adicionar(AcaoConta.CAMPO_NOME, rotuloNome, margem, yNome, larguraForm, altCampo, corNome);
        painelToque.adicionar(AcaoConta.CAMPO_SENHA, rotuloSenha, margem, ySenha, larguraForm, altCampo, corSenha);

        float largAcao = (larguraForm - gap) / 2f;
        painelToque.adicionar(AcaoConta.CONFIRMAR_FORMULARIO, "Confirmar", margem, yAcoes, largAcao, altAcao, PainelToque.COR_DESTAQUE);
        painelToque.adicionar(AcaoConta.CANCELAR_FORMULARIO, "Cancelar", margem + largAcao + gap, yAcoes, largAcao, altAcao, PainelToque.COR_PERIGO);
    }

    public void executarAcao(AcaoConta acao) {
        if (acao == null) {
            return;
        }
        if (acao == AcaoConta.VOLTAR_MENU) {
            voltarAoMenuInicial();
            return;
        }
        if (conta.ocupado()) {
            return;
        }
        avisoConfiguracao = "";
        switch (acao) {
            case ENTRAR -> abrirFormulario("LOGIN", false);
            case CADASTRAR -> abrirFormulario("CADASTRO", false);
            case CAMPO_NOME -> {
                if (formulario()) {
                    campoSenha = false;
                    ignorarDigitacao = false;
                    definirTecladoVirtual(true);
                    atualizarLayoutToque(larguraTela, alturaTela);
                }
            }
            case CAMPO_SENHA -> {
                if (formulario()) {
                    campoSenha = true;
                    ignorarDigitacao = false;
                    definirTecladoVirtual(true);
                    atualizarLayoutToque(larguraTela, alturaTela);
                }
            }
            case CONFIRMAR_FORMULARIO -> {
                if (formulario()) {
                    enviarFormulario();
                }
            }
            case CANCELAR_FORMULARIO -> encerrarFormulario();
            case HISTORICO -> abrirHistorico();
            case RANKING -> abrirRanking();
            case LOCAL -> abrirLocal();
            case SAIR -> sairDaConta();
            case SERVIDOR -> jogo.configurarServidor(mensagem -> avisoConfiguracao = mensagem);
            case ATUALIZAR -> {
                if (formulario()) {
                    encerrarFormulario();
                }
                atualizarConsultaAtual();
            }
            case PAGINA_ANTERIOR -> {
                if (formulario()) {
                    encerrarFormulario();
                }
                voltarPaginaHistorico();
            }
            case PROXIMA_PAGINA -> {
                if (formulario()) {
                    encerrarFormulario();
                }
                avancarPaginaHistorico();
            }
            case ROLAR_CIMA -> {
                if (formulario()) {
                    encerrarFormulario();
                }
                rolarLista(-1);
            }
            case ROLAR_BAIXO -> {
                if (formulario()) {
                    encerrarFormulario();
                }
                rolarLista(1);
            }
            case VOLTAR_MENU -> voltarAoMenuInicial();
        }
    }

    public void executarAcaoConta(AcaoConta acao) {
        executarAcao(acao);
    }

    public void setMedidorTexto(MedidorTexto medidorTexto) {
        this.medidorTextoCustomizado = medidorTexto;
    }

    public PainelToque<AcaoConta> getPainelToque() {
        return painelToque;
    }

    public ControleToque<AcaoConta> getControleToque() {
        return controleToque;
    }

    public InputMultiplexer getEntradaCombinada() {
        return entradaCombinada;
    }

    public String getModo() {
        return modo;
    }

    public boolean isTecladoVirtualVisivel() {
        return tecladoVirtualVisivel;
    }

    public boolean isCampoSenhaFocado() {
        return campoSenha;
    }

    public int getIndiceTopoLista() {
        return indiceTopoLista;
    }

    public LayoutListaConta getLayoutListaAtual() {
        return calcularLayoutLista();
    }

    public boolean rolarLista(int delta) {
        if (formulario() || conta.ocupado() || delta == 0) {
            return false;
        }
        LayoutListaConta antes = calcularLayoutLista();
        if (antes.totalItens() == 0) {
            return false;
        }
        float margem = calcularMargem(larguraTela, alturaTela);
        float larguraTexto = calcularLarguraTexto(larguraTela, margem);
        int maxIndice = calcularMaxIndiceTopo(
                conta.linhas(), larguraTexto, antes.topoListaY() - antes.limiteInferiorY());
        int novoIndice = Math.max(0, Math.min(maxIndice, indiceTopoLista + delta));
        if (novoIndice == indiceTopoLista) {
            return false;
        }
        indiceTopoLista = novoIndice;
        return true;
    }

    public boolean processarTecla(int tecla) {
        return pressionar(tecla);
    }

    static float medirAlturaEstimada(String texto, float larguraMaxima) {
        if (texto == null || texto.isEmpty()) {
            return 0f;
        }
        int maxCharsPorLinha = Math.max(1, (int) Math.floor(Math.max(1f, larguraMaxima) / LARGURA_CARACTERE_PADRAO));
        int totalLinhas = 0;
        String[] paragrafos = texto.split("\\r?\\n", -1);
        for (String paragrafo : paragrafos) {
            if (paragrafo.isEmpty()) {
                totalLinhas++;
                continue;
            }
            int larguraLinhaAtual = 0;
            int linhasParagrafo = 1;
            String[] palavras = paragrafo.split(" ", -1);
            for (String palavra : palavras) {
                int tamPalavra = palavra.length();
                if (larguraLinhaAtual == 0) {
                    if (tamPalavra <= maxCharsPorLinha) {
                        larguraLinhaAtual = tamPalavra;
                    } else {
                        int extras = (tamPalavra - 1) / maxCharsPorLinha;
                        linhasParagrafo += extras;
                        larguraLinhaAtual = tamPalavra - extras * maxCharsPorLinha;
                    }
                } else if (larguraLinhaAtual + 1 + tamPalavra <= maxCharsPorLinha) {
                    larguraLinhaAtual += 1 + tamPalavra;
                } else {
                    linhasParagrafo++;
                    if (tamPalavra <= maxCharsPorLinha) {
                        larguraLinhaAtual = tamPalavra;
                    } else {
                        int extras = (tamPalavra - 1) / maxCharsPorLinha;
                        linhasParagrafo += extras;
                        larguraLinhaAtual = tamPalavra - extras * maxCharsPorLinha;
                    }
                }
            }
            totalLinhas += linhasParagrafo;
        }
        return Math.max(ALTURA_LINHA_PADRAO, totalLinhas * ALTURA_LINHA_PADRAO);
    }

    private float calcularMargem(float largura, float altura) {
        return Math.max(10f, Math.min(28f, Math.min(largura, altura) * 0.03f));
    }

    private float calcularAlturaBotao(float altura) {
        return Math.max(28f, Math.min(36f, altura * 0.08f));
    }

    private float calcularLarguraTexto(float largura, float margem) {
        return Math.max(180f, largura - 2f * margem);
    }

    private float medirAlturaTexto(String texto, float larguraMaxima) {
        if (texto == null || texto.isEmpty()) {
            return 0f;
        }
        if (medidorTextoCustomizado != null) {
            return Math.max(0f, medidorTextoCustomizado.medirAltura(texto, larguraMaxima));
        }
        if (fonte != null) {
            layoutMedicao.setText(fonte, texto, Color.WHITE, larguraMaxima, Align.left, true);
            return Math.max(fonte.getLineHeight(), layoutMedicao.height + Math.abs(fonte.getDescent()));
        }
        return medirAlturaEstimada(texto, larguraMaxima);
    }

    private float medirAlturaItem(String linha, float larguraTexto) {
        float alturaMinima = fonte != null ? Math.max(ALTURA_MINIMA_LINHA, fonte.getLineHeight()) : ALTURA_MINIMA_LINHA;
        return Math.max(alturaMinima, medirAlturaTexto(linha, larguraTexto));
    }

    private void sincronizarLista(List<String> linhas) {
        if (!linhas.equals(ultimasLinhasObservadas)) {
            ultimasLinhasObservadas = List.copyOf(linhas);
            indiceTopoLista = 0;
        }
    }

    private boolean cabeTodosItens(List<String> linhas, float larguraTexto, float topoListaY, float limiteInferiorY) {
        float topoAtual = topoListaY;
        for (int i = 0; i < linhas.size(); i++) {
            float alturaItem = medirAlturaItem(linhas.get(i), larguraTexto);
            float baseItem = topoAtual - alturaItem;
            if (baseItem < limiteInferiorY - 0.01f) {
                return false;
            }
            topoAtual = baseItem - ESPACAMENTO_ENTRE_ITENS;
        }
        return true;
    }

    private int calcularMaxIndiceTopo(List<String> linhas, float larguraTexto, float alturaDisponivel) {
        int total = linhas.size();
        if (total <= 1 || alturaDisponivel <= 0f) {
            return Math.max(0, total - 1);
        }
        float alturaAcumulada = 0f;
        int primeiroQueCabe = total - 1;
        for (int i = total - 1; i >= 0; i--) {
            float alturaItem = medirAlturaItem(linhas.get(i), larguraTexto);
            float adicional = (i == total - 1) ? alturaItem : (alturaItem + ESPACAMENTO_ENTRE_ITENS);
            if (alturaAcumulada + adicional <= alturaDisponivel) {
                alturaAcumulada += adicional;
                primeiroQueCabe = i;
            } else {
                break;
            }
        }
        return primeiroQueCabe;
    }

    private LayoutListaConta calcularLayoutLista() {
        float margem = calcularMargem(larguraTela, alturaTela);
        float larguraTexto = calcularLarguraTexto(larguraTela, margem);
        float altBtn = calcularAlturaBotao(alturaTela);
        float topoBarraInferior = margem + altBtn;

        String mensagem = conta.mensagem();
        float alturaMensagem = (mensagem == null || mensagem.isEmpty())
                ? 0f
                : Math.max(ALTURA_MINIMA_LINHA, medirAlturaTexto(mensagem, larguraTexto));
        float mensagemTopoY = baseConteudoY;
        float mensagemBaseY = mensagemTopoY - alturaMensagem;
        float topoListaY = alturaMensagem > 0f
                ? mensagemBaseY - ESPACAMENTO_POS_MENSAGEM
                : baseConteudoY;

        List<String> linhas = conta.linhas();
        sincronizarLista(linhas);
        int total = linhas.size();

        float limiteBase = topoBarraInferior + MARGEM_ACIMA_BARRA_INFERIOR;
        if (total == 0) {
            indiceTopoLista = 0;
            return new LayoutListaConta(
                    List.of(), mensagemTopoY, mensagemBaseY, 0f, "",
                    topoListaY, limiteBase, 0, 0, false, false);
        }

        boolean cabeTudoSemRolagem = cabeTodosItens(linhas, larguraTexto, topoListaY, limiteBase);
        float limiteInferiorY = cabeTudoSemRolagem
                ? limiteBase
                : topoBarraInferior + ALTURA_FAIXA_INDICADOR;
        float indicadorY = cabeTudoSemRolagem
                ? 0f
                : topoBarraInferior + OFFSET_INDICADOR_Y;

        int maxIndiceTopo = calcularMaxIndiceTopo(linhas, larguraTexto, topoListaY - limiteInferiorY);
        indiceTopoLista = Math.max(0, Math.min(indiceTopoLista, maxIndiceTopo));

        List<ItemListaVisivel> visiveis = new ArrayList<>();
        float topoAtual = topoListaY;
        for (int i = indiceTopoLista; i < total; i++) {
            String linha = linhas.get(i);
            float alturaItem = medirAlturaItem(linha, larguraTexto);
            float baseItem = topoAtual - alturaItem;
            if (baseItem < limiteInferiorY - 0.01f) {
                break;
            }
            visiveis.add(new ItemListaVisivel(i, linha, topoAtual, baseItem, alturaItem));
            topoAtual = baseItem - ESPACAMENTO_ENTRE_ITENS;
        }

        boolean podeRolarCima = indiceTopoLista > 0;
        boolean podeRolarBaixo = !visiveis.isEmpty()
                ? visiveis.get(visiveis.size() - 1).indice() + 1 < total
                : indiceTopoLista < total;

        String textoIndicador = "";
        if (!cabeTudoSemRolagem && !visiveis.isEmpty()) {
            int primeiro = visiveis.get(0).indice() + 1;
            int ultimo = visiveis.get(visiveis.size() - 1).indice() + 1;
            textoIndicador = "Exibindo " + primeiro + "-" + ultimo + " de " + total;
        }

        return new LayoutListaConta(
                visiveis, mensagemTopoY, mensagemBaseY, indicadorY, textoIndicador,
                topoListaY, limiteInferiorY, indiceTopoLista, total, podeRolarCima, podeRolarBaixo);
    }

    private void cancelarArrasteLista() {
        arrastandoLista = false;
        ponteiroArraste = -1;
        acumuladorArrasteY = 0f;
    }

    private boolean formulario() { return modo.equals("LOGIN") || modo.equals("CADASTRO"); }

    private void definirTecladoVirtual(boolean visivel) {
        this.tecladoVirtualVisivel = visivel;
        if (Gdx.input != null) {
            Gdx.input.setOnscreenKeyboardVisible(visivel);
        }
    }

    private void abrirFormulario(String novoModo, boolean viaTeclado) {
        cancelarArrasteLista();
        boolean mudouModo = !novoModo.equals(modo);
        modo = novoModo;
        if (mudouModo) {
            campoSenha = false;
            senha = "";
        }
        ignorarDigitacao = viaTeclado;
        definirTecladoVirtual(true);
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void limparEstadoFormulario() {
        senha = "";
        campoSenha = false;
        ignorarDigitacao = false;
        if (formulario()) {
            modo = "MENU";
        }
        definirTecladoVirtual(false);
    }

    private void encerrarFormulario() {
        limparEstadoFormulario();
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void enviarFormulario() {
        if (modo.equals("LOGIN")) {
            conta.entrar(nome, senha);
        } else if (modo.equals("CADASTRO")) {
            conta.cadastrar(nome, senha);
        }
        senha = "";
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void abrirHistorico() {
        limparEstadoFormulario();
        cancelarArrasteLista();
        indiceTopoLista = 0;
        modo = "HISTORICO";
        conta.historico(0);
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void abrirRanking() {
        limparEstadoFormulario();
        cancelarArrasteLista();
        indiceTopoLista = 0;
        modo = "RANKING";
        conta.ranking();
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void abrirLocal() {
        limparEstadoFormulario();
        cancelarArrasteLista();
        indiceTopoLista = 0;
        modo = "LOCAL";
        conta.local();
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void sairDaConta() {
        limparEstadoFormulario();
        cancelarArrasteLista();
        indiceTopoLista = 0;
        conta.sair();
        modo = "MENU";
        atualizarLayoutToque(larguraTela, alturaTela);
    }

    private void atualizarConsultaAtual() {
        cancelarArrasteLista();
        indiceTopoLista = 0;
        if (modo.equals("HISTORICO")) conta.historico(conta.pagina());
        else if (modo.equals("RANKING")) conta.ranking();
        else if (modo.equals("LOCAL")) conta.local();
    }

    private void avancarPaginaHistorico() {
        if (modo.equals("HISTORICO") && conta.pagina() + 1 < conta.totalPaginas()) {
            cancelarArrasteLista();
            indiceTopoLista = 0;
            conta.historico(conta.pagina() + 1);
        }
    }

    private void voltarPaginaHistorico() {
        if (modo.equals("HISTORICO") && conta.pagina() > 0) {
            cancelarArrasteLista();
            indiceTopoLista = 0;
            conta.historico(conta.pagina() - 1);
        }
    }

    private void voltarAoMenuInicial() {
        cancelarArrasteLista();
        senha = "";
        ignorarDigitacao = false;
        definirTecladoVirtual(false);
        jogo.abrirTelaInicio();
    }

    private boolean pressionar(int tecla) {
        if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) {
            voltarAoMenuInicial();
            return true;
        }
        if (conta.ocupado()) return true;
        if (formulario()) {
            if (tecla == Input.Keys.TAB) {
                campoSenha = !campoSenha;
                atualizarLayoutToque(larguraTela, alturaTela);
            }
            if (tecla == Input.Keys.ENTER) {
                enviarFormulario();
            }
            if (tecla == Input.Keys.F1) {
                encerrarFormulario();
            }
            return true;
        }
        switch (tecla) {
            case Input.Keys.L -> abrirFormulario("LOGIN", true);
            case Input.Keys.C -> abrirFormulario("CADASTRO", true);
            case Input.Keys.H -> abrirHistorico();
            case Input.Keys.R -> abrirRanking();
            case Input.Keys.O -> abrirLocal();
            case Input.Keys.S -> sairDaConta();
            case Input.Keys.T -> atualizarConsultaAtual();
            case Input.Keys.RIGHT -> avancarPaginaHistorico();
            case Input.Keys.LEFT -> voltarPaginaHistorico();
            case Input.Keys.UP -> rolarLista(-1);
            case Input.Keys.DOWN -> rolarLista(1);
            default -> { return false; }
        }
        return true;
    }
    @Override public void show() {
        if (Gdx.graphics != null) {
            atualizarLayoutToque(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            if (shapeRenderer == null) shapeRenderer = new ShapeRenderer();
            if (batch == null) batch = new SpriteBatch();
            if (fonte == null) fonte = ArteInterface.fonte(32);
        }
        if (Gdx.input != null) {
            Gdx.input.setCatchKey(Input.Keys.BACK, true);
            Gdx.input.setInputProcessor(entradaCombinada);
        }
    }
    @Override public void resize(int largura, int altura) {
        atualizarLayoutToque(largura, altura);
        if (!formulario()) {
            calcularLayoutLista();
        }
    }
    @Override public void pause() {
        cancelarArrasteLista();
        definirTecladoVirtual(false);
    }
    @Override public void render(float delta) {
        ScreenUtils.clear(.05f, .07f, .16f, 1);
        float larguraAtual = Gdx.graphics.getWidth();
        float alturaAtual = Gdx.graphics.getHeight();
        if (larguraAtual != larguraTela || alturaAtual != alturaTela) {
            atualizarLayoutToque(larguraAtual, alturaAtual);
        }

        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);
        shapeRenderer.updateMatrices();
        batch.getProjectionMatrix().setToOrtho2D(0, 0, larguraTela, alturaTela);

        float margem = calcularMargem(larguraTela, alturaTela);
        float larguraTexto = calcularLarguraTexto(larguraTela, margem);

        VisualMarte.fundo(shapeRenderer, larguraTela, alturaTela, 0, false);
        batch.begin();
        fonte.setColor(VisualMarte.TEXTO);
        fonte.draw(batch, "CONTA E RESULTADOS | " + conta.nome(), margem, alturaTela - margem, larguraTexto, Align.left, false);
        if (formulario()) {
            String mensagem = conta.mensagem();
            fonte.draw(batch, mensagem, margem, baseConteudoY, larguraTexto, Align.left, true);
            float alturaMensagem = (mensagem == null || mensagem.isEmpty())
                    ? 0f
                    : Math.max(ALTURA_MINIMA_LINHA, medirAlturaTexto(mensagem, larguraTexto));
            float y = baseConteudoY - alturaMensagem - ESPACAMENTO_POS_MENSAGEM;
            fonte.draw(batch, modo + " | Toque nos campos ou use TAB / ENTER / F1", margem, y, larguraTexto, Align.left, true);
        } else {
            LayoutListaConta layoutLista = calcularLayoutLista();
            fonte.draw(batch, avisoConfiguracao.isEmpty() ? conta.mensagem() : avisoConfiguracao,
                    margem, layoutLista.mensagemTopoY(), larguraTexto, Align.left, true);
            for (ItemListaVisivel item : layoutLista.itens()) {
                fonte.draw(batch, item.texto(), margem, item.topoY(), larguraTexto, Align.left, true);
            }
            if (!layoutLista.textoIndicador().isEmpty()) {
                fonte.draw(batch, layoutLista.textoIndicador(), margem, layoutLista.indicadorY(), larguraTexto, Align.left, false);
            }
        }
        batch.end();
        painelToque.desenhar(shapeRenderer, batch, fonte);
    }
    @Override public void hide() {
        cancelarArrasteLista();
        senha = "";
        ignorarDigitacao = false;
        definirTecladoVirtual(false);
        if (Gdx.input != null && Gdx.input.getInputProcessor() == entradaCombinada) {
            Gdx.input.setInputProcessor(null);
        }
    }
    @Override public void dispose() {
        hide();
        if (shapeRenderer != null) { shapeRenderer.dispose(); shapeRenderer = null; }
        if (batch != null) { batch.dispose(); batch = null; }
        if (fonte != null) { fonte.dispose(); fonte = null; }
    }
}
