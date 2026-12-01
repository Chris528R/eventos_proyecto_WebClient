package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.InscripcionRequestDTO;
import mx.ipn.com.dto.InscripcionResponseDTO;

public interface InscripcionService {

    InscripcionResponseDTO inscribir(InscripcionRequestDTO dto);

    InscripcionResponseDTO cancelar(Integer idInscripcion);

    InscripcionResponseDTO obtenerPorId(Integer idInscripcion);

    List<InscripcionResponseDTO> historialPorUsuario(Integer idUsuario);
}
