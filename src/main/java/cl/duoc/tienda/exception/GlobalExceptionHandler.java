package cl.duoc.tienda.exception;

import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<Map<String, Object>> body(HttpStatus status,
                                                     String message,
                                                     Map<String, String> errors) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("timestamp", Instant.now().toString());
        payload.put("status", status.value());
        payload.put("message", message);
        if (errors != null && !errors.isEmpty()) {
            payload.put("errors", errors);
        }
        return ResponseEntity.status(status).body(payload);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<?> notFound(NotFoundException e) {
        return body(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> business(BusinessException e) {
        return body(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    @ExceptionHandler({BadCredentialsException.class, JwtException.class})
    public ResponseEntity<?> unauthorized(Exception e) {
        // No logueamos stack completo para credenciales inválidas (evita ruido y fuga de info).
        return body(HttpStatus.UNAUTHORIZED, "Credenciales o token inválidos", null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> conflict(DataIntegrityViolationException e) {
        // Logueamos a nivel debug/warn para diagnóstico sin exponer detalles al cliente.
        log.warn("Conflicto de integridad de datos: {}", e.getMostSpecificCause().getMessage());
        return body(HttpStatus.CONFLICT,
            "Conflicto de datos: valor duplicado o registro con dependencias", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> invalid(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
            .forEach(f -> campos.put(f.getField(), f.getDefaultMessage()));
        return body(HttpStatus.BAD_REQUEST, "Error de validación", campos);
    }

    /**
     * FIX: handler genérico para cualquier excepción no contemplada.
     * Sin esto, Spring devolvía el stacktrace (o un JSON inconsistente)
     * ante NPE, IllegalState, errores de JPA, etc.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> general(Exception e, WebRequest request) {
        // Logueamos con stack completo en servidor; al cliente solo un mensaje genérico.
        log.error("Error no manejado en {}: {}", request.getDescription(false), e.getMessage(), e);
        return body(HttpStatus.INTERNAL_SERVER_ERROR,
            "Error interno del servidor. Contacte al administrador.", null);
    }
}