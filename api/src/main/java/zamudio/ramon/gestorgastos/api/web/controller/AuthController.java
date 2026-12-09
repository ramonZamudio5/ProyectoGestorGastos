package zamudio.ramon.gestorgastos.api.web.controller;

import org.springframework.security.core.Authentication;
import com.google.firebase.auth.FirebaseToken;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import zamudio.ramon.gestorgastos.api.model.entity.Usuario;
import zamudio.ramon.gestorgastos.api.repository.UsuarioRepository;
import zamudio.ramon.gestorgastos.api.service.IAuthService;
import zamudio.ramon.gestorgastos.api.web.dto.request.CompletarPerfilRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.LoginRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.RegistroRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.AuthResponse;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final IAuthService authService;
    private final UsuarioRepository usuarios;

    public AuthController(IAuthService authService, UsuarioRepository usuarios) {
        this.authService = authService;
        this.usuarios = usuarios;
    }
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest req){
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req){
        return authService.login(req);
    }

    @PostMapping("/perfil")
    @Transactional
    public ResponseEntity<Void> completarPerfil(
            Authentication authentication,
            @Valid @RequestBody CompletarPerfilRequest req
    ) {
        FirebaseToken token = (FirebaseToken) authentication.getDetails();

        Optional<Usuario> porFirebase = usuarios.findByFirebaseUid(token.getUid());
        if (porFirebase.isPresent()) {
            return ResponseEntity.noContent().build();
        }

        String correo = token.getEmail();
        if (correo == null || correo.isBlank() || correo.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La cuenta requiere un correo válido");
        }

        correo = correo.trim().toLowerCase(Locale.ROOT);

        Optional<Usuario> porCorreo = usuarios.findByCorreo(correo);
        if (porCorreo.isPresent()) {
            Usuario existente = porCorreo.get();
            if (existente.getFirebaseUid() == null || existente.getFirebaseUid().isBlank()) {
                existente.setFirebaseUid(token.getUid());
                usuarios.saveAndFlush(existente);
                return ResponseEntity.noContent().build();
            } else {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Esta cuenta requiere vinculación");
            }
        }

        Usuario usuario = new Usuario();
        usuario.setId(UUID.randomUUID().toString());
        usuario.setFirebaseUid(token.getUid());
        usuario.setCorreo(correo);
        usuario.setNombre(req.nombre().trim());
        usuario.setApellidoPaterno(req.apellidoPaterno().trim());
        usuario.setApellidoMaterno(req.apellidoMaterno());
        usuario.setFechaNacimiento(req.fechaNacimiento());
        usuario.setGenero(req.genero());

        usuarios.saveAndFlush(usuario);
        return ResponseEntity.noContent().build();
    }
}
