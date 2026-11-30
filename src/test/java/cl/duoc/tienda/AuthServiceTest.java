package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.AuthDtos.AuthResponse;
import cl.duoc.tienda.dto.AuthDtos.LoginRequest;
import cl.duoc.tienda.dto.AuthDtos.RegisterRequest;
import cl.duoc.tienda.dto.AuthDtos.UsuarioResponse;
import cl.duoc.tienda.exception.BusinessException;
import cl.duoc.tienda.exception.NotFoundException;
import cl.duoc.tienda.model.Rol;
import cl.duoc.tienda.model.Usuario;
import cl.duoc.tienda.repository.UsuarioRepository;
import cl.duoc.tienda.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String SECRETO = "ClaveSecretaSuperSeguraParaTestingDeAlMenos256Bits2026!";

    @Mock
    private UsuarioRepository repo;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwt = new JwtService(SECRETO, 30L, 7L);
    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(repo, encoder, jwt);
    }

    private RegisterRequest registro(String run, String correo) {
        return new RegisterRequest(run, "Ana", "Soto", correo, "clave12", null, "Metropolitana", "Maipú", "Calle 1");
    }

    private Usuario usuarioConClave(String correo, String clave) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Ana");
        u.setApellidos("Soto");
        u.setCorreo(correo);
        u.setPassword(encoder.encode(clave));
        u.setRol(Rol.CLIENTE);
        return u;
    }

    @Test
    void register_ConDatosValidos_CreaClienteConPasswordEncriptada() {
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse res = service.register(registro("111111111", "  Ana@Gmail.com "));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repo).save(captor.capture());
        Usuario guardado = captor.getValue();

        assertEquals("ana@gmail.com", guardado.getCorreo());
        assertEquals(Rol.CLIENTE, guardado.getRol());
        assertNotEquals("clave12", guardado.getPassword());
        assertTrue(encoder.matches("clave12", guardado.getPassword()));
        assertNotNull(res.accessToken());
        assertNotNull(res.refreshToken());
        assertEquals("CLIENTE", res.usuario().rol());
    }

    @Test
    void register_ConRunInvalido_LanzaBusinessException() {
        assertThrows(BusinessException.class, () -> service.register(registro("111111115", "ana@gmail.com")));
        verify(repo, never()).save(any());
    }

    @Test
    void register_ConCorreoDuplicado_LanzaBusinessException() {
        when(repo.existsByCorreo("ana@gmail.com")).thenReturn(true);

        assertThrows(BusinessException.class, () -> service.register(registro("111111111", "ana@gmail.com")));
        verify(repo, never()).save(any());
    }

    @Test
    void register_ConRunDuplicado_LanzaBusinessException() {
        when(repo.existsByRun("111111111")).thenReturn(true);

        assertThrows(BusinessException.class, () -> service.register(registro("111111111", "ana@gmail.com")));
        verify(repo, never()).save(any());
    }

    @Test
    void login_ConCredencialesValidas_DevuelveTokens() {
        when(repo.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(usuarioConClave("ana@gmail.com", "clave12")));

        AuthResponse res = service.login(new LoginRequest("  ANA@gmail.com ", "clave12"));

        assertEquals("access", jwt.claims(res.accessToken()).get("tipo", String.class));
        assertEquals("refresh", jwt.claims(res.refreshToken()).get("tipo", String.class));
        assertEquals("ana@gmail.com", res.usuario().correo());
    }

    @Test
    void login_ConPasswordIncorrecta_LanzaBadCredentials() {
        when(repo.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(usuarioConClave("ana@gmail.com", "clave12")));

        assertThrows(BadCredentialsException.class,
            () -> service.login(new LoginRequest("ana@gmail.com", "otra")));
    }

    @Test
    void login_ConUsuarioInactivo_LanzaBadCredentials() {
        Usuario inactivo = usuarioConClave("ana@gmail.com", "clave12");
        inactivo.setActivo(false);
        when(repo.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(inactivo));

        assertThrows(BadCredentialsException.class,
            () -> service.login(new LoginRequest("ana@gmail.com", "clave12")));
    }

    @Test
    void login_ConUsuarioInexistente_LanzaBadCredentials() {
        when(repo.findByCorreo("nadie@gmail.com")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class,
            () -> service.login(new LoginRequest("nadie@gmail.com", "clave12")));
    }

    @Test
    void refresh_ConRefreshTokenValido_EmiteNuevosTokens() {
        when(repo.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(usuarioConClave("ana@gmail.com", "clave12")));
        String refresh = jwt.refreshToken("ana@gmail.com", Rol.CLIENTE);

        AuthResponse res = service.refresh(refresh);

        assertNotNull(res.accessToken());
        assertEquals("ana@gmail.com", res.usuario().correo());
    }

    @Test
    void refresh_ConAccessToken_LanzaBadCredentials() {
        String access = jwt.accessToken("ana@gmail.com", Rol.CLIENTE);

        assertThrows(BadCredentialsException.class, () -> service.refresh(access));
    }

    @Test
    void me_ConUsuarioExistente_DevuelveSusDatos() {
        when(repo.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(usuarioConClave("ana@gmail.com", "clave12")));

        UsuarioResponse res = service.me("ana@gmail.com");

        assertEquals("Ana", res.nombre());
        assertEquals("CLIENTE", res.rol());
    }

    @Test
    void me_ConUsuarioInexistente_LanzaNotFound() {
        when(repo.findByCorreo("nadie@gmail.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.me("nadie@gmail.com"));
    }
}
