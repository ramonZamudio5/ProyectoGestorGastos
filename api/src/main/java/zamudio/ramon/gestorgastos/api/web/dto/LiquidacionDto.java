package zamudio.ramon.gestorgastos.api.web.dto;

import jakarta.validation.constraints.*;
import zamudio.ramon.gestorgastos.api.model.enums.MetodoLiquidacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LiquidacionDto(
        @NotBlank @Size(max = 36) String id,
        @NotBlank String miembroDeudorId,
        @NotBlank String miembroAcreedorId,
        @NotNull @Positive BigDecimal monto,
        @NotNull MetodoLiquidacion metodoPago,
        @NotNull LocalDate fecha,
        @Size(max = 500) String comprobanteUrl,
        boolean eliminado,
        Long actualizadoEn
) {}
