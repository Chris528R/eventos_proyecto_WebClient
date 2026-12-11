package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.InscripcionResponseDTO;
import mx.ipn.com.model.enums.EstadoInscripcion;

public interface InscripcionService {

    InscripcionResponseDTO inscribir(Integer idUsuario, Integer idEvento);

    InscripcionResponseDTO cancelar(Integer idInscripcion);

    InscripcionResponseDTO obtenerPorId(Integer idInscripcion);

    List<InscripcionResponseDTO> historialPorUsuario(Integer idUsuario);

    /** Pase de lista: inscritos de un evento por apellido y nombre; estado opcional. */
    List<InscripcionResponseDTO> listarPorEvento(Integer idEvento, EstadoInscripcion estado);
}
