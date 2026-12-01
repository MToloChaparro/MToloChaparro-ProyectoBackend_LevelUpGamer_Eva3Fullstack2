package cl.duoc.tienda.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class AuthDtos {
    private static final String CORREO_DUOC = "^[\\w.+-]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$";

    public record RegisterRequest(
        @NotBlank @Pattern(regexp = "^\\d{7,8}[0-9Kk]$", message = "RUN sin puntos ni guion, ej: 190110222") String run,
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Size(max = 100) @Pattern(regexp = CORREO_DUOC, message = "Solo correos @duoc.cl, @profesor.duoc.cl o @gmail.com") String correo,
        @NotBlank @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password,
        LocalDate fechaNacimiento,
        String region,
        String comuna,
        @NotBlank @Size(max = 300) String direccion) {}

    public record LoginRequest(@NotBlank String correo, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record UsuarioResponse(Long id, String nombre, String apellidos, String correo, String rol) {}
    public record AuthResponse(String accessToken, String refreshToken, UsuarioResponse usuario) {}
}
