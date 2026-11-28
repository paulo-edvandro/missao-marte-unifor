package br.edu.unifor.missaomarte.servidor.partida;

import br.edu.unifor.missaomarte.servidor.usuario.Usuario;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "partidas", indexes = @Index(name = "idx_partida_usuario_data", columnList = "usuario_id,data_hora"))
public class Partida {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Dificuldade dificuldade;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Resultado resultado;
    @Column(nullable = false)
    private int pontuacao;
    @Column(nullable = false)
    private int duracaoSegundos;
    @Column(nullable = false)
    private int movimentos;
    @Column(name = "data_hora", nullable = false)
    private Instant dataHora;
    protected Partida() {}
    public Partida(Usuario usuario, NovaPartida dados, Instant dataHora) {
        this.usuario = usuario; this.dificuldade = dados.dificuldade(); this.resultado = dados.resultado();
        this.pontuacao = dados.pontuacao(); this.duracaoSegundos = dados.duracaoSegundos();
        this.movimentos = dados.movimentos(); this.dataHora = dataHora;
    }
    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Dificuldade getDificuldade() { return dificuldade; }
    public Resultado getResultado() { return resultado; }
    public int getPontuacao() { return pontuacao; }
    public int getDuracaoSegundos() { return duracaoSegundos; }
    public int getMovimentos() { return movimentos; }
    public Instant getDataHora() { return dataHora; }
}
