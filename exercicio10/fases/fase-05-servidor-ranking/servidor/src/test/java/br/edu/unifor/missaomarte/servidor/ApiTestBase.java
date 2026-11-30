package br.edu.unifor.missaomarte.servidor;

import br.edu.unifor.missaomarte.servidor.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.*;
import org.springframework.boot.webmvc.test.autoconfigure.*;
import org.springframework.context.annotation.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import java.time.*;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE, printOnlyOnFailure = false)
@ActiveProfiles("test")
@Import(ApiTestBase.TempoTeste.class)
abstract class ApiTestBase {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired br.edu.unifor.missaomarte.servidor.partida.PartidaRepository partidas;
    @BeforeEach void limparBanco() { partidas.deleteAll(); usuarios.deleteAll(); }
    @TestConfiguration
    static class TempoTeste {
        @Bean @Primary Clock tempoFixo() {
            return Clock.fixed(Instant.parse("2026-11-28T12:00:00Z"), ZoneOffset.UTC);
        }
    }
    String credenciais(String nome, String senha) {
        return json.writeValueAsString(Map.of("nome", nome, "senha", senha));
    }
    long cadastrar(String nome) throws Exception {
        var resposta = mvc.perform(post("/api/usuarios").contentType("application/json")
                .content(credenciais(nome, "senha-ficticia-123"))).andExpect(status().isCreated()).andReturn();
        return json.readTree(resposta.getResponse().getContentAsString()).get("id").asLong();
    }
    String token(String nome) throws Exception {
        var resposta = mvc.perform(post("/api/auth/login").contentType("application/json")
                .content(credenciais(nome, "senha-ficticia-123"))).andExpect(status().isOk()).andReturn();
        return json.readTree(resposta.getResponse().getContentAsString()).get("token").asText();
    }
}
