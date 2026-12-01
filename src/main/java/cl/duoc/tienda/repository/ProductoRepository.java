package cl.duoc.tienda.repository;

import cl.duoc.tienda.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsByCodigo(String codigo);
    List<Producto> findByCategoriaId(Long categoriaId);
    List<Producto> findByPrecioOfertaNotNull();
    List<Producto> findByCategoriaIdAndPrecioOfertaNotNull(Long categoriaId);

    /**
     * Descuento atómico de stock. Devuelve 1 si se actualizó, 0 si no había stock suficiente
     * (o el producto no existía). Se ejecuta en una sola sentencia SQL, lo que elimina la
     * race condition entre órdenes concurrentes.
     */
@Modifying(clearAutomatically = true, flushAutomatically = true)
@Query("UPDATE Producto p SET p.stock = p.stock - :cantidad " +
       "WHERE p.id = :id AND p.stock >= :cantidad")
int descontarStock(@Param("id") Long id, @Param("cantidad") int cantidad);

@Modifying(clearAutomatically = true, flushAutomatically = true)
@Query("UPDATE Producto p SET p.stock = p.stock + :cantidad WHERE p.id = :id")
int incrementarStock(@Param("id") Long id, @Param("cantidad") int cantidad);
}