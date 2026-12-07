package zamudio.ramon.gestorgastos.api.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import zamudio.ramon.gestorgastos.api.model.enums.TipoGrupo;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Entity
@NoArgsConstructor
@Table(name = "grupos",
        indexes = {
                @Index(name = "idx_grupo_creador_id", columnList = "usuario_creador_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_grupo_codigo_invitacion", columnNames = "codigo_invitacion")
        })
public class Grupo {
    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "usuario_creador_id", length = 36, nullable = false)
    private String usuarioCreadorId;

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 20, nullable = false)
    private TipoGrupo tipo = TipoGrupo.OTRO;

    @Column(name = "codigo_invitacion", length = 20)
    private String codigoInvitacion;

    @Column(name = "presupuesto_grupo", precision = 19, scale = 2)
    private BigDecimal presupuestoGrupo;

    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Column(name = "eliminado", nullable = false)
    private boolean eliminado = false;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;
}
