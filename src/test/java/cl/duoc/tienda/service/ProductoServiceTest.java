package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.ProductoRequest;
import cl.duoc.tienda.exception.BusinessException;
import cl.duoc.tienda.exception.NotFoundException;
import cl.duoc.tienda.model.Categoria;
import cl.duoc.tienda.model.Producto;
import cl.duoc.tienda.repository.CategoriaRepository;
import cl.duoc.tienda.repository.ProductoRepository;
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
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    private Categoria categoriaEjemplo;
    private Producto productoEjemplo;

    @BeforeEach
    void setUp() {
        categoriaEjemplo = new Categoria();
        categoriaEjemplo.setId(1L);
        categoriaEjemplo.setNombre("Periféricos");

        productoEjemplo = new Producto();
        productoEjemplo.setId(1L);
        productoEjemplo.setCodigo("TEC-001");
        productoEjemplo.setNombre("Teclado Mecánico RGB");
        productoEjemplo.setDescripcion("Teclado mecánico switches red");
        productoEjemplo.setPrecio(new BigDecimal("59990.00"));
        productoEjemplo.setPrecioOferta(new BigDecimal("49990.00"));
        productoEjemplo.setStock(15);
        productoEjemplo.setStockCritico(5);
        productoEjemplo.setCategoria(categoriaEjemplo);
    }

    @Test
    void listar_SinFiltros_DebeRetornarTodosLosProductos() {
        when(productoRepository.findAll()).thenReturn(List.of(productoEjemplo));

        List<Producto> resultado = productoService.listar(null, false);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Teclado Mecánico RGB", resultado.get(0).getNombre());
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    void listar_SoloOfertas_DebeRetornarProductosEnOferta() {
        when(productoRepository.findByPrecioOfertaNotNull()).thenReturn(List.of(productoEjemplo));

        List<Producto> resultado = productoService.listar(null, true);

        assertEquals(1, resultado.size());
        verify(productoRepository, times(1)).findByPrecioOfertaNotNull();
    }

    @Test
    void listar_OfertasPorCategoria_DebeAplicarAmbosFiltros() {
        when(productoRepository.findByCategoriaIdAndPrecioOfertaNotNull(1L))
            .thenReturn(List.of(productoEjemplo));

        List<Producto> resultado = productoService.listar(1L, true);

        assertEquals(1, resultado.size());
        verify(productoRepository).findByCategoriaIdAndPrecioOfertaNotNull(1L);
        verify(productoRepository, never()).findByPrecioOfertaNotNull();
    }

    @Test
    void listar_PorCategoria_DebeFiltrarPorCategoriaId() {
        when(productoRepository.findByCategoriaId(1L)).thenReturn(List.of(productoEjemplo));

        List<Producto> resultado = productoService.listar(1L, false);

        assertEquals(1, resultado.size());
        verify(productoRepository, times(1)).findByCategoriaId(1L);
    }

    @Test
    void obtener_CuandoExiste_DebeRetornarProducto() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoEjemplo));

        Producto resultado = productoService.obtener(1L);

        assertNotNull(resultado);
        assertEquals("TEC-001", resultado.getCodigo());
        assertEquals(new BigDecimal("59990.00"), resultado.getPrecio());
    }

    @Test
    void obtener_CuandoNoExiste_DebeLanzarNotFoundException() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> productoService.obtener(99L));
    }

    @Test
    void crear_ConDatosValidos_DebeGuardarYRetornarProducto() {
        ProductoRequest request = new ProductoRequest(
                "TEC-001",
                "Teclado Mecánico RGB",
                "Teclado mecánico switches red",
                new BigDecimal("59990.00"),
                new BigDecimal("49990.00"),
                15,
                5,
                1L,
                "https://placehold.co/600x400"
        );

        when(productoRepository.existsByCodigo("TEC-001")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaEjemplo));
        when(productoRepository.save(any(Producto.class))).thenReturn(productoEjemplo);

        Producto creado = productoService.crear(request);

        assertNotNull(creado);
        assertEquals("TEC-001", creado.getCodigo());
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    void crear_ConVariasImagenes_DebeGuardarLaPrimeraComoPrincipal() {
        List<String> imagenes = List.of("data:image/png;base64,primera", "data:image/png;base64,segunda");
        ProductoRequest request = new ProductoRequest(
                "TEC-003",
                "Teclado RGB",
                "Teclado mecánico",
                new BigDecimal("59990.00"),
                null,
                8,
                2,
                1L,
                imagenes.get(0),
                imagenes
        );

        when(productoRepository.existsByCodigo("TEC-003")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaEjemplo));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto creado = productoService.crear(request);

        assertEquals(imagenes, creado.getImagenes());
        assertEquals(imagenes.get(0), creado.getImagenUrl());
    }

    @Test
    void actualizar_DesdeClienteAntiguo_DebeConservarLasFotosSecundarias() {
        productoEjemplo.setImagenes(new java.util.ArrayList<>(
                List.of("foto-principal-antigua", "foto-secundaria")));
        ProductoRequest request = new ProductoRequest(
                "TEC-001",
                "Teclado Mecánico RGB",
                "Teclado mecánico switches red",
                new BigDecimal("59990.00"),
                new BigDecimal("49990.00"),
                15,
                5,
                1L,
                "foto-principal-nueva"
        );

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoEjemplo));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaEjemplo));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto actualizado = productoService.actualizar(1L, request);

        assertEquals(List.of("foto-principal-nueva", "foto-secundaria"), actualizado.getImagenes());
        assertEquals("foto-principal-nueva", actualizado.getImagenUrl());
    }

    @Test
    void crear_CuandoCodigoYaExiste_DebeLanzarBusinessException() {
        ProductoRequest request = new ProductoRequest(
                "TEC-001",
                "Teclado Mecánico RGB",
                "Descripción",
                new BigDecimal("59990.00"),
                null,
                10,
                2,
                1L,
                null
        );

        when(productoRepository.existsByCodigo("TEC-001")).thenReturn(true);

        assertThrows(BusinessException.class, () -> productoService.crear(request));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void crear_CuandoPrecioOfertaSuperaPrecioNormal_DebeLanzarBusinessException() {
        ProductoRequest request = new ProductoRequest(
                "TEC-002",
                "Mouse Gamer",
                "Descripción",
                new BigDecimal("50000.00"),
                new BigDecimal("60000.00"),
                10,
                2,
                1L,
                null
        );

        when(productoRepository.existsByCodigo("TEC-002")).thenReturn(false);

        assertThrows(BusinessException.class, () -> productoService.crear(request));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void eliminar_CuandoExiste_DebeEliminarProducto() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoEjemplo));

        productoService.eliminar(1L);

        verify(productoRepository, times(1)).delete(productoEjemplo);
    }
}