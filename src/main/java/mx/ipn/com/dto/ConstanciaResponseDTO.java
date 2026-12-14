package mx.ipn.com.dto;

import java.time.LocalDateTime;

/** Metadatos de la constancia; el PDF se descarga en {@code url}. */
public record ConstanciaResponseDTO(
        Integer idInscripcion,
        String nombreArchivo,
        Long tamanoBytes,
        LocalDateTime fechaSubida,
        String url
) {

    public static final String URL_DESCARGA = "/api/v1/asistencias/%d/constancia/archivo";

    /** Constructor usado por la proyeccion JPQL (calcula la url). */
    public ConstanciaResponseDTO(Integer idInscripcion, String nombreArchivo, Long tamanoBytes,
                                 LocalDateTime fechaSubida) {
        this(idInscripcion, nombreArchivo, tamanoBytes, fechaSubida, URL_DESCARGA.formatted(idInscripcion));
    }
}
