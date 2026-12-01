package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.dto.EventoRequestDTO;
import mx.ipn.com.dto.EventoResponseDTO;
import mx.ipn.com.model.enums.Dificultad;
import mx.ipn.com.model.enums.EstadoEvento;
import mx.ipn.com.model.enums.Modalidad;

public interface EventoService {

    List<EventoResponseDTO> listarConFiltros(Integer categoriaId, Modalidad modalidad,
                                             Dificultad dificultad, EstadoEvento estado);

    EventoResponseDTO obtenerPorId(Integer id);

    EventoResponseDTO crear(EventoRequestDTO dto);

    EventoResponseDTO actualizar(Integer id, EventoRequestDTO dto);

    void eliminar(Integer id);
}
