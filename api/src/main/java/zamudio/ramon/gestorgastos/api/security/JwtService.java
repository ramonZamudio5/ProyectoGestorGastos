package zamudio.ramon.gestorgastos.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

@Service
public class JwtService {

    @Value("${app.jwt.secreto}")
    private String secreto;

    @Value("${app.jwt.expiracion-dias:7}")
    private long expiracionDias;

    private SecretKey llave;

    @PostConstruct
    void init() {
        if (secreto == null || secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "app.jwt.secreto debe tener al menos 32 caracteres. Definelo con la variable de entorno JWT_SECRET.");
        }
        if (expiracionDias <= 0) {
            throw new IllegalStateException("app.jwt.expiracion-dias debe ser mayor que cero.");
        }
        llave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    public String generarToken(String usuarioId, String correo) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .subject(usuarioId)
                .claim("correo", correo)
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + Duration.ofDays(expiracionDias).toMillis()))
                .signWith(llave)
                .compact();
    }

    public String extraerUsuarioId(String token) {
        return leerClaims(token).getSubject();
    }

    public boolean esValido(String token) {
        try {
            leerClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims leerClaims(String token) {
        return Jwts.parser()
                .verifyWith(llave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
