package zamudio.ramon.gestorgastos.api.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Entity
@NoArgsConstructor
@Table(name = "deudas_grupo", indexes = {
        @Index(name = "idx_deuda_grupo_gasto_id", columnList = "gasto_id"),
        @Index(name = "idx_deuda_grupo_id", columnList = "grupo_id"),
        @Index(name = "idx_deuda_deudor_id", columnList = "miembro_deudor_id"),
        @Index(name = "idx_deuda_acredor", columnList = "miembro_acredor_id")
})
public class DeudaGrupo {
    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "gasto_id", length = 36, nullable = false)
    private String gastoId;

    @Column(name = "grupo_id", length = 36, nullable = false)
    private String grupoId;

    @Column(name = "miembro_deudor_id", length = 36, nullable = false)
    private String miembroDeudorId;

    @Column(name = "miembro_acredor_id", length = 36, nullable = false)
    private String miembroAcredorId;

    @Column(name = "monto", precision = 19, scale = 2, nullable = false)
    private BigDecimal monto;

    @Column(name = "deuda_saldada", nullable = false)
    private boolean deudaSaldada = false;

    @Column(name = "eliminado", nullable = false)
    private boolean eliminado = false;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @UpdateTimestamp
    @Column(name = "actualizado_en")
    private Instant actualizadoEn;
}
