package mx.ipn.com.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AsistenciaRequestDTO(
        @NotNull(message = "El idInscripcion es obligatorio")
        Integer idInscripcion,

        @NotBlank(message = "El metodo de verificacion es obligatorio")
        @Size(max = 100, message = "El metodo de verificacion no debe exceder 100 caracteres")
        String metodoVerificacion
) {
}
