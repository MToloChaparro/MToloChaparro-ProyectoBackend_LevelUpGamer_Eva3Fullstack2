package cl.duoc.tienda.security;

import cl.duoc.tienda.model.Rol;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessMs;
    private final long refreshMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.access-minutes}") long accessMin,
                      @Value("${app.jwt.refresh-days}") long refreshDays) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMs = accessMin * 60_000;
        this.refreshMs = refreshDays * 86_400_000;
    }

    public String accessToken(String correo, Rol rol) { return build(correo, "access", rol, accessMs); }
    public String refreshToken(String correo, Rol rol) { return build(correo, "refresh", rol, refreshMs); }

    private String build(String correo, String tipo, Rol rol, long ms) {
        Date now = new Date();
        return Jwts.builder().subject(correo).claim("tipo", tipo).claim("rol", rol.name())
            .issuedAt(now).expiration(new Date(now.getTime() + ms)).signWith(key).compact();
    }

    /** Lanza JwtException si el token es inválido o expiró. */
    public Claims claims(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
