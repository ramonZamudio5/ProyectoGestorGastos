package zamudio.ramon.gestorgastos.api.security;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import zamudio.ramon.gestorgastos.api.model.entity.Usuario;
import zamudio.ramon.gestorgastos.api.repository.UsuarioRepository;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@Component
public class JwtFiltro extends OncePerRequestFilter {

    private final UsuarioRepository usuarios;
    private final FirebaseAuth firebaseAuth;

    public JwtFiltro(FirebaseAuth firebaseAuth, UsuarioRepository usuarios) {
        this.firebaseAuth = firebaseAuth;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        FirebaseToken token;
        try {
            token = firebaseAuth.verifyIdToken(header.substring(7));
        } catch (FirebaseAuthException | IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        var usuario = usuarios.findByFirebaseUid(token.getUid());

        if (usuario.isEmpty() && token.getEmail() != null && !token.getEmail().isBlank()) {
            var porCorreo = usuarios.findByCorreo(token.getEmail().trim().toLowerCase(Locale.ROOT));
            if (porCorreo.isPresent() && (porCorreo.get().getFirebaseUid() == null || porCorreo.get().getFirebaseUid().isBlank())) {
                var existente = porCorreo.get();
                existente.setFirebaseUid(token.getUid());
                usuarios.saveAndFlush(existente);
                usuario = java.util.Optional.of(existente);
            }
        }

        var permisos = usuario.isPresent()
                ? List.of(new SimpleGrantedAuthority("FIREBASE"),
                new SimpleGrantedAuthority("APP"))
                : List.of(new SimpleGrantedAuthority("FIREBASE"));

        String principal = usuario.map(Usuario::getId).orElse(token.getUid());

        var auth = new UsernamePasswordAuthenticationToken(principal, null, permisos);
        auth.setDetails(token);

        var contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(auth);
        SecurityContextHolder.setContext(contexto);

        chain.doFilter(request, response);
    }
}
