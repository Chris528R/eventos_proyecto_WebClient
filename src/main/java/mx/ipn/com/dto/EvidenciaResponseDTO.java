package mx.ipn.com.dto;

import java.time.LocalDate;

import mx.ipn.com.model.Evidencia;
import mx.ipn.com.model.enums.TipoEvidencia;

/** Metadatos de la evidencia; el binario se descarga en GET /api/v1/evidencias/{id}/archivo. */
public record EvidenciaResponseDTO(
        Integer id,
        Integer idInscripcion,
        TipoEvidencia tipo,
        String nombreArchivo,
        String tipoContenido,
        String descripcion,
        String url,
        LocalDate fechaSubida
) {

    public static EvidenciaResponseDTO from(Evidencia e) {
        return new EvidenciaResponseDTO(e.getId(), e.getInscripcion().getId(), e.getTipo(), e.getNombreArchivo(),
                e.getTipoContenido(), e.getDescripcion(), e.getUrl(), e.getFechaSubida());
    }
}
