package zamudio.ramon.gestorgastos.api.web.dto.response;

public record MiembroResponse(
        String id,
        String usuarioId,
        String nombreMostrar,
        boolean eliminado
) {}
