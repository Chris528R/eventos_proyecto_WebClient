package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.CategoriaRequestDTO;
import mx.ipn.com.dto.CategoriaResponseDTO;

public interface CategoriaService {

    List<CategoriaResponseDTO> listar();

    CategoriaResponseDTO obtenerPorId(Integer id);

    CategoriaResponseDTO crear(CategoriaRequestDTO dto);

    CategoriaResponseDTO actualizar(Integer id, CategoriaRequestDTO dto);

    void eliminar(Integer id);
}
