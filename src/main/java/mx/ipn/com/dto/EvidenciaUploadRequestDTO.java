package mx.ipn.com.dto;

import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mx.ipn.com.model.enums.TipoEvidencia;

/** Campos del formulario multipart para subir una evidencia. */
public record EvidenciaUploadRequestDTO(
        @Schema(description = "ID de la inscripcion", example = "1")
        @NotNull(message = "El idInscripcion es obligatorio")
        Integer idInscripcion,

        @Schema(description = "Tipo de evidencia")
        @NotNull(message = "El tipo es obligatorio")
        TipoEvidencia tipo,

        @Schema(description = "Descripcion opcional")
        @Size(max = 2000, message = "La descripcion no debe exceder 2000 caracteres")
        String descripcion,

        @Schema(description = "Archivo a subir (max. 10MB)", type = "string", format = "binary")
        @NotNull(message = "El archivo es obligatorio")
        MultipartFile archivo
) {
}
