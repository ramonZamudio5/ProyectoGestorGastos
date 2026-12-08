package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record RegistroRequest (
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 50) String apellidoPaterno,
        @Size(max = 50) String apellidoMaterno,
        @NotBlank @Email @Size(max= 100) String correo,
        @NotBlank
        @Size(min = 8, max = 72)
        @Pattern(regexp = "(?=.*\\p{Lu})(?=.*\\p{Nd})(?=.*[^\\p{L}\\p{N}]).{8,72}")
        String password,
        @NotNull @Past LocalDate fechaNacimiento,
        @NotBlank @Size(max = 20) String genero
){}
