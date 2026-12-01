package cl.duoc.tienda.service;

import cl.duoc.tienda.model.Categoria;
import cl.duoc.tienda.model.Producto;
import cl.duoc.tienda.repository.CategoriaRepository;
import cl.duoc.tienda.repository.ProductoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class ProductoImagenesPersistenciaTest {

    @Autowired private ProductoRepository productos;
    @Autowired private CategoriaRepository categorias;
    @Autowired private EntityManager entityManager;

    @Test
    void persisteYRecuperaLasImagenesEnElOrdenDelProducto() {
        List<String> imagenes = List.of(
            "data:image/png;base64,primera",
            "data:image/png;base64,segunda",
            "https://example.com/tercera.jpg"
        );
        Producto producto = new Producto();
        producto.setCodigo("GAL-001");
        producto.setNombre("Producto con galería");
        producto.setPrecio(new BigDecimal("1000"));
        producto.setStock(2);
        producto.setCategoria(categorias.save(new Categoria("Galería")));
        producto.setImagenUrl(imagenes.get(0));
        producto.setImagenes(new ArrayList<>(imagenes));

        Producto guardado = productos.saveAndFlush(producto);
        entityManager.clear();

        Producto recuperado = productos.findById(guardado.getId()).orElseThrow();

        assertEquals(imagenes, recuperado.getImagenes());
        assertEquals(imagenes.get(0), recuperado.getImagenUrl());
    }
}
