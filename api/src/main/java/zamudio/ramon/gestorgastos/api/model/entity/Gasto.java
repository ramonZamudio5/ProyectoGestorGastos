package zamudio.ramon.gestorgastos.api.model.entity;

import ch.qos.logback.core.model.NamedModel;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import zamudio.ramon.gestorgastos.api.model.enums.CategoriaPresupuesto;
import zamudio.ramon.gestorgastos.api.model.enums.TipoPago;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@NoArgsConstructor
@Table(name = "gastos", indexes = {
        @Index(name = "idx_gasto_usuario_id", columnList = "usuario_id"),
        @Index(name = "idx_gasto_grupo_id", columnList = "grupo_id"),
        @Index(name = "idx_gastosFecha", columnList = "fecha")
})

public class Gasto {
    @Id
    @Column(name = "usuario_id", length = 36, nullable = false)
    private String usuario_id;

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_presupuesto", length = 30, nullable = false)
    private CategoriaPresupuesto categoriaPresupuesto;

    @Column(name = "cantidad", precision = 19, scale = 2, nullable = false)
    private BigDecimal cantidad;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pago", length = 20, nullable = false)
    private TipoPago tipoPago;

    @Column(name = "tarjetaPago_id", length = 20, nullable = false)
    private String tarjetaPagoId;

    @Column(name = "es_ingreso", nullable = false)
    private boolean esIngreso = false;

    @Column(name = "grupo_id", length = 36)
    private String grupoId;

    @Column(name = "miembro_pagador_id", length = 36)
    private String MiembroPagadorId;

    @Column(name = "nombre_lugar", length = 200)
    private String nombreLugar;

    @Column(name = "longitud")
    private Double longitud;

    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "comprobante_url", length = 500)
    private String comprobanteUrl;

}
