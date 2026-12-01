package mx.ipn.com.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * insigniasOtorgadas: insignias nuevas que el usuario gano al registrar esta asistencia
 * (vacia si ya las tenia todas o si el evento no otorga insignias).
 */
public record AsistenciaResponseDTO(
        Integer idInscripcion,
        Integer idUsuario,
        Integer idEvento,
        LocalDate fechaRegistro,
        String metodoVerificacion,
        List<InsigniaResponseDTO> insigniasOtorgadas
) {
}
