package zamudio.ramon.gestorgastos.api.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import zamudio.ramon.gestorgastos.api.service.IUsuarioService;
import zamudio.ramon.gestorgastos.api.web.dto.request.ActualizarPerfilRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.CambiarPasswordRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.UsuarioResponse;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final IUsuarioService usuarioService;

    public UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/perfil")
    public UsuarioResponse obtenerPerfil(@AuthenticationPrincipal String usuarioId) {
        return usuarioService.obtenerPerfil(usuarioId);
    }

    @PutMapping("/perfil")
    public UsuarioResponse actualizarPerfil(@Valid @RequestBody ActualizarPerfilRequest request,
                                            @AuthenticationPrincipal String usuarioId) {
        return usuarioService.actualizarPerfil(usuarioId, request);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request,
                                @AuthenticationPrincipal String usuarioId) {
        usuarioService.cambiarPassword(usuarioId, request);
    }
}
