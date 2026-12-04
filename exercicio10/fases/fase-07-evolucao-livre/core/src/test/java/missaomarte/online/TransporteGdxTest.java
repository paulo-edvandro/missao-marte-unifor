package missaomarte.online;

import com.badlogic.gdx.*;
import com.badlogic.gdx.net.HttpStatus;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.*;
import missaomarte.infra.online.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransporteGdxTest {
    @Test void configuraTimeoutBloqueiaRedirectERetornaSemEsperarResposta() {
        var appAnterior=Gdx.app; var netAnterior=Gdx.net;
        Net.HttpRequest[] requisicao=new Net.HttpRequest[1];
        Net.HttpResponseListener[] callback=new Net.HttpResponseListener[1];
        try {
            Gdx.app=(Application)Proxy.newProxyInstance(getClass().getClassLoader(),new Class[]{Application.class},
                (proxy,metodo,args)->metodo.getName().equals("getType") ? Application.ApplicationType.HeadlessDesktop : null);
            Gdx.net=(Net)Proxy.newProxyInstance(getClass().getClassLoader(),new Class[]{Net.class},(proxy,metodo,args)->{
                if(metodo.getName().equals("sendHttpRequest")){requisicao[0]=(Net.HttpRequest)args[0];callback[0]=(Net.HttpResponseListener)args[1];}return null;
            });
            var f=new TransporteGdx().executar("GET","http://127.0.0.1:8080/api/ranking",Map.of("Authorization","Bearer ficticio"),null);
            assertFalse(f.isDone());assertEquals(60000,requisicao[0].getTimeOut());assertFalse(requisicao[0].getFollowRedirects());
            callback[0].failed(new java.net.SocketTimeoutException("detalhe sensivel"));
            var erro=assertThrows(CompletionException.class,f::join);
            assertFalse(erro.getCause().getMessage().contains("sensivel"));
        } finally {Gdx.app=appAnterior;Gdx.net=netAnterior;}
    }
}