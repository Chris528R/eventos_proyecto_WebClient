package mx.ipn.com.dto;

import java.time.LocalDateTime;
import java.util.List;

import mx.ipn.com.model.enums.Dificultad;
import mx.ipn.com.model.enums.EstadoEvento;
import mx.ipn.com.model.enums.Modalidad;

public record EventoResponseDTO(
        Integer id,
        String nombre,
        String descripcion,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        EstadoEvento estado,
        Integer cupo,
        String lugar,
        Modalidad modalidad,
        Dificultad dificultad,
        List<CategoriaResponseDTO> categorias,
        List<InsigniaResponseDTO> insignias,
        long inscritos,
        long cuposDisponibles,
        /** Promedio de calificaciones con un decimal; null si el evento no tiene resenas. */
        Double calificacionPromedio,
        long totalResenas
) {
}
