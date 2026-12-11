package mx.ipn.com.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResenaRequestDTO(
        @Schema(description = "Se ignora: el autor siempre es el usuario del token.")
        Integer idUsuario,

        @NotNull(message = "El idEvento es obligatorio")
        Integer idEvento,

        @NotNull(message = "La calificacion es obligatoria")
        @Min(value = 1, message = "La calificacion minima es 1")
        @Max(value = 5, message = "La calificacion maxima es 5")
        Integer calificacion,

        @Size(max = 2000, message = "El comentario no debe exceder 2000 caracteres")
        String comentario
) {
}
