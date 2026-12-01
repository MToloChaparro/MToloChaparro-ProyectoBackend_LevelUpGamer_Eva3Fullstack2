package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.OrdenDtos.*;
import cl.duoc.tienda.exception.BusinessException;
import cl.duoc.tienda.exception.NotFoundException;
import cl.duoc.tienda.model.*;
import cl.duoc.tienda.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OrdenService {

    private final OrdenRepository ordenes;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    // FIX: máquina de estados — define transiciones válidas.
    // CANCELADA y ENTREGADA son estados terminales (no se puede salir de ellos).
    private static final Map<EstadoOrden, Set<EstadoOrden>> TRANSICIONES = Map.of(
        EstadoOrden.RECIBIDA,        EnumSet.of(EstadoOrden.EN_PREPARACION, EstadoOrden.CANCELADA),
        EstadoOrden.EN_PREPARACION,  EnumSet.of(EstadoOrden.ENVIADA,        EstadoOrden.CANCELADA),
        EstadoOrden.ENVIADA,         EnumSet.of(EstadoOrden.ENTREGADA,      EstadoOrden.CANCELADA),
        EstadoOrden.ENTREGADA,       EnumSet.noneOf(EstadoOrden.class),
        EstadoOrden.CANCELADA,       EnumSet.noneOf(EstadoOrden.class)
    );

    public OrdenService(OrdenRepository o, ProductoRepository p, UsuarioRepository u) {
        this.ordenes = o;
        this.productos = p;
        this.usuarios = u;
    }

    /**
     * El total se calcula en el servidor con los precios vigentes; nunca se confía en el cliente.
     *
     * FIX: el descuento de stock ahora es atómico a nivel de BD mediante
     * {@link ProductoRepository#descontarStock(Long, int)}. Ese UPDATE condicional
     * (WHERE stock >= cantidad) evita la race condition en la que dos órdenes
     * simultáneas leían el mismo stock y lo sobregiraban.
     * Si el UPDATE afecta 0 filas => stock insuficiente.
     */
    @Transactional
    public OrdenResponse crear(String correo, OrdenRequest req) {
        Usuario u = usuarios.findByCorreo(correo)
            .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        Orden o = new Orden();
        o.setUsuario(u);
        o.setDireccion(req.direccion());

        BigDecimal total = BigDecimal.ZERO;

        for (Item it : req.items()) {
            // 1) Descuento atómico: si no hay stock suficiente, el UPDATE no afecta filas.
            int filas = productos.descontarStock(it.productoId(), it.cantidad());
            if (filas == 0) {
                // Puede ser: producto inexistente O stock insuficiente.
                // Distinguimos para dar un mensaje útil al cliente.
                Producto p = productos.findById(it.productoId())
                    .orElseThrow(() -> new NotFoundException(
                        "Producto no encontrado: " + it.productoId()));
                throw new BusinessException(
                    "Stock insuficiente para " + p.getNombre() +
                    " (disponible: " + p.getStock() + ")");
            }

            // 2) El producto ya está actualizado en BD. Lo recargamos para leer stock/precios vigentes.
            //    (El precio NO cambia por el descuento de stock, pero recargar mantiene coherencia
            //     si en el futuro se agregan reglas dinámicas de precio.)
            Producto p = productos.findById(it.productoId())
                .orElseThrow(() -> new NotFoundException(
                    "Producto no encontrado: " + it.productoId()));

            BigDecimal precio = (p.getPrecioOferta() != null)
                ? p.getPrecioOferta()
                : p.getPrecio();

            DetalleOrden d = new DetalleOrden();
            d.setOrden(o);
            d.setProducto(p);
            d.setCantidad(it.cantidad());
            d.setPrecioUnitario(precio);
            o.getDetalles().add(d);

            total = total.add(precio.multiply(BigDecimal.valueOf(it.cantidad())));
        }

        o.setTotal(total);
        return OrdenResponse.from(ordenes.save(o));
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> mias(String correo) {
        return ordenes.findByUsuarioCorreoOrderByFechaDesc(correo)
            .stream().map(OrdenResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> todas() {
        return ordenes.findAllByOrderByFechaDesc()
            .stream().map(OrdenResponse::from).toList();
    }

    /**
     * FIX: ahora valida transiciones de estado y repone stock al cancelar.
     *
     * - Si el estado destino es CANCELADA y la orden no lo estaba, se devuelve
     *   el stock de cada línea (usando un UPDATE atómico con incremento).
     * - Si se intenta una transición inválida (ej: ENTREGADA -> RECIBIDA, o
     *   CANCELADA -> ENVIADA) se lanza BusinessException -> 400.
     * - Re-cancelar una orden ya cancelada es idempotente (no hace nada).
     */
    @Transactional
    public OrdenResponse cambiarEstado(Long id, EstadoOrden nuevoEstado) {
        Orden o = ordenes.findByIdForUpdate(id)
            .orElseThrow(() -> new NotFoundException("Orden no encontrada: " + id));

        EstadoOrden actual = o.getEstado();
        if (actual == nuevoEstado) {
            return OrdenResponse.from(o); // idempotente
        }

        Set<EstadoOrden> permitidos = TRANSICIONES.getOrDefault(actual, Set.of());
        if (!permitidos.contains(nuevoEstado)) {
            throw new BusinessException(
                "Transición de estado no permitida: " + actual + " -> " + nuevoEstado);
        }

        // FIX: al cancelar, reponemos stock (solo si antes no estaba cancelada,
        // garantizado por la transición: CANCELADA no está en su propio set de salida).
        o.setEstado(nuevoEstado);
        Orden guardada = ordenes.save(o);

        if (nuevoEstado == EstadoOrden.CANCELADA) {
            for (DetalleOrden d : o.getDetalles()) {
                // incremento atómico en BD para evitar race con compras concurrentes
                productos.incrementarStock(d.getProducto().getId(), d.getCantidad());
            }
        }

        return OrdenResponse.from(guardada);
    }
}