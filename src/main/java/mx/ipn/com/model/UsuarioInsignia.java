package mx.ipn.com.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "usuario_insignia")
public class UsuarioInsignia {

    @EmbeddedId
    @EqualsAndHashCode.Include
    private UsuarioInsigniaId id = new UsuarioInsigniaId();

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idUsuario")
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idInsignia")
    @JoinColumn(name = "id_insignia", nullable = false)
    private Insignia insignia;

    @Column(name = "fecha_obtencion", nullable = false)
    private LocalDate fechaObtencion;

    @PrePersist
    protected void onCreate() {
        if (this.fechaObtencion == null) {
            this.fechaObtencion = LocalDate.now();
        }
    }
}
