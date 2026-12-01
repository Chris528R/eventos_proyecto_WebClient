package mx.ipn.com.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResenaRequestDTO(
        @NotNull(message = "El idUsuario es obligatorio")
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
