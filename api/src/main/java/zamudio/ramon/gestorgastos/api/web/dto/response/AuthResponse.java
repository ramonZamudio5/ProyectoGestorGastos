package zamudio.ramon.gestorgastos.api.web.dto.response;

public record AuthResponse (
    String token,
    String usuarioId,
    String nombre,
    String correo,
    String fotoUrl
){}
