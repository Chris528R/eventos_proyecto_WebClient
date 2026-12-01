package mx.ipn.com.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.com.model.Inscripcion;
import mx.ipn.com.model.enums.EstadoInscripcion;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Integer> {

    boolean existsByUsuarioIdAndEventoId(Integer idUsuario, Integer idEvento);

    /** Inscripcion "activa" = cualquiera que no este CANCELADA. */
    boolean existsByUsuarioIdAndEventoIdAndEstadoNot(Integer idUsuario, Integer idEvento, EstadoInscripcion estado);

    Optional<Inscripcion> findFirstByUsuarioIdAndEventoIdAndEstado(Integer idUsuario, Integer idEvento,
                                                                   EstadoInscripcion estado);

    long countByEventoIdAndEstado(Integer idEvento, EstadoInscripcion estado);

    /** Lugares ocupados = inscripciones que no estan CANCELADAS. */
    long countByEventoIdAndEstadoNot(Integer idEvento, EstadoInscripcion estado);

    List<Inscripcion> findByUsuarioIdOrderByFechaInscripcionDesc(Integer idUsuario);
}
