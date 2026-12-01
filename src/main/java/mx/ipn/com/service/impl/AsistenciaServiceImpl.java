package mx.ipn.com.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.AsistenciaRequestDTO;
import mx.ipn.com.dto.AsistenciaResponseDTO;
import mx.ipn.com.dto.InsigniaResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Asistencia;
import mx.ipn.com.model.Evento;
import mx.ipn.com.model.Inscripcion;
import mx.ipn.com.model.Insignia;
import mx.ipn.com.model.Usuario;
import mx.ipn.com.model.UsuarioInsignia;
import mx.ipn.com.model.UsuarioInsigniaId;
import mx.ipn.com.model.enums.EstadoInscripcion;
import mx.ipn.com.repository.AsistenciaRepository;
import mx.ipn.com.repository.InscripcionRepository;
import mx.ipn.com.repository.UsuarioInsigniaRepository;
import mx.ipn.com.service.AsistenciaService;
import mx.ipn.com.service.EmailService;
import mx.ipn.com.util.AfterCommit;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AsistenciaServiceImpl implements AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final InscripcionRepository inscripcionRepository;
    private final UsuarioInsigniaRepository usuarioInsigniaRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public AsistenciaResponseDTO registrar(AsistenciaRequestDTO dto) {
        Inscripcion inscripcion = inscripcionRepository.findById(dto.idInscripcion())
                .orElseThrow(() -> new ResourceNotFoundException("Inscripcion", dto.idInscripcion()));

        if (inscripcion.getEstado() != EstadoInscripcion.CONFIRMADA) {
            throw new BusinessRuleException("Solo se puede registrar asistencia de inscripciones CONFIRMADAS (estado actual: "
                    + inscripcion.getEstado() + ")");
        }
        if (asistenciaRepository.existsByInscripcionId(inscripcion.getId())) {
            throw new BusinessRuleException("La inscripcion ya tiene una asistencia registrada");
        }

        Asistencia asistencia = new Asistencia();
        asistencia.setInscripcion(inscripcion);
        asistencia.setMetodoVerificacion(dto.metodoVerificacion().trim());
        asistencia = asistenciaRepository.save(asistencia);
        inscripcion.setAsistencia(asistencia);

        List<Insignia> nuevas = otorgarInsignias(inscripcion);
        if (!nuevas.isEmpty()) {
            // Se des-proxifican porque el correo se arma en otro hilo, fuera de la sesion de Hibernate
            Usuario usuario = (Usuario) Hibernate.unproxy(inscripcion.getUsuario());
            Evento evento = (Evento) Hibernate.unproxy(inscripcion.getEvento());
            AfterCommit.run(() -> emailService.enviarInsigniasObtenidas(usuario, evento, nuevas));
        }
        List<InsigniaResponseDTO> otorgadas = nuevas.stream().map(InsigniaResponseDTO::from).toList();

        return new AsistenciaResponseDTO(
                inscripcion.getId(),
                inscripcion.getUsuario().getId(),
                inscripcion.getEvento().getId(),
                asistencia.getFechaRegistro(),
                asistencia.getMetodoVerificacion(),
                otorgadas);
    }

    @Override
    public AsistenciaResponseDTO obtenerPorInscripcion(Integer idInscripcion) {
        Asistencia asistencia = asistenciaRepository.findById(idInscripcion)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No hay asistencia registrada para la inscripcion con id " + idInscripcion));
        Inscripcion inscripcion = asistencia.getInscripcion();
        return new AsistenciaResponseDTO(
                inscripcion.getId(),
                inscripcion.getUsuario().getId(),
                inscripcion.getEvento().getId(),
                asistencia.getFechaRegistro(),
                asistencia.getMetodoVerificacion(),
                List.of());
    }

    /**
     * Gamificacion: asigna al usuario las insignias que otorga el evento y que aun no posee.
     * Devuelve solo las insignias nuevas.
     */
    private List<Insignia> otorgarInsignias(Inscripcion inscripcion) {
        Usuario usuario = inscripcion.getUsuario();
        List<Insignia> otorgadas = new ArrayList<>();
        List<Insignia> insignias = inscripcion.getEvento().getInsignias().stream()
                .sorted(Comparator.comparing(Insignia::getId))
                .toList();

        for (Insignia insignia : insignias) {
            UsuarioInsigniaId id = new UsuarioInsigniaId(usuario.getId(), insignia.getId());
            if (usuarioInsigniaRepository.existsById(id)) {
                continue;
            }
            UsuarioInsignia ui = new UsuarioInsignia();
            ui.setId(id);
            ui.setUsuario(usuario);
            ui.setInsignia(insignia);
            ui.setFechaObtencion(LocalDate.now());
            usuarioInsigniaRepository.save(ui);
            otorgadas.add(insignia);
        }
        return otorgadas;
    }
}
