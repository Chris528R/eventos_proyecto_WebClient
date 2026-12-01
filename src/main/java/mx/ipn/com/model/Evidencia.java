package mx.ipn.com.model;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import mx.ipn.com.model.enums.TipoEvidencia;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "evidencia")
public class Evidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "id")
    private Integer id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_inscripcion", nullable = false)
    private Inscripcion inscripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoEvidencia tipo;

    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "nombre_archivo", nullable = true, length = 255)
    private String nombreArchivo;

    /** MIME type, p. ej. application/pdf, image/png */
    @Column(name = "tipo_contenido", length = 255)
    private String tipoContenido;

    /**
     * Binario almacenado como BYTEA (no como OID/Large Object) para compatibilidad con YugabyteDB.
     * Nota: FetchType.LAZY en un atributo basico solo surte efecto con bytecode enhancement;
     * por eso los listados usan una proyeccion que no selecciona esta columna.
     */
    @ToString.Exclude
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "contenido", columnDefinition = "BYTEA")
    private byte[] contenido;

    @Column(name = "fecha_subida", nullable = false)
    private LocalDate fechaSubida;

    @PrePersist
    protected void onCreate() {
        if (this.fechaSubida == null) {
            this.fechaSubida = LocalDate.now();
        }
    }
}
