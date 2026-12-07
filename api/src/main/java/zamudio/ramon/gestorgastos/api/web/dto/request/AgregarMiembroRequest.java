package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AgregarMiembroRequest(
        @NotBlank @Size(max = 36) String id,
        @NotBlank @Size(max = 100) String nombreMostrar
) {}
