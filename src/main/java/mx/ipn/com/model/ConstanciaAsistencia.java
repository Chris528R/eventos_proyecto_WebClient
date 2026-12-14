package mx.ipn.com.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Constancia de asistencia (PDF) que sube el organizador. Una por asistencia:
 * la PK es el mismo id de la inscripcion/asistencia.
 * El PDF se guarda como BYTEA (igual que Evidencia) para compatibilidad con YugabyteDB.
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "constancia_asistencia")
public class ConstanciaAsistencia {

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "id_inscripcion")
    private Integer idInscripcion;

    /**
     * ON DELETE CASCADE en la BD: si se borra la asistencia (p. ej. al eliminar un usuario o
     * un evento, que borran sus inscripciones en cascada), su constancia se borra con ella.
     */
    @ToString.Exclude
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @MapsId
    @JoinColumn(name = "id_inscripcion")
    private Asistencia asistencia;

    @Column(name = "nombre_archivo", nullable = false, length = 255)
    private String nombreArchivo;

    @Column(name = "tamano_bytes", nullable = false)
    private Long tamanoBytes;

    /** Los listados/metadatos usan proyecciones que no seleccionan esta columna. */
    @ToString.Exclude
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "contenido", nullable = false, columnDefinition = "BYTEA")
    private byte[] contenido;

    @Column(name = "fecha_subida", nullable = false)
    private LocalDateTime fechaSubida;

    @PrePersist
    @PreUpdate
    protected void alGuardar() {
        this.fechaSubida = LocalDateTime.now();
    }
}
