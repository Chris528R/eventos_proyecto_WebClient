package mx.ipn.com.service.impl;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.EvidenciaResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Evidencia;
import mx.ipn.com.model.Inscripcion;
import mx.ipn.com.model.enums.EstadoInscripcion;
import mx.ipn.com.model.enums.TipoEvidencia;
import mx.ipn.com.repository.EvidenciaRepository;
import mx.ipn.com.repository.InscripcionRepository;
import mx.ipn.com.service.EvidenciaService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EvidenciaServiceImpl implements EvidenciaService {

    static final String URL_DESCARGA = "/api/v1/evidencias/%d/archivo";

    private final EvidenciaRepository evidenciaRepository;
    private final InscripcionRepository inscripcionRepository;

    @Override
    @Transactional
    public EvidenciaResponseDTO subir(Integer idInscripcion, TipoEvidencia tipo, String descripcion,
                                      MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El archivo de la evidencia es obligatorio y no puede estar vacio");
        }
        Inscripcion inscripcion = inscripcionRepository.findById(idInscripcion)
                .orElseThrow(() -> new ResourceNotFoundException("Inscripcion", idInscripcion));
        if (inscripcion.getEstado() == EstadoInscripcion.CANCELADA) {
            throw new BusinessRuleException("No se pueden subir evidencias a una inscripcion CANCELADA");
        }

        Evidencia evidencia = new Evidencia();
        evidencia.setInscripcion(inscripcion);
        evidencia.setTipo(tipo);
        evidencia.setDescripcion(StringUtils.hasText(descripcion) ? descripcion.trim() : null);
        evidencia.setNombreArchivo(limpiarNombre(archivo.getOriginalFilename()));
        evidencia.setTipoContenido(StringUtils.hasText(archivo.getContentType())
                ? archivo.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE);
        evidencia.setContenido(leerBytes(archivo));
        // La columna url es NOT NULL y el id (IDENTITY) solo existe tras el INSERT:
        // se inserta con un valor provisional y se actualiza en la misma transaccion.
        evidencia.setUrl("/api/v1/evidencias/archivo");
        evidencia = evidenciaRepository.saveAndFlush(evidencia);
        evidencia.setUrl(URL_DESCARGA.formatted(evidencia.getId()));

        return EvidenciaResponseDTO.from(evidencia);
    }

    @Override
    public List<EvidenciaResponseDTO> listarPorInscripcion(Integer idInscripcion) {
        if (!inscripcionRepository.existsById(idInscripcion)) {
            throw new ResourceNotFoundException("Inscripcion", idInscripcion);
        }
        return evidenciaRepository.findMetadatosByInscripcionId(idInscripcion);
    }

    @Override
    public ArchivoEvidencia obtenerArchivo(Integer id) {
        Evidencia evidencia = evidenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evidencia", id));
        if (evidencia.getContenido() == null) {
            throw new ResourceNotFoundException("La evidencia con id " + id + " no tiene archivo almacenado");
        }
        String nombre = evidencia.getNombreArchivo() != null ? evidencia.getNombreArchivo() : "evidencia-" + id;
        return new ArchivoEvidencia(nombre, evidencia.getTipoContenido(), evidencia.getContenido());
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        if (evidenciaRepository.eliminarPorId(id) == 0) {
            throw new ResourceNotFoundException("Evidencia", id);
        }
    }

    /** Quita rutas del nombre original (p. ej. "C:\\fakepath\\foto.png") y lo limita a 255 caracteres. */
    private static String limpiarNombre(String original) {
        if (!StringUtils.hasText(original)) {
            return null;
        }
        String nombre = StringUtils.getFilename(StringUtils.cleanPath(original.replace('\\', '/')));
        if (!StringUtils.hasText(nombre)) {
            return null;
        }
        return nombre.length() > 255 ? nombre.substring(nombre.length() - 255) : nombre;
    }

    private static byte[] leerBytes(MultipartFile archivo) {
        try {
            return archivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo subido", e);
        }
    }
}
