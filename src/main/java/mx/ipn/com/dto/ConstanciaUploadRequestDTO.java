package mx.ipn.com.dto;

import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Formulario multipart para subir la constancia de asistencia. */
public record ConstanciaUploadRequestDTO(
        @Schema(description = "Constancia en PDF (max. 10MB)", type = "string", format = "binary")
        @NotNull(message = "El archivo es obligatorio")
        MultipartFile archivo
) {
}
