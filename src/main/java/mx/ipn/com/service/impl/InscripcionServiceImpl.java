package mx.ipn.com.service.impl;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.InscripcionResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Evento;
import mx.ipn.com.model.Inscripcion;
import mx.ipn.com.model.Usuario;
import mx.ipn.com.model.enums.EstadoEvento;
import mx.ipn.com.model.enums.EstadoInscripcion;
import mx.ipn.com.repository.EventoRepository;
import mx.ipn.com.repository.InscripcionRepository;
import mx.ipn.com.repository.UsuarioRepository;
import mx.ipn.com.service.EmailService;
import mx.ipn.com.service.InscripcionService;
import mx.ipn.com.util.AfterCommit;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InscripcionServiceImpl implements InscripcionService {

    /** Estados de evento que ya no aceptan inscripciones. */
    private static final Set<EstadoEvento> ESTADOS_CERRADOS = EnumSet.of(EstadoEvento.CANCELADO, EstadoEvento.FINALIZADO);

    private final InscripcionRepository inscripcionRepository;
    private final UsuarioRepository usuarioRepository;
    private final EventoRepository eventoRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public InscripcionResponseDTO inscribir(Integer idUsuario, Integer idEvento) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", idUsuario));
        // Bloqueo pesimista: serializa inscripciones concurrentes al mismo evento para no rebasar el cupo
        Evento evento = eventoRepository.findByIdForUpdate(idEvento)
                .orElseThrow(() -> new ResourceNotFoundException("Evento", idEvento));

        if (ESTADOS_CERRADOS.contains(evento.getEstado())) {
            throw new BusinessRuleException("El evento no acepta inscripciones (estado " + evento.getEstado() + ")");
        }
        if (inscripcionRepository.existsByUsuarioIdAndEventoIdAndEstadoNot(
                usuario.getId(), evento.getId(), EstadoInscripcion.CANCELADA)) {
            throw new BusinessRuleException("El usuario ya esta inscrito en este evento");
        }
        long ocupados = inscripcionRepository.countByEventoIdAndEstadoNot(evento.getId(), EstadoInscripcion.CANCELADA);
        if (ocupados >= evento.getCupo()) {
            throw new BusinessRuleException("El evento ya no tiene cupo disponible");
        }

        // Si el alumno ya tuvo una inscripcion CANCELADA a este evento se reactiva (una fila por usuario/evento)
        Inscripcion inscripcion = inscripcionRepository
                .findFirstByUsuarioIdAndEventoIdAndEstado(usuario.getId(), evento.getId(), EstadoInscripcion.CANCELADA)
                .orElseGet(() -> {
                    Inscripcion nueva = new Inscripcion();
                    nueva.setUsuario(usuario);
                    nueva.setEvento(evento);
                    return nueva;
                });
        // Hay cupo y no hay duplicado: el lugar queda confirmado
        inscripcion.setEstado(EstadoInscripcion.CONFIRMADA);
        inscripcion.setFechaInscripcion(LocalDate.now());
        inscripcion = inscripcionRepository.save(inscripcion);

        AfterCommit.run(() -> emailService.enviarConfirmacionInscripcion(usuario, evento));
        return InscripcionResponseDTO.from(inscripcion);
    }

    @Override
    @Transactional
    public InscripcionResponseDTO cancelar(Integer idInscripcion) {
        Inscripcion inscripcion = buscar(idInscripcion);
        if (inscripcion.getEstado() == EstadoInscripcion.CANCELADA) {
            throw new BusinessRuleException("La inscripcion ya esta cancelada");
        }
        if (inscripcion.getEstado() == EstadoInscripcion.COMPLETADA || inscripcion.getAsistencia() != null) {
            throw new BusinessRuleException("No se puede cancelar una inscripcion con asistencia registrada");
        }
        inscripcion.setEstado(EstadoInscripcion.CANCELADA);
        return InscripcionResponseDTO.from(inscripcion);
    }

    @Override
    public InscripcionResponseDTO obtenerPorId(Integer idInscripcion) {
        return InscripcionResponseDTO.from(buscar(idInscripcion));
    }

    @Override
    public List<InscripcionResponseDTO> historialPorUsuario(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new ResourceNotFoundException("Usuario", idUsuario);
        }
        return inscripcionRepository.findByUsuarioIdOrderByFechaInscripcionDesc(idUsuario).stream()
                .map(InscripcionResponseDTO::from)
                .toList();
    }

    @Override
    public List<InscripcionResponseDTO> listarPorEvento(Integer idEvento, EstadoInscripcion estado) {
        if (!eventoRepository.existsById(idEvento)) {
            throw new ResourceNotFoundException("Evento", idEvento);
        }
        List<Inscripcion> inscripciones = estado == null
                ? inscripcionRepository.findByEventoIdOrderByUsuarioApellidoAscUsuarioNombreAsc(idEvento)
                : inscripcionRepository.findByEventoIdAndEstadoOrderByUsuarioApellidoAscUsuarioNombreAsc(idEvento, estado);
        return inscripciones.stream().map(InscripcionResponseDTO::from).toList();
    }

    private Inscripcion buscar(Integer id) {
        return inscripcionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inscripcion", id));
    }
}
