package missaomarte.aplicacao.online;

import java.util.List;
import java.util.WeakHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import missaomarte.aplicacao.SessaoPartida;
import missaomarte.aplicacao.Situacao;
import missaomarte.ranking.RepositorioRanking;
import missaomarte.ranking.RegistroRanking;
import static missaomarte.aplicacao.online.ServicoOnline.*;

/** Estado usado somente na thread da interface; callbacks retornam pelo executor injetado. */
public final class ContaOnline {
    private final ServicoOnline api;
    private final Executor interfaceExecutor;
    private final RepositorioRanking rankingLocal;
    private Sessao sessao;
    private long versao;
    private boolean ocupado;
    private String mensagem = "Modo convidado. Jogo disponivel sem servidor.";
    private List<String> linhas = List.of();
    private int pagina, totalPaginas;
    private final Map<SessaoPartida, Envio> envios = new WeakHashMap<>();
    private static final class Envio {
        final Sessao dono;
        boolean finalizada;
        String mensagem = "Partida em andamento.";
        Envio(Sessao dono) { this.dono = dono; }
    }
    public ContaOnline(ServicoOnline api, Executor interfaceExecutor, RepositorioRanking rankingLocal) {
        this.api = api; this.interfaceExecutor = interfaceExecutor; this.rankingLocal = rankingLocal;
    }
    public boolean ocupado() { return ocupado; }
    public String mensagem() { return mensagem; }
    public List<String> linhas() { return linhas; }
    public String nome() { return sessao == null ? "Convidado" : sessao.nome(); }
    public int pagina() { return pagina; }
    public int totalPaginas() { return totalPaginas; }
    public void sair() {
        versao++; sessao = null; ocupado = false; linhas = List.of();
        mensagem = "Modo convidado. Sessao removida da memoria.";
    }
    public void cadastrar(String nome, String senha) {
        if (ocupado) return;
        executar(api.cadastrar(nome, senha), ignorado -> mensagem = "Cadastro realizado. Entre com nome e senha.");
    }
    public void entrar(String nome, String senha) {
        if (ocupado) return;
        executar(api.entrar(nome, senha), nova -> { sessao = nova; mensagem = "Conectado como " + nova.nome(); });
    }
    public void historico(int pagina) {
        if (ocupado || !exigirSessao()) return;
        executar(api.historico(sessao, Math.max(0, pagina)), h -> {
            linhas = h.linhas(); this.pagina = h.pagina(); totalPaginas = h.totalPaginas();
            mensagem = linhas.isEmpty() ? "Historico vazio." : "Historico - pagina " + (h.pagina() + 1);
        });
    }
    public void ranking() {
        if (ocupado || !exigirSessao()) return;
        executar(api.ranking(sessao), lista -> { linhas = lista; mensagem = "Ranking global - Top 10"; });
    }
    public void local() {
        versao++; ocupado = false;
        try {
            linhas = rankingLocal.melhores(10).stream().map(r -> r.nome() + " | " + r.pontos() + " pts").toList();
            mensagem = "Ranking local - Top 10";
        } catch (RuntimeException e) { linhas = List.of(); mensagem = "Nao foi possivel ler ranking local."; }
    }
    private boolean exigirSessao() {
        if (sessao != null) return true;
        linhas = List.of(); mensagem = "Entre para consultar dados online. O jogo continua disponivel."; return false;
    }
    private <T> void executar(CompletableFuture<T> futuro, Consumer<T> sucesso) {
        ocupado = true; linhas = List.of(); mensagem = "Carregando...";
        long pedido = ++versao;
        futuro.whenComplete((valor, erro) -> interfaceExecutor.execute(() -> {
            if (pedido != versao) return; // resposta de uma tela/sessao anterior nao sobrescreve a atual
            ocupado = false;
            if (erro == null) sucesso.accept(valor);
            else {
                FalhaOnline falha = falha(erro);
                if (falha.tipo() == FalhaOnline.Tipo.SESSAO) sessao = null;
                mensagem = falha.getMessage();
            }
        }));
    }
    public void iniciar(SessaoPartida partida) { envios.putIfAbsent(partida, new Envio(sessao)); }
    public String envio(SessaoPartida partida) {
        Envio envio = envios.get(partida);
        return envio == null ? "Sem envio online." : envio.mensagem;
    }
    public void finalizar(SessaoPartida partida) {
        Envio envio = envios.computeIfAbsent(partida, p -> new Envio(null));
        if (envio.finalizada || partida.getSituacao() == Situacao.EM_ANDAMENTO) return;
        envio.finalizada = true; // inclusive antes do primeiro callback: eventos repetidos nao duplicam
        if (partida.getSituacao() == Situacao.ABANDONO) { envio.mensagem = "Partida abortada: nao enviada."; return; }
        String local = "";
        if (partida.getSituacao() == Situacao.VITORIA && partida.getPontos() > 0) {
            try { rankingLocal.salvar(new RegistroRanking(envio.dono == null ? "Convidado" : envio.dono.nome(), partida.getPontos())); }
            catch (RuntimeException e) { local = " Ranking local indisponivel."; }
        }
        final String avisoLocal = local;
        if (envio.dono == null) { envio.mensagem = "Convidado: resultado somente local." + local; return; }
        if (envio.dono != sessao) { envio.mensagem = "Sessao alterada: resultado nao enviado." + local; return; }
        envio.mensagem = "Enviando resultado..." + local;
        Resultado resultado = new Resultado(partida.getDificuldade().name(), partida.getSituacao().name(),
                partida.getPontos(), partida.getDuracaoSegundos(), partida.getMovimentos());
        api.enviar(envio.dono, resultado).whenComplete((ignorado, erro) -> interfaceExecutor.execute(() -> {
            if (erro == null) envio.mensagem = "Resultado enviado." + avisoLocal;
            else {
                FalhaOnline falha = falha(erro);
                if (falha.tipo() == FalhaOnline.Tipo.SESSAO && sessao == envio.dono) sessao = null;
                envio.mensagem = falha.getMessage() + " Sem reenvio; consulte o historico." + avisoLocal;
            }
        }));
    }
    private static FalhaOnline falha(Throwable erro) {
        while (erro instanceof CompletionException && erro.getCause() != null) erro = erro.getCause();
        return erro instanceof FalhaOnline f ? f : new FalhaOnline(FalhaOnline.Tipo.REDE, "Falha de comunicacao.");
    }
}