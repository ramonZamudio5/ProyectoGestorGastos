package zamudio.ramon.gestorgastos.api.web.dto.response;

import java.time.LocalDate;


public record UsuarioResponse(
        String id,
        String nombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String correo,
        LocalDate fechaNacimiento,
        String genero,
        String fotoUrl
) {}
