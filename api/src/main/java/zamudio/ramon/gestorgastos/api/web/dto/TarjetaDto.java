package zamudio.ramon.gestorgastos.api.web.dto;

import jakarta.validation.constraints.*;

public record TarjetaDto(
        @NotBlank @Size(max = 36) String id,
        @NotBlank @Size(max = 50) String banco,
        @NotBlank @Size(max = 50) String alias,
        @NotBlank @Size(max = 100) String titular,
        @NotBlank @Pattern(regexp = "\\d{4}") String ultimosCuatroDigitos,
        boolean eliminado,
        Long actualizadoEn
) {}
