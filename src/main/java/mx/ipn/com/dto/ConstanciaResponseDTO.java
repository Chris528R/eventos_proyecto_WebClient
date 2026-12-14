package mx.ipn.com.dto;

import java.time.LocalDateTime;

/**
 * Metadatos de la constancia; el PDF se descarga en {@code url}.
 * {@code generada = true}: el organizador no ha subido un PDF y se entrega la constancia
 * predeterminada que genera el backend (en ese caso tamanoBytes y fechaSubida son null).
 */
public record ConstanciaResponseDTO(
        Integer idInscripcion,
        boolean generada,
        String nombreArchivo,
        Long tamanoBytes,
        LocalDateTime fechaSubida,
        String url
) {

    public static final String URL_DESCARGA = "/api/v1/asistencias/%d/constancia/archivo";

    /** Constancia subida por el organizador (constructor usado por la proyeccion JPQL). */
    public ConstanciaResponseDTO(Integer idInscripcion, String nombreArchivo, Long tamanoBytes,
                                 LocalDateTime fechaSubida) {
        this(idInscripcion, false, nombreArchivo, tamanoBytes, fechaSubida, URL_DESCARGA.formatted(idInscripcion));
    }

    /** Constancia predeterminada (se genera al descargarla). */
    public static ConstanciaResponseDTO predeterminada(Integer idInscripcion, String nombreArchivo) {
        return new ConstanciaResponseDTO(idInscripcion, true, nombreArchivo, null, null,
                URL_DESCARGA.formatted(idInscripcion));
    }
}
