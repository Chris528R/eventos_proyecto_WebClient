package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.ResenaRequestDTO;
import mx.ipn.com.dto.ResenaResponseDTO;

public interface ResenaService {

    /** @param idUsuario autor de la resena (el usuario del token). */
    ResenaResponseDTO crear(Integer idUsuario, ResenaRequestDTO dto);

    List<ResenaResponseDTO> listarPorEvento(Integer idEvento);
}
