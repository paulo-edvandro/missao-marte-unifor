package missaomarte.online;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import missaomarte.aplicacao.*;
import missaomarte.aplicacao.online.*;
import missaomarte.dominio.*;
import missaomarte.ranking.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static missaomarte.aplicacao.online.ServicoOnline.*;

class ContaOnlineTest {
    static class Api implements ServicoOnline {
        CompletableFuture<Sessao> login = new CompletableFuture<>();
        CompletableFuture<Void> envio = new CompletableFuture<>();
        CompletableFuture<Historico> historico = new CompletableFuture<>();
        int envios; Resultado resultado;
        public CompletableFuture<Void> cadastrar(String n,String s){return CompletableFuture.completedFuture(null);}
        public CompletableFuture<Sessao> entrar(String n,String s){return login;}
        public CompletableFuture<Void> enviar(Sessao s,Resultado r){envios++;resultado=r;return envio;}
        public CompletableFuture<Historico> historico(Sessao s,int p){return historico;}
        public CompletableFuture<List<String>> ranking(Sessao s){return CompletableFuture.completedFuture(List.of());}
    }
    Api api=new Api();
    Queue<Runnable> ui=new ArrayDeque<>();
    List<RegistroRanking> registros=new ArrayList<>();
    RepositorioRanking local=new RepositorioRanking(){
        public void salvar(RegistroRanking r){registros.add(r);}
        public List<RegistroRanking> melhores(int n){return List.copyOf(registros);}
        public void limpar(){registros.clear();}
    };
    ContaOnline conta=new ContaOnline(api,ui::add,local);
    void drenar(){while(!ui.isEmpty())ui.remove().run();}
    void entrar(){conta.entrar("Paulo","senha-ficticia");api.login.complete(new Sessao("Paulo","token",Instant.now().plusSeconds(1000)));drenar();}
    SessaoPartida partida(){Missao m=new Missao(new Nave(2),3);m.adicionarPassageiro(new Passageiro("Ana",1,0,10));return new SessaoPartida(m,Dificuldade.MEDIO,new Random(1),()->0L);}
    void vencer(SessaoPartida p){p.executar(Acao.DIREITA);p.executar(Acao.EMBARCAR);p.executar(Acao.ESQUERDA);assertEquals(Situacao.VITORIA,p.getSituacao());}
    @Test void callbackSoAlteraEstadoNaThreadDaInterface(){
        conta.entrar("Paulo","senha-ficticia");api.login.complete(new Sessao("Paulo","x",Instant.MAX));
        assertTrue(conta.ocupado());assertEquals("Convidado",conta.nome());drenar();assertEquals("Paulo",conta.nome());
    }
    @Test void loginAntigoNaoRestauraSessaoAposSair(){conta.entrar("Paulo","senha");conta.sair();api.login.complete(new Sessao("Paulo","x",Instant.MAX));drenar();assertEquals("Convidado",conta.nome());}
    @Test void vitoriaEnviadaUmaVezMesmoComCallbacksRepetidos(){entrar();var p=partida();conta.iniciar(p);vencer(p);conta.finalizar(p);conta.finalizar(p);assertEquals(1,api.envios);assertEquals(1,registros.size());assertTrue(conta.envio(p).contains("Enviando"));api.envio.complete(null);drenar();conta.finalizar(p);assertEquals(1,api.envios);assertEquals("VITORIA",api.resultado.resultado());assertTrue(conta.envio(p).contains("enviado"));}
    @Test void abandonoNaoEnviaNemSalvaRanking(){entrar();var p=partida();conta.iniciar(p);p.executar(Acao.ABANDONAR);conta.finalizar(p);assertEquals(0,api.envios);assertTrue(registros.isEmpty());}
    @Test void emAndamentoNaoEnvia(){entrar();var p=partida();conta.iniciar(p);conta.finalizar(p);assertEquals(0,api.envios);vencer(p);conta.finalizar(p);assertEquals(1,api.envios);}
    @Test void derrotaTambemEnvia(){entrar();var p=partida();conta.iniciar(p);for(int i=0;i<20;i++)p.executar(Acao.CIMA);assertEquals(Situacao.DERROTA,p.getSituacao());conta.finalizar(p);assertEquals(1,api.envios);assertEquals("DERROTA",api.resultado.resultado());assertTrue(registros.isEmpty());}
    @Test void convidadoMantemJogoERankingLocal(){var p=partida();conta.iniciar(p);vencer(p);conta.finalizar(p);conta.local();assertEquals(0,api.envios);assertEquals(1,conta.linhas().size());assertTrue(conta.linhas().get(0).contains("Convidado"));}
    @Test void loginPosteriorNaoApropriaPartidaDeConvidado(){var p=partida();conta.iniciar(p);entrar();vencer(p);conta.finalizar(p);assertEquals(0,api.envios);}
    @Test void falhaIncertaNaoRepetePostNemAlteraResultado(){entrar();var p=partida();conta.iniciar(p);vencer(p);conta.finalizar(p);api.envio.completeExceptionally(new FalhaOnline(FalhaOnline.Tipo.REDE,"Tempo esgotado."));drenar();conta.finalizar(p);assertEquals(1,api.envios);assertEquals(Situacao.VITORIA,p.getSituacao());assertTrue(conta.envio(p).contains("Sem reenvio"));}
    @Test void sessaoExpiradaRetornaAoConvidado(){entrar();conta.historico(0);api.historico.completeExceptionally(new FalhaOnline(FalhaOnline.Tipo.SESSAO,"Sessao expirada."));drenar();assertEquals("Convidado",conta.nome());assertFalse(conta.ocupado());}
    @Test void consultaPodeSerRepetidaDepoisDeFalha(){entrar();conta.historico(0);api.historico.completeExceptionally(new FalhaOnline(FalhaOnline.Tipo.REDE,"Offline."));drenar();api.historico=CompletableFuture.completedFuture(new Historico(List.of("partida"),0,1));conta.historico(0);drenar();assertEquals(List.of("partida"),conta.linhas());}
    @Test void erroLocalNaoImpedeEnvioOnline(){
        ContaOnline c=new ContaOnline(api,ui::add,new RepositorioRanking(){public void salvar(RegistroRanking r){throw new IllegalStateException();}public List<RegistroRanking> melhores(int n){throw new IllegalStateException();}public void limpar(){}});
        c.entrar("Paulo","senha");api.login.complete(new Sessao("Paulo","x",Instant.MAX));drenar();var p=partida();c.iniciar(p);vencer(p);c.finalizar(p);assertEquals(1,api.envios);assertTrue(c.envio(p).contains("local indisponivel"));
    }
}