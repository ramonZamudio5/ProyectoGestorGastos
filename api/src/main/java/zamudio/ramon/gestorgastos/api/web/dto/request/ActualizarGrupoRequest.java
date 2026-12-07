package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import zamudio.ramon.gestorgastos.api.model.enums.TipoGrupo;

import java.math.BigDecimal;

public record ActualizarGrupoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 500) String descripcion,
        @NotNull TipoGrupo tipo,
        @PositiveOrZero BigDecimal presupuestoGrupo,
        @Size(max = 500) String fotoUrl
) {}
