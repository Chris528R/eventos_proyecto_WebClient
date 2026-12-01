package mx.ipn.com.dto;

import jakarta.validation.constraints.NotNull;

public record InscripcionRequestDTO(
        @NotNull(message = "El idUsuario es obligatorio")
        Integer idUsuario,

        @NotNull(message = "El idEvento es obligatorio")
        Integer idEvento
) {
}
