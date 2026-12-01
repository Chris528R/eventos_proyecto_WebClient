package mx.ipn.com.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InsigniaRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no debe exceder 100 caracteres")
        String nombre,

        String descripcion,

        @Size(max = 255, message = "El icono no debe exceder 255 caracteres")
        String icono,

        @NotNull(message = "Los puntos son obligatorios")
        @Min(value = 0, message = "Los puntos no pueden ser negativos")
        Integer puntos
) {
}
