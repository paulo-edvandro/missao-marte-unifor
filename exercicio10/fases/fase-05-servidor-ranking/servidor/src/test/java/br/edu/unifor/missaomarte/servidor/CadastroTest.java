package br.edu.unifor.missaomarte.servidor;

import br.edu.unifor.missaomarte.servidor.usuario.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.Instant;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CadastroTest extends ApiTestBase {
    @Autowired PasswordEncoder senhas;
    @Test void cadastraSemExporSenhaEUsaSal() throws Exception {
        cadastrar("Paulo");
        cadastrar("Outro");
        var a = usuarios.findByNomeNormalizado("paulo").orElseThrow();
        var b = usuarios.findByNomeNormalizado("outro").orElseThrow();
        assertTrue(senhas.matches("senha-ficticia-123", a.getHashSenha()));
        assertNotEquals("senha-ficticia-123", a.getHashSenha());
        assertNotEquals(a.getHashSenha(), b.getHashSenha());
        mvc.perform(post("/api/usuarios").contentType("application/json")
                .content(credenciais("Novo", "senha-ficticia-123")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nome").value("Novo"))
                .andExpect(jsonPath("$.senha").doesNotExist()).andExpect(jsonPath("$.hashSenha").doesNotExist())
                .andExpect(jsonPath("$.nomeNormalizado").doesNotExist());
    }
    @Test void duplicadoIgnoraCaixa() throws Exception {
        cadastrar("Paulo");
        mvc.perform(post("/api/usuarios").contentType("application/json").content(credenciais("PAULO", "senha-ficticia-123")))
                .andExpect(status().isConflict()).andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.detail").value("Nome ja cadastrado."));
        assertEquals(1, usuarios.count());
    }
    @Test void cadastrosConcorrentesResultamEm201E409() throws Exception {
        var executor = java.util.concurrent.Executors.newFixedThreadPool(2);
        var inicio = new java.util.concurrent.CountDownLatch(1);
        try {
            java.util.concurrent.Callable<Integer> cadastrar = () -> {
                inicio.await();
                return mvc.perform(post("/api/usuarios").contentType("application/json")
                        .content(credenciais("Concorrente", "senha-ficticia-123")))
                        .andReturn().getResponse().getStatus();
            };
            var primeiro = executor.submit(cadastrar);
            var segundo = executor.submit(cadastrar);
            inicio.countDown();
            var codigos = new java.util.ArrayList<>(java.util.List.of(
                    primeiro.get(20, java.util.concurrent.TimeUnit.SECONDS),
                    segundo.get(20, java.util.concurrent.TimeUnit.SECONDS)));
            java.util.Collections.sort(codigos);
            assertEquals(java.util.List.of(201, 409), codigos);
            assertEquals(1, usuarios.count());
        } finally { executor.shutdownNow(); }
    }
    @Test void constraintImpedeDuplicadoSemConsultaPrevia() {
        usuarios.saveAndFlush(new Usuario("Paulo", "hash-ficticio", Instant.now()));
        assertThrows(DataIntegrityViolationException.class,
                () -> usuarios.saveAndFlush(new Usuario("PAULO", "hash-ficticio", Instant.now())));
        assertEquals(1, usuarios.count());
    }
    @ParameterizedTest @ValueSource(strings = {"ab", "abcdefghijklmnopqrstu", "Pa ulo", "João", "abc!", ""})
    void rejeitaNomesInvalidos(String nome) throws Exception {
        mvc.perform(post("/api/usuarios").contentType("application/json").content(credenciais(nome, "senha-ficticia-123")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.nome").exists());
    }
    static Stream<Arguments> senhas() {
        return Stream.of(Arguments.of("1234567",400), Arguments.of("a".repeat(72),201),
                Arguments.of("a".repeat(73),400), Arguments.of("é".repeat(36),201),
                Arguments.of("é".repeat(37),400), Arguments.of("😀".repeat(8),201),
                Arguments.of("😀".repeat(7),400));
    }
    @ParameterizedTest @MethodSource("senhas")
    void verificaCaracteresEBytes(String senha, int esperado) throws Exception {
        mvc.perform(post("/api/usuarios").contentType("application/json").content(credenciais("Usuario", senha)))
                .andExpect(status().is(esperado));
    }
    @ParameterizedTest @ValueSource(strings = {"{}", "{\"nome\":\"Paulo\"}", "{\"senha\":\"12345678\"}",
            "{\"nome\":null,\"senha\":null}", "{", "{\"nome\":42,\"senha\":12345678}"})
    void errosDeEntradaSaoProblemDetail(String corpo) throws Exception {
        mvc.perform(post("/api/usuarios").contentType("application/json").content(corpo))
                .andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.detail").exists());
    }
    @Test void credenciaisNaoVazamNoToString() {
        assertFalse(new Credenciais("Paulo", "segredo-pessoal").toString().contains("segredo-pessoal"));
    }
}
