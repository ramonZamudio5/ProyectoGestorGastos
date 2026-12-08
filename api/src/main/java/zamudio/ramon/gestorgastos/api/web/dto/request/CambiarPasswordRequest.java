package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.constraints.*;

public record CambiarPasswordRequest(
        @NotBlank String actual,
        @NotBlank
        @Size(min = 8, max = 72)
        @Pattern(regexp = "(?=.*\\p{Lu})(?=.*\\p{Nd})(?=.*[^\\p{L}\\p{N}]).{8,72}")
        String nueva
) {}
