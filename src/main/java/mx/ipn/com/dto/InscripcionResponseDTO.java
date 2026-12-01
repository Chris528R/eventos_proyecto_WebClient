package mx.ipn.com.dto;

import java.time.LocalDate;

import mx.ipn.com.model.Inscripcion;
import mx.ipn.com.model.enums.EstadoInscripcion;

public record InscripcionResponseDTO(
        Integer id,
        Integer idUsuario,
        String nombreUsuario,
        Integer idEvento,
        String nombreEvento,
        LocalDate fechaInscripcion,
        EstadoInscripcion estado,
        boolean asistenciaRegistrada
) {

    public static InscripcionResponseDTO from(Inscripcion i) {
        return new InscripcionResponseDTO(
                i.getId(),
                i.getUsuario().getId(),
                i.getUsuario().getNombre() + " " + i.getUsuario().getApellido(),
                i.getEvento().getId(),
                i.getEvento().getNombre(),
                i.getFechaInscripcion(),
                i.getEstado(),
                i.getAsistencia() != null);
    }
}
