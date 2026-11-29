package cl.duoc.tienda.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoRequest(
    @NotBlank @Size(min = 3) String codigo,
    @NotBlank @Size(max = 100) String nombre,
    @Size(max = 500) String descripcion,
    @NotNull @DecimalMin("0") BigDecimal precio,
    @DecimalMin("0") BigDecimal precioOferta,
    @NotNull @Min(0) Integer stock,
    @Min(0) Integer stockCritico,
    @NotNull Long categoriaId,
    String imagenUrl) {}
