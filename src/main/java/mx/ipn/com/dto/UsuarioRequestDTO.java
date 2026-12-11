package mx.ipn.com.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import mx.ipn.com.model.enums.Rol;

/**
 * Alta (POST, solo organizador) y edicion (PUT) de usuarios.
 * password: obligatoria al crear; opcional al editar (si viene, se cambia).
 * rol: opcional (ALUMNO por defecto); solo un organizador puede asignarlo o cambiarlo.
 */
public record UsuarioRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no debe exceder 100 caracteres")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 100, message = "El apellido no debe exceder 100 caracteres")
        String apellido,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 150, message = "El correo no debe exceder 150 caracteres")
        String correo,

        @Size(min = 8, max = 72, message = "La contrasena debe tener entre 8 y 72 caracteres")
        String password,

        Rol rol
) {
}
