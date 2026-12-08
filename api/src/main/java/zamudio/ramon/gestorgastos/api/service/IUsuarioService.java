package zamudio.ramon.gestorgastos.api.service;

import zamudio.ramon.gestorgastos.api.web.dto.request.ActualizarPerfilRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.CambiarPasswordRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.UsuarioResponse;

public interface IUsuarioService {
    UsuarioResponse obtenerPerfil(String usuarioId);

    UsuarioResponse actualizarPerfil(String usuarioId, ActualizarPerfilRequest request);

    void actualizarFotoPerfil(String usuarioId, String fotoUrl);

    void cambiarPassword(String usuarioId, CambiarPasswordRequest request);
}
