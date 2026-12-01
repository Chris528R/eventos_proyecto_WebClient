package mx.ipn.com.dto;

import java.time.LocalDateTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mx.ipn.com.model.enums.Dificultad;
import mx.ipn.com.model.enums.EstadoEvento;
import mx.ipn.com.model.enums.Modalidad;

public record EventoRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no debe exceder 150 caracteres")
        String nombre,

        String descripcion,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDateTime fechaInicio,

        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDateTime fechaFin,

        @NotNull(message = "El estado es obligatorio")
        EstadoEvento estado,

        @NotNull(message = "El cupo es obligatorio")
        @Min(value = 0, message = "El cupo no puede ser negativo")
        Integer cupo,

        @Size(max = 200, message = "El lugar no debe exceder 200 caracteres")
        String lugar,

        @NotNull(message = "La modalidad es obligatoria")
        Modalidad modalidad,

        @NotNull(message = "La dificultad es obligatoria")
        Dificultad dificultad,

        Set<@NotNull Integer> categoriaIds,

        Set<@NotNull Integer> insigniaIds
) {

    /** Aparece en validationErrors como "rangoFechasValido". */
    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "La fecha de fin debe ser posterior a la fecha de inicio")
    public boolean isRangoFechasValido() {
        if (fechaInicio == null || fechaFin == null) {
            return true; // @NotNull ya reporta el error
        }
        return fechaFin.isAfter(fechaInicio);
    }
}
