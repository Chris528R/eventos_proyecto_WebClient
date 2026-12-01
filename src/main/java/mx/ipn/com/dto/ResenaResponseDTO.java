package mx.ipn.com.dto;

import mx.ipn.com.model.Resena;

public record ResenaResponseDTO(
        Integer idUsuario,
        String nombreUsuario,
        Integer idEvento,
        Integer calificacion,
        String comentario
) {

    public static ResenaResponseDTO from(Resena r) {
        return new ResenaResponseDTO(
                r.getUsuario().getId(),
                r.getUsuario().getNombre() + " " + r.getUsuario().getApellido(),
                r.getEvento().getId(),
                r.getCalificacion(),
                r.getComentario());
    }
}
