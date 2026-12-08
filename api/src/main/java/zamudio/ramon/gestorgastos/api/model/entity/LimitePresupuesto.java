package zamudio.ramon.gestorgastos.api.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import zamudio.ramon.gestorgastos.api.model.enums.CategoriaPresupuesto;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Entity
@NoArgsConstructor
@Table(name = "limites_presupuesto", uniqueConstraints = {
        @UniqueConstraint(name = "uk_limite_usuario_categoria", columnNames = {"usuario_id", "categoria"})
})
public class LimitePresupuesto {
    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "usuario_id", length = 36, nullable = false)
    private String usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", length = 30, nullable = false)
    private CategoriaPresupuesto categoria;

    @Column(name = "limite", precision = 19, scale = 2, nullable = false)
    private BigDecimal limite;

    @Column(name = "eliminado", nullable = false)
    private boolean eliminado = false;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;
}
