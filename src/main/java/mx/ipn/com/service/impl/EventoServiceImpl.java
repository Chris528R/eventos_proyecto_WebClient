package mx.ipn.com.service.impl;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.CategoriaResponseDTO;
import mx.ipn.com.dto.EventoRequestDTO;
import mx.ipn.com.dto.EventoResponseDTO;
import mx.ipn.com.dto.InsigniaResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Categoria;
import mx.ipn.com.model.Evento;
import mx.ipn.com.model.Insignia;
import mx.ipn.com.model.enums.Dificultad;
import mx.ipn.com.model.enums.EstadoEvento;
import mx.ipn.com.model.enums.EstadoInscripcion;
import mx.ipn.com.model.enums.Modalidad;
import mx.ipn.com.repository.CategoriaRepository;
import mx.ipn.com.repository.EventoRepository;
import mx.ipn.com.repository.InscripcionRepository;
import mx.ipn.com.repository.InsigniaRepository;
import mx.ipn.com.repository.spec.EventoSpecifications;
import mx.ipn.com.service.EventoService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventoServiceImpl implements EventoService {

    private final EventoRepository eventoRepository;
    private final CategoriaRepository categoriaRepository;
    private final InsigniaRepository insigniaRepository;
    private final InscripcionRepository inscripcionRepository;

    @Override
    public List<EventoResponseDTO> listarConFiltros(Integer categoriaId, Modalidad modalidad,
                                                    Dificultad dificultad, EstadoEvento estado) {
        Specification<Evento> spec = Specification.allOf(
                EventoSpecifications.conCategoria(categoriaId),
                EventoSpecifications.conModalidad(modalidad),
                EventoSpecifications.conDificultad(dificultad),
                EventoSpecifications.conEstado(estado));
        return eventoRepository.findAll(spec, Sort.by("fechaInicio")).stream().map(this::toResponse).toList();
    }

    @Override
    public EventoResponseDTO obtenerPorId(Integer id) {
        return toResponse(buscar(id));
    }

    @Override
    @Transactional
    public EventoResponseDTO crear(EventoRequestDTO dto) {
        Evento evento = new Evento();
        aplicar(evento, dto);
        return toResponse(eventoRepository.save(evento));
    }

    @Override
    @Transactional
    public EventoResponseDTO actualizar(Integer id, EventoRequestDTO dto) {
        Evento evento = buscar(id);
        long ocupados = contarOcupados(id);
        if (dto.cupo() < ocupados) {
            throw new BusinessRuleException("El cupo (" + dto.cupo() + ") no puede ser menor a los "
                    + ocupados + " lugares ya ocupados");
        }
        aplicar(evento, dto);
        return toResponse(evento);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        // Inscripciones (con asistencias/evidencias) y resenas se eliminan en cascada
        eventoRepository.delete(buscar(id));
    }

    private void aplicar(Evento evento, EventoRequestDTO dto) {
        evento.setNombre(dto.nombre().trim());
        evento.setDescripcion(dto.descripcion());
        evento.setFechaInicio(dto.fechaInicio());
        evento.setFechaFin(dto.fechaFin());
        evento.setEstado(dto.estado());
        evento.setCupo(dto.cupo());
        evento.setLugar(dto.lugar());
        evento.setModalidad(dto.modalidad());
        evento.setDificultad(dto.dificultad());
        evento.setCategorias(buscarTodos(dto.categoriaIds(), categoriaRepository, Categoria::getId, "Categoria"));
        evento.setInsignias(buscarTodos(dto.insigniaIds(), insigniaRepository, Insignia::getId, "Insignia"));
    }

    /** Carga todas las entidades por ID; lanza 404 indicando los IDs que no existen. */
    private static <T> Set<T> buscarTodos(Set<Integer> ids, JpaRepository<T, Integer> repo,
                                          Function<T, Integer> idDe, String recurso) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        List<T> encontrados = repo.findAllById(ids);
        if (encontrados.size() != ids.size()) {
            Set<Integer> faltantes = new HashSet<>(ids);
            encontrados.forEach(e -> faltantes.remove(idDe.apply(e)));
            throw new ResourceNotFoundException(recurso + "(s) no encontrada(s) con id: " + faltantes);
        }
        return new HashSet<>(encontrados);
    }

    private long contarOcupados(Integer idEvento) {
        return inscripcionRepository.countByEventoIdAndEstadoNot(idEvento, EstadoInscripcion.CANCELADA);
    }

    private EventoResponseDTO toResponse(Evento e) {
        long inscritos = e.getId() == null ? 0 : contarOcupados(e.getId());
        return new EventoResponseDTO(
                e.getId(), e.getNombre(), e.getDescripcion(), e.getFechaInicio(), e.getFechaFin(),
                e.getEstado(), e.getCupo(), e.getLugar(), e.getModalidad(), e.getDificultad(),
                ordenar(e.getCategorias().stream().map(CategoriaResponseDTO::from).toList(), CategoriaResponseDTO::id),
                ordenar(e.getInsignias().stream().map(InsigniaResponseDTO::from).toList(), InsigniaResponseDTO::id),
                inscritos,
                Math.max(0, e.getCupo() - inscritos));
    }

    private static <T> List<T> ordenar(List<T> lista, Function<T, Integer> id) {
        return lista.stream().sorted(Comparator.comparing(id)).toList();
    }

    private Evento buscar(Integer id) {
        return eventoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Evento", id));
    }
}
