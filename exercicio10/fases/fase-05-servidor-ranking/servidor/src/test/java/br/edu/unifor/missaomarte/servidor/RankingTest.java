package br.edu.unifor.missaomarte.servidor;

import br.edu.unifor.missaomarte.servidor.partida.*;
import br.edu.unifor.missaomarte.servidor.usuario.Usuario;
import org.junit.jupiter.api.*;
import org.springframework.data.domain.PageRequest;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RankingTest extends ApiTestBase {
    String acesso;
    @BeforeEach void leitor() throws Exception { cadastrar("Leitor"); acesso=token("Leitor"); }
    Usuario jogador(String nome) { return usuarios.saveAndFlush(new Usuario(nome,"hash-ficticio",Instant.parse("2026-01-01T00:00:00Z"))); }
    Partida salvar(Usuario u,Resultado r,int pontos,int duracao,String data) {
        return partidas.saveAndFlush(new Partida(u,new NovaPartida(Dificuldade.FACIL,r,pontos,duracao,10),Instant.parse(data)));
    }
    @Test void rankingVazio() throws Exception {
        mvc.perform(get("/api/ranking").header("Authorization","Bearer "+acesso)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }
    @Test void somenteMelhorVitoriaPositivaPorJogador() throws Exception {
        var u=jogador("Vencedor");
        salvar(u,Resultado.DERROTA,100000,0,"2026-01-01T00:00:00Z");
        salvar(u,Resultado.VITORIA,10,1,"2026-01-01T00:00:00Z");
        salvar(u,Resultado.VITORIA,20,100,"2026-02-01T00:00:00Z");
        salvar(jogador("Zero"),Resultado.VITORIA,0,0,"2026-01-01T00:00:00Z");
        salvar(jogador("Negativo"),Resultado.VITORIA,-1,0,"2026-01-01T00:00:00Z");
        salvar(jogador("Perdedor"),Resultado.DERROTA,900,0,"2026-01-01T00:00:00Z");
        mvc.perform(get("/api/ranking").header("Authorization","Bearer "+acesso))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].nome").value("Vencedor"))
                .andExpect(jsonPath("$[0].pontuacao").value(20))
                .andExpect(jsonPath("$[0].senha").doesNotExist()).andExpect(jsonPath("$[0].hashSenha").doesNotExist());
    }
    @Test void desempateDentroDoJogadorEscolheDuracaoDataEId() {
        var u=jogador("Empate");
        salvar(u,Resultado.VITORIA,50,10,"2026-01-01T00:00:00Z");
        salvar(u,Resultado.VITORIA,50,5,"2026-03-01T00:00:00Z");
        var melhor=salvar(u,Resultado.VITORIA,50,5,"2026-02-01T00:00:00Z");
        salvar(u,Resultado.VITORIA,50,5,"2026-02-01T00:00:00Z");
        var ranking=partidas.melhoresVitorias(Resultado.VITORIA,PageRequest.of(0,10));
        assertEquals(1,ranking.size()); assertEquals(melhor.getId(),ranking.get(0).getId());
    }
    @Test void desempateEntreJogadoresUsaDuracaoDataEId() throws Exception {
        salvar(jogador("Lento"),Resultado.VITORIA,50,20,"2026-01-01T00:00:00Z");
        salvar(jogador("Recente"),Resultado.VITORIA,50,10,"2026-03-01T00:00:00Z");
        salvar(jogador("Antigo"),Resultado.VITORIA,50,10,"2026-02-01T00:00:00Z");
        salvar(jogador("MesmoTempo"),Resultado.VITORIA,50,10,"2026-02-01T00:00:00Z");
        salvar(jogador("Maior"),Resultado.VITORIA,51,999,"2026-04-01T00:00:00Z");
        mvc.perform(get("/api/ranking").header("Authorization","Bearer "+acesso))
                .andExpect(jsonPath("$[0].nome").value("Maior")).andExpect(jsonPath("$[1].nome").value("Antigo"))
                .andExpect(jsonPath("$[2].nome").value("MesmoTempo")).andExpect(jsonPath("$[3].nome").value("Recente"))
                .andExpect(jsonPath("$[4].nome").value("Lento"));
    }
    @Test void limitaDezJogadores() throws Exception {
        for(int i=1;i<=12;i++) salvar(jogador("Jogador"+i),Resultado.VITORIA,i,10,"2026-01-01T00:00:00Z");
        mvc.perform(get("/api/ranking").header("Authorization","Bearer "+acesso))
                .andExpect(jsonPath("$.length()").value(10)).andExpect(jsonPath("$[0].pontuacao").value(12))
                .andExpect(jsonPath("$[9].pontuacao").value(3));
    }
}
