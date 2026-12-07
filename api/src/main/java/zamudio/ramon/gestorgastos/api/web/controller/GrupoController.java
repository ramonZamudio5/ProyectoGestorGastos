package zamudio.ramon.gestorgastos.api.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zamudio.ramon.gestorgastos.api.service.IGrupoService;
import zamudio.ramon.gestorgastos.api.web.dto.GastoDto;
import zamudio.ramon.gestorgastos.api.web.dto.request.CrearGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.GastoGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.UnirseGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.GrupoDetalleResponse;
import zamudio.ramon.gestorgastos.api.web.dto.response.GrupoResponse;

import java.util.List;

@RestController
@RequestMapping("/api/grupos")
public class GrupoController {

    private final IGrupoService grupoService;

    public GrupoController(IGrupoService grupoService) {
        this.grupoService = grupoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GrupoResponse crear(@Valid @RequestBody CrearGrupoRequest req,
                               @AuthenticationPrincipal String usuarioId) {
        return grupoService.crear(req, usuarioId);
    }

    @PostMapping("/unirse")
    public GrupoResponse unirse(@Valid @RequestBody UnirseGrupoRequest req,
                                @AuthenticationPrincipal String usuarioId) {
        return grupoService.unirse(req, usuarioId);
    }

    @GetMapping
    public List<GrupoResponse> misGrupos(@AuthenticationPrincipal String usuarioId) {
        return grupoService.misGrupos(usuarioId);
    }

    @GetMapping("/{grupoId}")
    public GrupoDetalleResponse detalle(@PathVariable String grupoId,
                                        @AuthenticationPrincipal String usuarioId) {
        return grupoService.detalle(grupoId, usuarioId);
    }

    @PostMapping("/{grupoId}/gastos")
    @ResponseStatus(HttpStatus.CREATED)
    public GastoDto registrarGasto(@PathVariable String grupoId,
                                   @Valid @RequestBody GastoGrupoRequest req,
                                   @AuthenticationPrincipal String usuarioId) {
        return grupoService.registrarGasto(grupoId, req, usuarioId);
    }
}
