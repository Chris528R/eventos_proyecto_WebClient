package mx.ipn.com.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    /** Lugares ocupados de varios eventos en una sola consulta (para listados). */
    @Query("""
            select i.evento.id as idEvento, count(i) as total
            from Inscripcion i
            where i.evento.id in :ids and i.estado <> :excluido
            group by i.evento.id
            """)
    List<ConteoPorEvento> contarPorEventos(@Param("ids") Collection<Integer> ids,
                                           @Param("excluido") EstadoInscripcion excluido);

    @EntityGraph(attributePaths = {"usuario", "evento", "asistencia"})
    List<Inscripcion> findByUsuarioIdOrderByFechaInscripcionDesc(Integer idUsuario);

    /** Pase de lista: inscritos de un evento ordenados por apellido y nombre. */
    @EntityGraph(attributePaths = {"usuario", "evento", "asistencia"})
    List<Inscripcion> findByEventoIdOrderByUsuarioApellidoAscUsuarioNombreAsc(Integer idEvento);

    @EntityGraph(attributePaths = {"usuario", "evento", "asistencia"})
    List<Inscripcion> findByEventoIdAndEstadoOrderByUsuarioApellidoAscUsuarioNombreAsc(Integer idEvento,
                                                                                       EstadoInscripcion estado);

    /** Dueno de la inscripcion (para las reglas "solo lo suyo"). */
    @Query("select i.usuario.id from Inscripcion i where i.id = :id")
    Optional<Integer> findIdUsuarioById(@Param("id") Integer idInscripcion);

    interface ConteoPorEvento {
        Integer getIdEvento();

        Long getTotal();
    }
}
