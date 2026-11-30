package br.edu.unifor.missaomarte.servidor;

import br.edu.unifor.missaomarte.servidor.auth.LoginResposta;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import javax.crypto.spec.SecretKeySpec;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AutenticacaoTest extends ApiTestBase {
    @Autowired JwtEncoder emissor;
    @Autowired JwtDecoder decoder;
    @Autowired Clock relogio;
    @Test void loginEmiteTokenComDuasHorasESemSenha() throws Exception {
        long id = cadastrar("Paulo");
        var resposta = mvc.perform(post("/api/auth/login").contentType("application/json")
                .content(credenciais("PAULO", "senha-ficticia-123"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer")).andExpect(jsonPath("$.senha").doesNotExist()).andReturn();
        var body = json.readTree(resposta.getResponse().getContentAsString());
        var jwt = decoder.decode(body.get("token").asText());
        assertEquals(Long.toString(id), jwt.getSubject());
        assertEquals(Duration.ofHours(2), Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()));
        assertFalse(jwt.getClaims().containsKey("senha"));
        assertEquals("HS256", jwt.getHeaders().get("alg"));
        assertFalse(new LoginResposta("token-sensivel", "Bearer", relogio.instant()).toString().contains("token-sensivel"));
        mvc.perform(get("/rota-inexistente").header("Authorization", "Bearer " + body.get("token").asText()))
                .andExpect(status().isNotFound());
    }
    @Test void credenciaisErradasTemMesmaResposta() throws Exception {
        cadastrar("Paulo");
        String a = mvc.perform(post("/api/auth/login").contentType("application/json")
                .content(credenciais("Paulo", "senha-errada"))).andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
        String b = mvc.perform(post("/api/auth/login").contentType("application/json")
                .content(credenciais("Ausente", "senha-errada"))).andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
        assertEquals(a,b);
    }
    @Test void loginSemCamposEh400() throws Exception {
        mvc.perform(post("/api/auth/login").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
    }
    @Test void protegePorPadraoESaudePublica() throws Exception {
        mvc.perform(get("/api/saude")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ok"));
        mvc.perform(get("/api/ranking")).andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json")).andExpect(jsonPath("$.status").value(401));
        mvc.perform(get("/error")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/saude")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
    }
    @Test void tokenMalformadoExpiradoEAssinaturaIncorretaSao401() throws Exception {
        var errado = new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(new byte[32], "HmacSHA256")));
        for (String token : new String[]{"invalido", emitir(emissor, relogio.instant().minusSeconds(1)),
                emitir(errado, relogio.instant().plusSeconds(600))}) {
            mvc.perform(get("/api/ranking").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401))
                    .andExpect(header().doesNotExist("Set-Cookie"));
        }
    }
    @Test void subjectForaDoLongEh401() throws Exception {
        var jwt = emissor.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().issuer("missao-marte").subject("9999999999999999999")
                        .issuedAt(relogio.instant()).expiresAt(relogio.instant().plusSeconds(600)).build())).getTokenValue();
        mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isUnauthorized());
    }
    @Test void tokenSemAssinaturaEh401() throws Exception {
        var base64 = java.util.Base64.getUrlEncoder().withoutPadding();
        String cabecalho = base64.encodeToString("{\"alg\":\"none\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String payload = base64.encodeToString("{\"sub\":\"1\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        mvc.perform(get("/api/ranking").header("Authorization", "Bearer " + cabecalho + "." + payload + "."))
                .andExpect(status().isUnauthorized());
    }
    String emitir(JwtEncoder encoder, Instant fim) {
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().issuer("missao-marte").subject("1")
                        .issuedAt(relogio.instant().minusSeconds(3600)).expiresAt(fim).build())).getTokenValue();
    }
}
