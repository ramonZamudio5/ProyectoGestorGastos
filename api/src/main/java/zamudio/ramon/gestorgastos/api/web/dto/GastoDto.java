package zamudio.ramon.gestorgastos.api.web.dto;

import jakarta.validation.constraints.*;
import zamudio.ramon.gestorgastos.api.model.enums.CategoriaPresupuesto;
import zamudio.ramon.gestorgastos.api.model.enums.TipoPago;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GastoDto(
        @NotBlank @Size(max = 36) String id,
        @NotBlank @Size(max = 100) String nombre,
        @NotNull CategoriaPresupuesto categoriaPresupuesto,
        @NotNull @Positive BigDecimal cantidad,
        @NotNull LocalDate fecha,
        @NotNull TipoPago tipoPago,
        String tarjetaPagoId,
        boolean esIngreso,
        String grupoId,
        String miembroPagadorId,
        @Size(max = 200) String lugarNombre,
        Double latitud,
        Double longitud,
        @Size(max = 500) String comprobanteUrl,
        boolean eliminado,
        Long actualizadoEn
) {}
