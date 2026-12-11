package mx.ipn.com.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record InscripcionRequestDTO(
        @Schema(description = "Solo lo usa un organizador. Si quien llama es alumno se ignora "
                + "y se toma el usuario del token.")
        Integer idUsuario,

        @NotNull(message = "El idEvento es obligatorio")
        Integer idEvento
) {
}
