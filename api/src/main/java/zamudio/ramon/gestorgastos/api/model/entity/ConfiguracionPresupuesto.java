package zamudio.ramon.gestorgastos.api.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Entity
@NoArgsConstructor
@Table(name = "configuraciones_presupuesto")
public class ConfiguracionPresupuesto {
    @Id
    @Column(name = "usuario_id", length = 36, nullable = false, updatable = false)
    private String usuarioId;

    @Column(name = "ingreso_mensual", precision = 19, scale = 2, nullable = false)
    private BigDecimal ingresoMensual = BigDecimal.ZERO;

    @Column(name = "gastos_fijos", precision = 19, scale = 2, nullable = false)
    private BigDecimal gastosFijos = BigDecimal.ZERO;

    @Column(name = "alerta_activa", nullable = false)
    private boolean alertaActiva = true;

    @Column(name = "porcentaje_alerta", nullable = false)
    private int porcentajeAlerta = 80;

    @Column(name = "modo_cantidad_fija", nullable = false)
    private boolean modoCantidadFija = true;

    @UpdateTimestamp
    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;
}
