package mx.ipn.com.service.pdf;

import java.time.LocalDate;
import java.time.LocalDateTime;

import mx.ipn.com.model.enums.Modalidad;

/** Lo que se imprime en la constancia de asistencia predeterminada. */
public record DatosConstancia(
        String alumno,
        String evento,
        LocalDateTime inicio,
        LocalDateTime fin,
        String lugar,
        Modalidad modalidad,
        String metodoVerificacion,
        LocalDate fechaAsistencia,
        String folio,
        LocalDate fechaEmision
) {
}
