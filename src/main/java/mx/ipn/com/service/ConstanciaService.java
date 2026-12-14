package mx.ipn.com.service;

import org.springframework.web.multipart.MultipartFile;

import mx.ipn.com.dto.ConstanciaResponseDTO;

public interface ConstanciaService {

    /** Archivo listo para enviarse al cliente. */
    record ArchivoConstancia(String nombreArchivo, byte[] contenido) {
    }

    /** Resultado de subir: {@code creada} es false si reemplazo una constancia anterior. */
    record ResultadoSubida(ConstanciaResponseDTO constancia, boolean creada) {
    }

    ResultadoSubida subir(Integer idInscripcion, MultipartFile archivo);

    ConstanciaResponseDTO obtenerMetadatos(Integer idInscripcion);

    ArchivoConstancia obtenerArchivo(Integer idInscripcion);

    void eliminar(Integer idInscripcion);
}
