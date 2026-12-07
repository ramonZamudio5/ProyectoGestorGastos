package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import zamudio.ramon.gestorgastos.api.model.enums.MetodoLiquidacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistrarLiquidacionRequest(
        @NotBlank @Size(max = 36) String id,
        @NotBlank @Size(max = 36) String miembroDeudorId,
        @NotBlank @Size(max = 36) String miembroAcreedorId,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal monto,
        @NotNull MetodoLiquidacion metodoPago,
        @NotNull @PastOrPresent LocalDate fecha,
        @Size(max = 500) String comprobanteUrl
) {}
