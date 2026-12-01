package mx.ipn.com.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import mx.ipn.com.dto.EvidenciaResponseDTO;
import mx.ipn.com.model.enums.TipoEvidencia;

public interface EvidenciaService {

    EvidenciaResponseDTO subir(Integer idInscripcion, TipoEvidencia tipo, String descripcion, MultipartFile archivo);

    List<EvidenciaResponseDTO> listarPorInscripcion(Integer idInscripcion);

    ArchivoEvidencia obtenerArchivo(Integer id);

    void eliminar(Integer id);

    /** Binario y metadatos necesarios para la descarga. */
    record ArchivoEvidencia(String nombreArchivo, String tipoContenido, byte[] contenido) {
    }
}
