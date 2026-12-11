package mx.ipn.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.com.model.Asistencia;

/** La PK de Asistencia es el id de la inscripcion (@MapsId). */
public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    boolean existsByInscripcionId(Integer idInscripcion);

    /** El usuario tiene asistencia registrada en el evento (regla para poder resenar). */
    boolean existsByInscripcionUsuarioIdAndInscripcionEventoId(Integer idUsuario, Integer idEvento);
}
