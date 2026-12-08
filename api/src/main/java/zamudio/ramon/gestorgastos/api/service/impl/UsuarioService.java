package zamudio.ramon.gestorgastos.api.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zamudio.ramon.gestorgastos.api.model.entity.Usuario;
import zamudio.ramon.gestorgastos.api.repository.UsuarioRepository;
import zamudio.ramon.gestorgastos.api.service.IUsuarioService;
import zamudio.ramon.gestorgastos.api.web.dto.request.ActualizarPerfilRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.CambiarPasswordRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.UsuarioResponse;
import zamudio.ramon.gestorgastos.api.web.error.CredencialesInvalidasException;
import zamudio.ramon.gestorgastos.api.web.error.RecursoNoEncontradoException;

@Service
public class UsuarioService implements IUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(String usuarioId) {
        return aResponse(buscarUsuario(usuarioId));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizarPerfil(String usuarioId, ActualizarPerfilRequest request) {
        Usuario usuario = buscarUsuario(usuarioId);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellidoPaterno(request.apellidoPaterno().trim());
        usuario.setApellidoMaterno(vacioANull(request.apellidoMaterno()));
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setGenero(request.genero().trim());
        usuario.setFotoUrl(vacioANull(request.fotoUrl()));
        return aResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public void actualizarFotoPerfil(String usuarioId, String fotoUrl) {
        Usuario usuario = buscarUsuario(usuarioId);
        usuario.setFotoUrl(fotoUrl);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void cambiarPassword(String usuarioId, CambiarPasswordRequest request) {
        Usuario usuario = buscarUsuario(usuarioId);
        if (!passwordEncoder.matches(request.actual(), usuario.getContrasena())) {
            throw new CredencialesInvalidasException();
        }
        if (passwordEncoder.matches(request.nueva(), usuario.getContrasena())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser diferente a la actual");
        }
        usuario.setContrasena(passwordEncoder.encode(request.nueva()));
        usuarioRepository.save(usuario);
    }

    private Usuario buscarUsuario(String usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario"));
    }

    private UsuarioResponse aResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellidoPaterno(),
                usuario.getApellidoMaterno(),
                usuario.getCorreo(),
                usuario.getFechaNacimiento(),
                usuario.getGenero(),
                usuario.getFotoUrl());
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
