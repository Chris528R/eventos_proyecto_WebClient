package mx.ipn.com.dto;

import java.time.LocalDate;

import mx.ipn.com.model.Usuario;

public record UsuarioResponseDTO(Integer id, String nombre, String apellido, String correo, LocalDate fechaRegistro) {

    public static UsuarioResponseDTO from(Usuario u) {
        return new UsuarioResponseDTO(u.getId(), u.getNombre(), u.getApellido(), u.getCorreo(), u.getFechaRegistro());
    }
}
