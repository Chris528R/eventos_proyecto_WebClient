package mx.ipn.com.dto;

/** Respuesta de login y registro. expiraEn en segundos. */
public record AuthResponseDTO(
        String token,
        String tipo,
        long expiraEn,
        UsuarioResponseDTO usuario
) {

    public static AuthResponseDTO bearer(String token, long expiraEn, UsuarioResponseDTO usuario) {
        return new AuthResponseDTO(token, "Bearer", expiraEn, usuario);
    }
}
