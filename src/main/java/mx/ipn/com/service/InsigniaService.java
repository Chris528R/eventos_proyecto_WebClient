package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.InsigniaRequestDTO;
import mx.ipn.com.dto.InsigniaResponseDTO;

public interface InsigniaService {

    List<InsigniaResponseDTO> listar();

    InsigniaResponseDTO obtenerPorId(Integer id);

    InsigniaResponseDTO crear(InsigniaRequestDTO dto);

    InsigniaResponseDTO actualizar(Integer id, InsigniaRequestDTO dto);

    void eliminar(Integer id);
}
