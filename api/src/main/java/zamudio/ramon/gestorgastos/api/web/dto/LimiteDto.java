package zamudio.ramon.gestorgastos.api.web.dto;

import jakarta.validation.constraints.*;
import zamudio.ramon.gestorgastos.api.model.enums.CategoriaPresupuesto;

import java.math.BigDecimal;

public record LimiteDto(
        @NotBlank @Size(max = 36) String id,
        @NotNull CategoriaPresupuesto categoria,
        @NotNull @PositiveOrZero BigDecimal limite,
        boolean eliminado,
        Long actualizadoEn
) {}
