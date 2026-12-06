package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.constraints.*;
import zamudio.ramon.gestorgastos.api.model.enums.TipoGrupo;

import java.math.BigDecimal;

public record CrearGrupoRequest(
        @NotBlank @Size(max = 36) String id,
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 500) String descripcion,
        @NotNull TipoGrupo tipo,
        @PositiveOrZero BigDecimal presupuestoGrupo,
        @Size(max = 500) String fotoUrl
) {}
