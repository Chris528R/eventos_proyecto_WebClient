package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.UsuarioRequestDTO;
import mx.ipn.com.dto.UsuarioResponseDTO;

public interface UsuarioService {

    List<UsuarioResponseDTO> listar();

    UsuarioResponseDTO obtenerPorId(Integer id);

    UsuarioResponseDTO crear(UsuarioRequestDTO dto);

    UsuarioResponseDTO actualizar(Integer id, UsuarioRequestDTO dto);

    void eliminar(Integer id);
}
