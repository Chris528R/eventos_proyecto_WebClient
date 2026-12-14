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

    /** La subida por el organizador o, si no hay, la predeterminada. 404 si no hay asistencia. */
    ConstanciaResponseDTO obtenerMetadatos(Integer idInscripcion);

    /** El PDF subido o, si no hay, el que genera el backend. 404 si no hay asistencia. */
    ArchivoConstancia obtenerArchivo(Integer idInscripcion);

    /** Siempre la constancia generada por el backend (vista previa para el organizador). */
    ArchivoConstancia generarPredeterminada(Integer idInscripcion);

    /** Elimina la constancia subida; despues se vuelve a entregar la predeterminada. */
    void eliminar(Integer idInscripcion);
}
