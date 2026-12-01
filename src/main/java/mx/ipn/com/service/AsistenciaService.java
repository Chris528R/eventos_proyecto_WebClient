package mx.ipn.com.service;

import mx.ipn.com.dto.AsistenciaRequestDTO;
import mx.ipn.com.dto.AsistenciaResponseDTO;

public interface AsistenciaService {

    AsistenciaResponseDTO registrar(AsistenciaRequestDTO dto);

    AsistenciaResponseDTO obtenerPorInscripcion(Integer idInscripcion);
}
