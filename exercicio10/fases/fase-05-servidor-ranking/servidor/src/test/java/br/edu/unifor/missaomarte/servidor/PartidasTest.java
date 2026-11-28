package br.edu.unifor.missaomarte.servidor;

import br.edu.unifor.missaomarte.servidor.partida.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PartidasTest extends ApiTestBase {
    String acesso;
    long dono;
    @BeforeEach void jogador() throws Exception { dono = cadastrar("Paulo"); acesso = token("Paulo"); }
    Map<String,Object> corpo() {
        return new HashMap<>(Map.of("dificuldade","MEDIO","resultado","VITORIA",
                "pontuacao",80,"duracaoSegundos",45,"movimentos",20));
    }
    @ParameterizedTest @ValueSource(strings={"VITORIA","DERROTA"})
    void registraComDonoEDataDoServidor(String resultado) throws Exception {
        long outro = cadastrar("Outro");
        var corpo = corpo();
        corpo.put("resultado",resultado);
        corpo.put("usuario",Map.of("id",outro));
        corpo.put("id",999);
        corpo.put("dataHora","1900-01-01T00:00:00Z");
        mvc.perform(post("/api/partidas").header("Authorization","Bearer "+acesso)
                .contentType("application/json").content(json.writeValueAsString(corpo)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.resultado").value(resultado))
                .andExpect(jsonPath("$.dataHora").value("2026-11-28T12:00:00Z"))
                .andExpect(jsonPath("$.usuario").doesNotExist()).andExpect(jsonPath("$.hashSenha").doesNotExist());
        assertEquals(dono,partidas.findAll().get(0).getUsuario().getId());
        mvc.perform(get("/api/partidas/minhas").header("Authorization","Bearer "+token("Outro")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElementos").value(0));
    }
    @ParameterizedTest @ValueSource(strings={"dificuldade","resultado","pontuacao","duracaoSegundos","movimentos"})
    void ausenteOuNuloEh400(String campo) throws Exception {
        var corpo = corpo();
        corpo.remove(campo);
        validar(corpo,400);
        corpo.put(campo,null);
        validar(corpo,400);
    }
    static Stream<Arguments> limites() {
        return Stream.of(
                Arguments.of("pontuacao",-100001,400), Arguments.of("pontuacao",-100000,201),
                Arguments.of("pontuacao",100000,201), Arguments.of("pontuacao",100001,400),
                Arguments.of("duracaoSegundos",-1,400), Arguments.of("duracaoSegundos",0,201),
                Arguments.of("duracaoSegundos",86400,201), Arguments.of("duracaoSegundos",86401,400),
                Arguments.of("movimentos",-1,400), Arguments.of("movimentos",0,201),
                Arguments.of("movimentos",100000,201), Arguments.of("movimentos",100001,400),
                Arguments.of("pontuacao",1.5,400), Arguments.of("pontuacao","80",400),
                Arguments.of("dificuldade","EXTREMO",400), Arguments.of("dificuldade",0,400),
                Arguments.of("resultado","ABANDONO",400), Arguments.of("resultado",1,400));
    }
    @ParameterizedTest @MethodSource("limites")
    void validaLimitesETipos(String campo,Object valor,int status) throws Exception {
        var corpo=corpo(); corpo.put(campo,valor); validar(corpo,status);
    }
    void validar(Map<String,Object> corpo,int esperado) throws Exception {
        var resposta=mvc.perform(post("/api/partidas").header("Authorization","Bearer "+acesso)
                .contentType("application/json").content(json.writeValueAsString(corpo))).andExpect(status().is(esperado));
        if(esperado==400) resposta.andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }
    @Test void historicoOrdenaPaginaEIsolaDono() throws Exception {
        cadastrar("Outro");
        var usuario=usuarios.findById(dono).orElseThrow();
        var entrada=new NovaPartida(Dificuldade.FACIL,Resultado.DERROTA,-1,1,1);
        var antigo=partidas.saveAndFlush(new Partida(usuario,entrada,Instant.parse("2026-01-01T00:00:00Z")));
        var novo=partidas.saveAndFlush(new Partida(usuario,entrada,Instant.parse("2026-02-01T00:00:00Z")));
        var empate=partidas.saveAndFlush(new Partida(usuario,entrada,Instant.parse("2026-02-01T00:00:00Z")));
        mvc.perform(get("/api/partidas/minhas?pagina=0&tamanho=2").header("Authorization","Bearer "+acesso))
                .andExpect(status().isOk()).andExpect(jsonPath("$.conteudo.length()").value(2))
                .andExpect(jsonPath("$.conteudo[0].id").value(empate.getId()))
                .andExpect(jsonPath("$.conteudo[1].id").value(novo.getId()))
                .andExpect(jsonPath("$.totalElementos").value(3)).andExpect(jsonPath("$.totalPaginas").value(2));
        mvc.perform(get("/api/partidas/minhas?pagina=1&tamanho=2").header("Authorization","Bearer "+acesso))
                .andExpect(jsonPath("$.conteudo[0].id").value(antigo.getId()));
        mvc.perform(get("/api/partidas/minhas?pagina=9").header("Authorization","Bearer "+acesso))
                .andExpect(jsonPath("$.conteudo.length()").value(0));
        mvc.perform(get("/api/partidas/minhas?usuario="+dono).header("Authorization","Bearer "+token("Outro")))
                .andExpect(jsonPath("$.totalElementos").value(0));
        mvc.perform(get("/api/partidas/minhas?tamanho=50").header("Authorization","Bearer "+acesso)).andExpect(status().isOk());
    }
    @ParameterizedTest @ValueSource(strings={"pagina=-1","tamanho=0","tamanho=51","pagina=abc","tamanho=-1","pagina=999999999999"})
    void parametrosInvalidos(String query) throws Exception {
        mvc.perform(get("/api/partidas/minhas?"+query).header("Authorization","Bearer "+acesso))
                .andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }
}
