package zamudio.ramon.gestorgastos.api.web.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import zamudio.ramon.gestorgastos.api.service.IArchivoService;
import zamudio.ramon.gestorgastos.api.service.IUsuarioService;
import zamudio.ramon.gestorgastos.api.web.dto.response.ArchivoResponse;
import zamudio.ramon.gestorgastos.api.web.dto.response.UsuarioResponse;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/archivos")
public class ArchivoController {

    private final IArchivoService archivoService;
    private final IUsuarioService usuarioService;

    public ArchivoController(IArchivoService archivoService, IUsuarioService usuarioService) {
        this.archivoService = archivoService;
        this.usuarioService = usuarioService;
    }

    @PostMapping(value = "/comprobantes/{gastoId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArchivoResponse guardar(@PathVariable String gastoId,
                                   @RequestPart("archivo") MultipartFile archivo,
                                   @AuthenticationPrincipal String usuarioId) {
        return archivoService.guardarComprobante(usuarioId, gastoId, archivo);
    }

    @GetMapping(value = "/comprobantes/{gastoId}/{versionId}", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<Resource> obtener(@PathVariable String gastoId,
                                            @PathVariable String versionId,
                                            @AuthenticationPrincipal String usuarioId) {
        Resource comprobante = archivoService.obtenerComprobante(usuarioId, gastoId, versionId);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .body(comprobante);
    }

    @PostMapping(value = "/perfil", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArchivoResponse guardarFotoPerfil(@RequestPart("archivo") MultipartFile archivo,
                                             @AuthenticationPrincipal String usuarioId) {
        ArchivoResponse respuesta = archivoService.guardarFotoPerfil(usuarioId, archivo);
        usuarioService.actualizarFotoPerfil(usuarioId, respuesta.url());
        return respuesta;
    }

    @GetMapping(value = "/perfil/{versionId}", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<Resource> obtenerFotoPerfil(@PathVariable String versionId,
                                                      @AuthenticationPrincipal String usuarioId) {
        Resource foto = archivoService.obtenerFotoPerfil(usuarioId, versionId);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .body(foto);
    }

    @DeleteMapping("/perfil")
    public ResponseEntity<Void> eliminarFotoPerfil(@AuthenticationPrincipal String usuarioId) {
        UsuarioResponse perfil = usuarioService.obtenerPerfil(usuarioId);
        archivoService.eliminarFotoPerfil(usuarioId, perfil.fotoUrl());
        usuarioService.actualizarFotoPerfil(usuarioId, null);
        return ResponseEntity.noContent().build();
    }
}
