package mx.ipn.com.dto;

import java.time.LocalDate;

import mx.ipn.com.model.Usuario;
import mx.ipn.com.model.enums.Rol;

/** Nunca incluye la contrasena. */
public record UsuarioResponseDTO(Integer id, String nombre, String apellido, String correo, Rol rol,
                                 LocalDate fechaRegistro) {

    public static UsuarioResponseDTO from(Usuario u) {
        return new UsuarioResponseDTO(u.getId(), u.getNombre(), u.getApellido(), u.getCorreo(), u.getRol(),
                u.getFechaRegistro());
    }
}
