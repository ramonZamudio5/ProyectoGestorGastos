package zamudio.ramon.gestorgastos.api.web.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zamudio.ramon.gestorgastos.api.service.ISyncService;
import zamudio.ramon.gestorgastos.api.web.dto.request.SyncRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.SyncResponse;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final ISyncService syncService;

    public SyncController(ISyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping
    public SyncResponse empujar(@Valid @RequestBody SyncRequest req,
                                @AuthenticationPrincipal String usuarioId) {
        return syncService.empujar(req, usuarioId);
    }

    @GetMapping
    public SyncResponse traer(@RequestParam(required = false) Long desde,
                              @AuthenticationPrincipal String usuarioId) {
        return syncService.traer(desde, usuarioId);
    }
}
