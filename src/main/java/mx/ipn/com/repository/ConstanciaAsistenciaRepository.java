package mx.ipn.com.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mx.ipn.com.dto.ConstanciaResponseDTO;
import mx.ipn.com.model.ConstanciaAsistencia;

/** La PK es el id de la inscripcion (igual que Asistencia). */
public interface ConstanciaAsistenciaRepository extends JpaRepository<ConstanciaAsistencia, Integer> {

    /** Solo metadatos: no selecciona la columna "contenido" (BYTEA). */
    @Query("""
            select new mx.ipn.com.dto.ConstanciaResponseDTO(c.idInscripcion, c.nombreArchivo, c.tamanoBytes, c.fechaSubida)
            from ConstanciaAsistencia c
            where c.idInscripcion = :idInscripcion
            """)
    Optional<ConstanciaResponseDTO> findMetadatos(@Param("idInscripcion") Integer idInscripcion);

    /** Borrado directo sin cargar el PDF en memoria. Devuelve las filas afectadas. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from ConstanciaAsistencia c where c.idInscripcion = :idInscripcion")
    int eliminarPorId(@Param("idInscripcion") Integer idInscripcion);
}
