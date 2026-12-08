package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UnirseGrupoRequest(
        @NotBlank String codigo
) {}
