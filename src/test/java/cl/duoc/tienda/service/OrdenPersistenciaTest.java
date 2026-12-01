package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.OrdenDtos.Item;
import cl.duoc.tienda.dto.OrdenDtos.OrdenRequest;
import cl.duoc.tienda.dto.OrdenDtos.OrdenResponse;
import cl.duoc.tienda.exception.BusinessException;
import cl.duoc.tienda.model.Categoria;
import cl.duoc.tienda.model.EstadoOrden;
import cl.duoc.tienda.model.Producto;
import cl.duoc.tienda.model.Usuario;
import cl.duoc.tienda.repository.CategoriaRepository;
import cl.duoc.tienda.repository.OrdenRepository;
import cl.duoc.tienda.repository.ProductoRepository;
import cl.duoc.tienda.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integracion contra H2 (sin mocks): verifican lo que REALMENTE queda en la base de datos.
 * Los tests con Mockito no pueden detectar problemas de persistencia como el de cambiarEstado.
 */
@DataJpaTest
@Import(OrdenService.class)
class OrdenPersistenciaTest {

    @Autowired private OrdenService ordenService;
    @Autowired private OrdenRepository ordenes;
    @Autowired private ProductoRepository productos;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private CategoriaRepository categorias;
    @Autowired private EntityManager em;

    private Long productoId;

    @BeforeEach
    void setUp() {
        Categoria cat = categorias.save(new Categoria("Aventura"));

        Usuario u = new Usuario();
        u.setRun("111111111");
        u.setNombre("Ana");
        u.setApellidos("Soto");
        u.setCorreo("ana@gmail.com");
        u.setPassword("hash");
        u.setDireccion("Calle 1");
        usuarios.save(u);

        Producto p = new Producto();
        p.setCodigo("JUE-001");
        p.setNombre("Zelda");
        p.setPrecio(new BigDecimal("1000"));
        p.setStock(10);
        p.setCategoria(cat);
        productoId = productos.save(p).getId();

        em.flush();
        em.clear();
    }

    private Integer stockEnBd() {
        em.flush();
        em.clear();
        return productos.findById(productoId).orElseThrow().getStock();
    }

    @Test
    void descontarStock_ConStockSuficiente_ActualizaUnaFila() {
        assertEquals(1, productos.descontarStock(productoId, 4));
        assertEquals(6, stockEnBd());
    }

    @Test
    void descontarStock_ConStockInsuficiente_NoModificaNada() {
        assertEquals(0, productos.descontarStock(productoId, 11));
        assertEquals(10, stockEnBd());
    }

    @Test
    void crear_DescuentaStockYCalculaTotalEnBd() {
        OrdenResponse res = ordenService.crear("ana@gmail.com",
            new OrdenRequest("Calle 1", List.of(new Item(productoId, 3))));

        em.flush();
        em.clear();

        assertEquals(7, productos.findById(productoId).orElseThrow().getStock());
        assertEquals(0, new BigDecimal("3000").compareTo(res.total()));
        assertEquals(EstadoOrden.RECIBIDA, ordenes.findById(res.id()).orElseThrow().getEstado());
    }

    @Test
    void crear_SinStockSuficiente_LanzaExcepcionYNoCambiaElStock() {
        assertThrows(BusinessException.class, () -> ordenService.crear("ana@gmail.com",
            new OrdenRequest("Calle 1", List.of(new Item(productoId, 50)))));

        assertEquals(10, stockEnBd());
    }

    @Test
    void cambiarEstado_AlCancelar_PersisteElEstadoYRepoleElStock() {
        OrdenResponse creada = ordenService.crear("ana@gmail.com",
            new OrdenRequest("Calle 1", List.of(new Item(productoId, 3))));
        em.flush();
        em.clear();

        OrdenResponse res = ordenService.cambiarEstado(creada.id(), EstadoOrden.CANCELADA);
        assertEquals(EstadoOrden.CANCELADA, res.estado());

        em.flush();
        em.clear();

        // Lo importante: lo que quedo guardado en la BD, no lo que dice la respuesta.
        assertEquals(EstadoOrden.CANCELADA, ordenes.findById(creada.id()).orElseThrow().getEstado(),
            "El estado CANCELADA debe quedar persistido en la base de datos");
        assertEquals(10, productos.findById(productoId).orElseThrow().getStock(),
            "El stock debe reponerse al cancelar");
    }

    @Test
    void cambiarEstado_AlCancelarDosVeces_SoloReponeStockUnaVez() {
        OrdenResponse creada = ordenService.crear("ana@gmail.com",
            new OrdenRequest("Calle 1", List.of(new Item(productoId, 3))));

        ordenService.cambiarEstado(creada.id(), EstadoOrden.CANCELADA);
        ordenService.cambiarEstado(creada.id(), EstadoOrden.CANCELADA);

        assertEquals(10, stockEnBd());
    }

    @Test
    void cambiarEstado_TransicionValida_PersisteElNuevoEstado() {
        OrdenResponse creada = ordenService.crear("ana@gmail.com",
            new OrdenRequest("Calle 1", List.of(new Item(productoId, 1))));
        em.flush();
        em.clear();

        ordenService.cambiarEstado(creada.id(), EstadoOrden.EN_PREPARACION);
        em.flush();
        em.clear();

        assertEquals(EstadoOrden.EN_PREPARACION, ordenes.findById(creada.id()).orElseThrow().getEstado());
    }
}
