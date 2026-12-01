package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.OrdenDtos.Item;
import cl.duoc.tienda.dto.OrdenDtos.OrdenRequest;
import cl.duoc.tienda.dto.OrdenDtos.OrdenResponse;
import cl.duoc.tienda.exception.BusinessException;
import cl.duoc.tienda.exception.NotFoundException;
import cl.duoc.tienda.model.DetalleOrden;
import cl.duoc.tienda.model.EstadoOrden;
import cl.duoc.tienda.model.Orden;
import cl.duoc.tienda.model.Producto;
import cl.duoc.tienda.model.Usuario;
import cl.duoc.tienda.repository.OrdenRepository;
import cl.duoc.tienda.repository.ProductoRepository;
import cl.duoc.tienda.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository ordenes;

    @Mock
    private ProductoRepository productos;

    @Mock
    private UsuarioRepository usuarios;

    @InjectMocks
    private OrdenService ordenService;

    private Usuario usuario;
    private Producto productoConOferta;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Ana");
        usuario.setApellidos("Soto");
        usuario.setCorreo("ana@gmail.com");

        productoConOferta = new Producto();
        productoConOferta.setId(10L);
        productoConOferta.setNombre("Elden Ring PS5");
        productoConOferta.setPrecio(new BigDecimal("60000"));
        productoConOferta.setPrecioOferta(new BigDecimal("45000"));
        productoConOferta.setStock(10);
    }

    @Test
    void crear_ConPrecioOfertaYStockSuficiente_DebeCalcularTotalYDescontarStock() {
        OrdenRequest req = new OrdenRequest(
            "Av. Providencia 1234",
            List.of(new Item(10L, 2))
        );

        when(usuarios.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(usuario));
        when(productos.descontarStock(10L, 2)).thenReturn(1);
        when(productos.findById(10L)).thenReturn(Optional.of(productoConOferta));
        when(ordenes.save(any(Orden.class))).thenAnswer(inv -> {
            Orden o = inv.getArgument(0);
            o.setId(100L);
            return o;
        });

        OrdenResponse res = ordenService.crear("ana@gmail.com", req);

        assertEquals(100L, res.id());
        assertEquals("Ana Soto", res.cliente());
        assertEquals("Av. Providencia 1234", res.direccion());
        assertEquals(new BigDecimal("90000"), res.total());
        assertEquals(1, res.lineas().size());
        assertEquals(new BigDecimal("45000"), res.lineas().get(0).precioUnitario());
        verify(productos).descontarStock(10L, 2);
        verify(ordenes).save(any(Orden.class));
    }

    @Test
    void crear_SinStockSuficiente_DebeLanzarBusinessException() {
        productoConOferta.setStock(1);
        OrdenRequest req = new OrdenRequest("Calle 1", List.of(new Item(10L, 3)));

        when(usuarios.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(usuario));
        when(productos.descontarStock(10L, 3)).thenReturn(0);
        when(productos.findById(10L)).thenReturn(Optional.of(productoConOferta));

        assertThrows(BusinessException.class, () -> ordenService.crear("ana@gmail.com", req));
        verify(ordenes, never()).save(any());
    }

    @Test
    void crear_ConProductoInexistenteTrasFalloDescuento_DebeLanzarNotFoundException() {
        OrdenRequest req = new OrdenRequest("Calle 1", List.of(new Item(999L, 1)));

        when(usuarios.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(usuario));
        when(productos.descontarStock(999L, 1)).thenReturn(0);
        when(productos.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> ordenService.crear("ana@gmail.com", req));
    }

    @Test
    void cambiarEstado_TransicionValidaHaciaCancelada_DebeReponerStock() {
        Orden orden = new Orden();
        orden.setId(5L);
        orden.setUsuario(usuario);
        orden.setEstado(EstadoOrden.RECIBIDA);
        orden.setDireccion("Dirección 1");
        orden.setTotal(new BigDecimal("45000"));

        DetalleOrden detalle = new DetalleOrden();
        detalle.setOrden(orden);
        detalle.setProducto(productoConOferta);
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(new BigDecimal("45000"));
        orden.getDetalles().add(detalle);

        when(ordenes.findByIdForUpdate(5L)).thenReturn(Optional.of(orden));
        when(ordenes.save(any(Orden.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdenResponse res = ordenService.cambiarEstado(5L, EstadoOrden.CANCELADA);

        assertEquals(EstadoOrden.CANCELADA, res.estado());
        verify(ordenes).save(orden);
        verify(productos).incrementarStock(10L, 2);
    }

    @Test
    void cambiarEstado_TransicionInvalidaDesdeEntregada_DebeLanzarBusinessException() {
        Orden orden = new Orden();
        orden.setId(6L);
        orden.setUsuario(usuario);
        orden.setEstado(EstadoOrden.ENTREGADA);

        when(ordenes.findByIdForUpdate(6L)).thenReturn(Optional.of(orden));

        assertThrows(
            BusinessException.class,
            () -> ordenService.cambiarEstado(6L, EstadoOrden.RECIBIDA)
        );
        verify(productos, never()).incrementarStock(any(), anyInt());
    }
}