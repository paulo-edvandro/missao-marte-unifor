package br.edu.unifor.missaomarte.servidor.usuario;

public record UsuarioResposta(Long id, String nome) {
    public static UsuarioResposta de(Usuario usuario) {
        return new UsuarioResposta(usuario.getId(), usuario.getNome());
    }
}
