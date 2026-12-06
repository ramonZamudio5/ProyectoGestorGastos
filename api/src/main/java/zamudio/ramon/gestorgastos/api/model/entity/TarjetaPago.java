package zamudio.ramon.gestorgastos.api.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Data
@Entity
@NoArgsConstructor
@Table(name = "tarjetas_pago", indexes = {
        @Index(name = "idx_tarjeta_usuario_id", columnList = "usuario_id")
})
public class TarjetaPago {
    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "usuario_id", length = 36, nullable = false)
    private String usuarioId;

    @Column(name = "banco", length = 50, nullable = false)
    private String banco;

    @Column(name = "alias", length = 50, nullable = false)
    private String alias;

    @Column(name = "titular", length = 100, nullable = false)
    private String titular;

    @Column(name = "ultimos_cuatro_digitos", length = 4, nullable = false)
    private String ultimosCuatroDigitos;

    @Column(name = "eliminado", nullable = false)
    private boolean eliminado = false;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;
}
