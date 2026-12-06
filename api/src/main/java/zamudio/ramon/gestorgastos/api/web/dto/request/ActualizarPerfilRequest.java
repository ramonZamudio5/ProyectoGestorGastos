package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ActualizarPerfilRequest(
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 50) String apellidoPaterno,
        @Size(max = 50) String apellidoMaterno,
        @NotNull @Past LocalDate fechaNacimiento,
        @NotBlank @Size(max = 20) String genero,
        @Size(max = 500) String fotoUrl
) {}
