package cl.duoc.tienda.controller;

import cl.duoc.tienda.exception.BusinessException;
import cl.duoc.tienda.exception.NotFoundException;
import cl.duoc.tienda.model.Categoria;
import cl.duoc.tienda.repository.CategoriaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {
    public record CategoriaRequest(@NotBlank String nombre) {}
    private final CategoriaRepository repo;
    public CategoriaController(CategoriaRepository repo) { this.repo = repo; }

    @GetMapping public List<Categoria> listar() { return repo.findAll(); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Categoria crear(@Valid @RequestBody CategoriaRequest r) {
        if (repo.existsByNombreIgnoreCase(r.nombre().trim())) throw new BusinessException("La categoría ya existe");
        return repo.save(new Categoria(r.nombre().trim()));
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        repo.delete(repo.findById(id).orElseThrow(() -> new NotFoundException("Categoría no encontrada")));
    }
}
