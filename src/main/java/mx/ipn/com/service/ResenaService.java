package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.ResenaRequestDTO;
import mx.ipn.com.dto.ResenaResponseDTO;

public interface ResenaService {

    ResenaResponseDTO crear(ResenaRequestDTO dto);

    List<ResenaResponseDTO> listarPorEvento(Integer idEvento);
}
