package mx.ipn.com.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mx.ipn.com.dto.EvidenciaResponseDTO;
import mx.ipn.com.model.Evidencia;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Integer> {

    List<Evidencia> findByInscripcionId(Integer idInscripcion);

    /** Solo metadatos: no selecciona la columna "contenido" (BYTEA). */
    @Query("""
            select new mx.ipn.com.dto.EvidenciaResponseDTO(
                e.id, e.inscripcion.id, e.tipo, e.nombreArchivo, e.tipoContenido, e.descripcion, e.url, e.fechaSubida)
            from Evidencia e
            where e.inscripcion.id = :idInscripcion
            order by e.fechaSubida desc, e.id desc
            """)
    List<EvidenciaResponseDTO> findMetadatosByInscripcionId(@Param("idInscripcion") Integer idInscripcion);

    /** Borrado directo sin cargar el binario en memoria. Devuelve las filas afectadas. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Evidencia e where e.id = :id")
    int eliminarPorId(@Param("id") Integer id);

    /** Dueno de la evidencia, a traves de su inscripcion (para las reglas "solo lo suyo"). */
    @Query("select e.inscripcion.usuario.id from Evidencia e where e.id = :id")
    Optional<Integer> findIdUsuarioById(@Param("id") Integer idEvidencia);
}
