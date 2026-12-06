package zamudio.ramon.gestorgastos.api.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Data
@NoArgsConstructor
@Entity
@Table(name = "miembros_grupo",indexes = {
        @Index(name = "idx_miembro_grupo_grupo_id", columnList = "grupo_id"),
        @Index(name = "idx_miembro_grupo_usuario_id", columnList = "usuario_id")

})
public class MiembroGrupo {
    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "grupo_id", length = 36, nullable = false)
    private String grupo_id;

    @Column(name = "usuario_id", length = 36)
    private String usuarioId;

    @Column(name = "nombre_mostrar", length = 100, nullable = false)
    private String nombreMostrar;

    @Column(name = "eliminado", nullable = false)
    private boolean eliminado = false;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;
}
