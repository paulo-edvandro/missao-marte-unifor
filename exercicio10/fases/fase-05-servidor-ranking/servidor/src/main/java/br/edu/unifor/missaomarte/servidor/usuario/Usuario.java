package br.edu.unifor.missaomarte.servidor.usuario;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Locale;

@Entity
@Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(
        name = "uk_usuario_nome_normalizado", columnNames = "nome_normalizado"))
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String nome;
    @Column(name = "nome_normalizado", nullable = false, length = 20)
    private String nomeNormalizado;
    @Column(nullable = false, length = 100)
    private String hashSenha;
    @Column(nullable = false)
    private Instant criadoEm;

    protected Usuario() {}
    public Usuario(String nome, String hashSenha, Instant criadoEm) {
        this.nome = nome;
        this.nomeNormalizado = normalizar(nome);
        this.hashSenha = hashSenha;
        this.criadoEm = criadoEm;
    }
    public static String normalizar(String nome) { return nome.toLowerCase(Locale.ROOT); }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getHashSenha() { return hashSenha; }
}
