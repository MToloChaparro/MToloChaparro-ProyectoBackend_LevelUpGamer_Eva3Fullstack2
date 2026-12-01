package cl.duoc.tienda.security;

import cl.duoc.tienda.model.Rol;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class SeguridadYRunTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void runValidator_ConRunValido_DebeRetornarTrue() {
        assertTrue(RunValidator.esValido("111111111"));
        assertTrue(RunValidator.esValido("222222222"));
        assertTrue(RunValidator.esValido("190110222"));
    }

    @Test
    void runValidator_ConDigitoVerificadorIncorrecto_DebeRetornarFalse() {
        assertFalse(RunValidator.esValido("111111115"));
        assertFalse(RunValidator.esValido("19011022K"));
        assertFalse(RunValidator.esValido("123"));
        assertFalse(RunValidator.esValido(null));
    }

    @Test
    void passwordEncoder_DebeEncriptarYValidarCorrectamente() {
        String clavePlana = "Adm1n#2026";
        String hash = passwordEncoder.encode(clavePlana);

        assertNotEquals(clavePlana, hash);
        assertTrue(passwordEncoder.matches(clavePlana, hash));
        assertFalse(passwordEncoder.matches("ClaveIncorrecta", hash));
    }

    @Test
    void jwtService_DebeGenerarAccessYRefreshTokensConClaimsCorrectos() {
        String secreto = "ClaveSecretaSuperSeguraParaTestingDeAlMenos256Bits2026!";
        JwtService jwtService = new JwtService(secreto, 30L, 7L);

        String access = jwtService.accessToken("admin@duoc.cl", Rol.ADMINISTRADOR);
        String refresh = jwtService.refreshToken("admin@duoc.cl", Rol.ADMINISTRADOR);

        assertNotNull(access);
        assertNotNull(refresh);
        assertNotEquals(access, refresh);

        Claims claimsAccess = jwtService.claims(access);
        assertEquals("admin@duoc.cl", claimsAccess.getSubject());
        assertEquals("access", claimsAccess.get("tipo", String.class));
        assertEquals("ADMINISTRADOR", claimsAccess.get("rol", String.class));

        Claims claimsRefresh = jwtService.claims(refresh);
        assertEquals("refresh", claimsRefresh.get("tipo", String.class));
    }

    @Test
    void jwtService_ConTokenManipulado_DebeLanzarJwtException() {
        String secreto = "ClaveSecretaSuperSeguraParaTestingDeAlMenos256Bits2026!";
        JwtService jwtService = new JwtService(secreto, 30L, 7L);

        String access = jwtService.accessToken("admin@duoc.cl", Rol.ADMINISTRADOR);
        String tokenManipulado = access + "alterado";

        assertThrows(JwtException.class, () -> jwtService.claims(tokenManipulado));
    }
}