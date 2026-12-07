package zamudio.ramon.gestorgastos.api.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zamudio.ramon.gestorgastos.api.model.entity.Usuario;
import zamudio.ramon.gestorgastos.api.repository.UsuarioRepository;
import zamudio.ramon.gestorgastos.api.security.JwtService;
import zamudio.ramon.gestorgastos.api.service.IAuthService;
import zamudio.ramon.gestorgastos.api.web.dto.request.LoginRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.RegistroRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.AuthResponse;
import zamudio.ramon.gestorgastos.api.web.error.CorreoYaRegistradoException;
import zamudio.ramon.gestorgastos.api.web.error.CredencialesInvalidasException;

import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class AuthService implements IAuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String correo = normalizar(req.correo());

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoYaRegistradoException();
        }

        Usuario usuario = new Usuario();
        usuario.setId(UUID.randomUUID().toString());
        usuario.setNombre(req.nombre().trim());
        usuario.setApellidoPaterno(req.apellidoPaterno().trim());
        usuario.setApellidoMaterno(vacioANull(req.apellidoMaterno()));
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(req.password()));
        usuario.setFechaNacimiento(req.fechaNacimiento());
        usuario.setGenero(req.genero());

        usuarioRepository.save(usuario);
        return respuesta(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByCorreo(normalizar(req.correo()))
                .filter(u -> passwordEncoder.matches(req.password(), u.getContrasena()))
                .orElseThrow(CredencialesInvalidasException::new);

        return respuesta(usuario);
    }

    private AuthResponse respuesta(Usuario u) {
        String token = jwtService.generarToken(u.getId(), u.getCorreo());
        return new AuthResponse(
                token,
                u.getId(),
                nombreCompleto(u),
                u.getCorreo(),
                u.getFotoUrl(),
                u.getNombre(),
                u.getApellidoPaterno(),
                u.getApellidoMaterno());
    }

    private String nombreCompleto(Usuario u) {
        return Stream.of(u.getNombre(), u.getApellidoPaterno(), u.getApellidoMaterno())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }

    private String normalizar(String correo) {
        return correo.trim().toLowerCase();
    }

    private String vacioANull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
