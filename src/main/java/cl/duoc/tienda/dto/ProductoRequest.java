package cl.duoc.tienda.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record ProductoRequest(
    @NotBlank @Size(min = 3) String codigo,
    @NotBlank @Size(max = 100) String nombre,
    @Size(max = 500) String descripcion,
    @NotNull @DecimalMin("0") BigDecimal precio,
    @DecimalMin("0") BigDecimal precioOferta,
    @NotNull @Min(0) Integer stock,
    @Min(0) Integer stockCritico,
    @NotNull Long categoriaId,
    String imagenUrl,
    @Size(max = 8) List<@NotBlank @Size(max = 1_500_000) String> imagenes) {

    public ProductoRequest(
        String codigo,
        String nombre,
        String descripcion,
        BigDecimal precio,
        BigDecimal precioOferta,
        Integer stock,
        Integer stockCritico,
        Long categoriaId,
        String imagenUrl
    ) {
        this(codigo, nombre, descripcion, precio, precioOferta, stock, stockCritico, categoriaId, imagenUrl, null);
    }
}
