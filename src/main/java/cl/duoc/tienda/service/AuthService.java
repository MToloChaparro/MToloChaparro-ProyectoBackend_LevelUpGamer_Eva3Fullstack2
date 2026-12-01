package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.AuthDtos.*;
import cl.duoc.tienda.exception.BusinessException;
import cl.duoc.tienda.exception.NotFoundException;
import cl.duoc.tienda.model.*;
import cl.duoc.tienda.repository.UsuarioRepository;
import cl.duoc.tienda.security.JwtService;
import cl.duoc.tienda.security.RunValidator;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo; this.encoder = encoder; this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest r) {
        if (!RunValidator.esValido(r.run()))
            throw new BusinessException("RUN inválido: revisa el número y el dígito verificador");
        if (repo.existsByCorreo(r.correo().trim().toLowerCase())) throw new BusinessException("El correo ya está registrado");
        if (repo.existsByRun(r.run().toUpperCase())) throw new BusinessException("El RUN ya está registrado");
        Usuario u = new Usuario();
        u.setRun(r.run().toUpperCase()); u.setNombre(r.nombre().trim()); u.setApellidos(r.apellidos().trim());
        u.setCorreo(r.correo().trim().toLowerCase()); u.setPassword(encoder.encode(r.password()));
        u.setFechaNacimiento(r.fechaNacimiento()); u.setRegion(r.region()); u.setComuna(r.comuna());
        u.setDireccion(r.direccion()); u.setRol(Rol.CLIENTE); // el registro público siempre crea clientes
        return tokens(repo.save(u));
    }

    public AuthResponse login(LoginRequest r) {
        Usuario u = repo.findByCorreo(r.correo().trim().toLowerCase())
            .filter(Usuario::isActivo)
            .filter(x -> encoder.matches(r.password(), x.getPassword()))
            .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        return tokens(u);
    }

    public AuthResponse refresh(String refreshToken) {
        Claims c = jwt.claims(refreshToken); // JwtException -> 401
        if (!"refresh".equals(c.get("tipo", String.class))) throw new BadCredentialsException("Token inválido");
        Usuario u = repo.findByCorreo(c.getSubject()).filter(Usuario::isActivo)
            .orElseThrow(() -> new BadCredentialsException("Usuario no válido"));
        return tokens(u);
    }

    public UsuarioResponse me(String correo) {
        return toResponse(repo.findByCorreo(correo).orElseThrow(() -> new NotFoundException("Usuario no encontrado")));
    }

    private AuthResponse tokens(Usuario u) {
        return new AuthResponse(jwt.accessToken(u.getCorreo(), u.getRol()),
            jwt.refreshToken(u.getCorreo(), u.getRol()), toResponse(u));
    }
    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getApellidos(), u.getCorreo(), u.getRol().name());
    }
}
