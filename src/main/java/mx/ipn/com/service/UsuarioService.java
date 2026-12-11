package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.UsuarioInsigniasResponseDTO;
import mx.ipn.com.dto.UsuarioRequestDTO;
import mx.ipn.com.dto.UsuarioResponseDTO;

public interface UsuarioService {

    List<UsuarioResponseDTO> listar();

    UsuarioResponseDTO obtenerPorId(Integer id);

    UsuarioResponseDTO crear(UsuarioRequestDTO dto);

    /** @param permitirCambioRol solo true cuando quien edita es organizador; si es false, dto.rol se ignora. */
    UsuarioResponseDTO actualizar(Integer id, UsuarioRequestDTO dto, boolean permitirCambioRol);

    void eliminar(Integer id);

    UsuarioInsigniasResponseDTO obtenerInsignias(Integer idUsuario);
}
