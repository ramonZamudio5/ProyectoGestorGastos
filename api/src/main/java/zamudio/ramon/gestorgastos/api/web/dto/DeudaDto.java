package zamudio.ramon.gestorgastos.api.web.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record DeudaDto(
        @NotBlank @Size(max = 36) String id,
        @NotBlank String gastoId,
        @NotBlank String miembroDeudorId,
        @NotBlank String miembroAcreedorId,
        @NotNull @PositiveOrZero BigDecimal monto,
        boolean saldada,
        boolean eliminado,
        Long actualizadoEn
) {}
