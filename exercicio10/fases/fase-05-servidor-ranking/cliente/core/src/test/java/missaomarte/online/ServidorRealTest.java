package missaomarte.online;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.ApplicationAdapter;
import java.util.*;
import java.util.concurrent.*;
import missaomarte.aplicacao.*;
import missaomarte.aplicacao.online.*;
import missaomarte.dominio.*;
import missaomarte.infra.online.*;
import missaomarte.ranking.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.*;

/** Opt-in: servidor isolado iniciado pelo script; usa o transporte real libGDX, sem OpenGL. */
@EnabledIfEnvironmentVariable(named="MISSAOMARTE_TEST_API",matches="http://127\\.0\\.0\\.1:[0-9]+")
class ServidorRealTest {
    @Test void cadastroLoginPartidaEnvioHistoricoRanking() throws Exception {
        CountDownLatch iniciado=new CountDownLatch(1), encerrado=new CountDownLatch(1);
        var app=new HeadlessApplication(new ApplicationAdapter(){
            @Override public void create(){iniciado.countDown();}
            @Override public void dispose(){encerrado.countDown();}
        },new HeadlessApplicationConfiguration());
        try {
            assertTrue(iniciado.await(5,TimeUnit.SECONDS));
            var api=new ApiHttp(System.getenv("MISSAOMARTE_TEST_API"),new TransporteGdx());
            String nome="Teste"+UUID.randomUUID().toString().replace("-", "").substring(0,12);
            api.cadastrar(nome,"senha-ficticia-123").get(15,TimeUnit.SECONDS);
            var sessao=api.entrar(nome,"senha-ficticia-123").get(15,TimeUnit.SECONDS);
            Missao missao=new Missao(new Nave(2),3);missao.adicionarPassageiro(new Passageiro("Ana",1,0,10));
            var partida=new SessaoPartida(missao,Dificuldade.MEDIO,new Random(1),()->0L);
            partida.executar(Acao.DIREITA);partida.executar(Acao.EMBARCAR);partida.executar(Acao.ESQUERDA);
            assertEquals(Situacao.VITORIA,partida.getSituacao());
            api.enviar(sessao,new ServicoOnline.Resultado(partida.getDificuldade().name(),partida.getSituacao().name(),partida.getPontos(),partida.getDuracaoSegundos(),partida.getMovimentos())).get(15,TimeUnit.SECONDS);
            var historico=api.historico(sessao,0).get(15,TimeUnit.SECONDS);
            assertEquals(1,historico.linhas().size());assertTrue(historico.linhas().get(0).contains("28 pts"));
            assertTrue(api.ranking(sessao).get(15,TimeUnit.SECONDS).stream().anyMatch(l->l.contains(nome)));
        } finally {app.exit(); assertTrue(encerrado.await(5,TimeUnit.SECONDS));}
    }
}