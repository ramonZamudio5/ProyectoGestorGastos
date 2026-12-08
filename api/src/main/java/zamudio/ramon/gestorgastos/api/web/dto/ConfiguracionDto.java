package zamudio.ramon.gestorgastos.api.web.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ConfiguracionDto(
        @NotNull @PositiveOrZero BigDecimal ingresoMensual,
        @NotNull @PositiveOrZero BigDecimal gastosFijos,
        boolean alertaActiva,
        @Min(1) @Max(100) int porcentajeAlerta,
        boolean modoCantidadFija,
        Long actualizadoEn
) {}
