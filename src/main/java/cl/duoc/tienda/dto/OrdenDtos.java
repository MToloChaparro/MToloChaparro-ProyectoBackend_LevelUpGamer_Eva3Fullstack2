package cl.duoc.tienda.dto;

import cl.duoc.tienda.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrdenDtos {
    public record Item(@NotNull Long productoId, @Min(1) int cantidad) {}
    public record OrdenRequest(@NotBlank @Size(max = 300) String direccion, @NotEmpty @Valid List<Item> items) {}
    public record EstadoRequest(@NotNull EstadoOrden estado) {}
    public record Linea(Long productoId, String producto, int cantidad, BigDecimal precioUnitario) {}
    public record OrdenResponse(Long id, String cliente, LocalDateTime fecha, BigDecimal total,
                                EstadoOrden estado, String direccion, List<Linea> lineas) {
        public static OrdenResponse from(Orden o) {
            return new OrdenResponse(o.getId(), o.getUsuario().getNombre() + " " + o.getUsuario().getApellidos(),
                o.getFecha(), o.getTotal(), o.getEstado(), o.getDireccion(),
                o.getDetalles().stream().map(d -> new Linea(d.getProducto().getId(), d.getProducto().getNombre(),
                    d.getCantidad(), d.getPrecioUnitario())).toList());
        }
    }
}
