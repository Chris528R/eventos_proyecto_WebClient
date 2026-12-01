package mx.ipn.com.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CorreoPruebaRequestDTO(
        @NotBlank(message = "El correo destino es obligatorio")
        @Email(message = "El correo destino no tiene un formato valido")
        String destino
) {
}
