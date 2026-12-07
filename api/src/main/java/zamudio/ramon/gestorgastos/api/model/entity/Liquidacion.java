package zamudio.ramon.gestorgastos.api.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import zamudio.ramon.gestorgastos.api.model.enums.MetodoLiquidacion;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@Entity
@NoArgsConstructor
@Table(name = "liquidaciones")
public class Liquidacion {

    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "grupo_id", length = 36, nullable = false)
    private String grupoId;

    @Column(name = "miembro_deudor_id", length = 36, nullable = false)
    private String miembroDeudorId;

    @Column(name = "miembro_acreedor_id", length = 36, nullable = false)
    private String miembroAcreedorId;

    @Column(name = "monto", precision = 19, scale = 2, nullable = false)
    private BigDecimal monto;

    @Column(name = "metodo_pago", length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private MetodoLiquidacion metodoPago;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "comprobante_url", length = 500)
    private String comprobanteUrl;

    @Column(name = "eliminado", nullable = false)
    private boolean eliminado = false;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @UpdateTimestamp()
    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;
}
