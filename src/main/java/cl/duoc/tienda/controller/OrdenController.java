package cl.duoc.tienda.controller;

import cl.duoc.tienda.dto.OrdenDtos.*;
import cl.duoc.tienda.service.OrdenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ordenes")
public class OrdenController {
    private final OrdenService service;
    public OrdenController(OrdenService service) { this.service = service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public OrdenResponse crear(Authentication auth, @Valid @RequestBody OrdenRequest r) {
        return service.crear(auth.getName(), r);
    }
    @GetMapping("/mias")
    public List<OrdenResponse> mias(Authentication auth) { return service.mias(auth.getName()); }

    @GetMapping // ADMINISTRADOR y VENDEDOR (regla en SecurityConfig)
    public List<OrdenResponse> todas() { return service.todas(); }

    @PatchMapping("/{id}/estado") // solo ADMINISTRADOR
    public OrdenResponse estado(@PathVariable Long id, @Valid @RequestBody EstadoRequest r) {
        return service.cambiarEstado(id, r.estado());
    }
}
