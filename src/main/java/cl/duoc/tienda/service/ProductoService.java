package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.ProductoRequest;
import cl.duoc.tienda.exception.BusinessException;
import cl.duoc.tienda.exception.NotFoundException;
import cl.duoc.tienda.model.Producto;
import cl.duoc.tienda.repository.CategoriaRepository;
import cl.duoc.tienda.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductoService {
    private final ProductoRepository repo;
    private final CategoriaRepository categorias;

    public ProductoService(ProductoRepository repo, CategoriaRepository categorias) {
        this.repo = repo; this.categorias = categorias;
    }

    public List<Producto> listar(Long categoriaId, boolean soloOfertas) {
        if (soloOfertas) {
            return categoriaId != null
                ? repo.findByCategoriaIdAndPrecioOfertaNotNull(categoriaId)
                : repo.findByPrecioOfertaNotNull();
        }
        return categoriaId != null ? repo.findByCategoriaId(categoriaId) : repo.findAll();
    }

    public Producto obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Producto no encontrado: " + id));
    }

    @Transactional
    public Producto crear(ProductoRequest r) {
        if (repo.existsByCodigo(r.codigo())) throw new BusinessException("Ya existe un producto con ese código");
        return repo.save(aplicar(new Producto(), r));
    }

    @Transactional
    public Producto actualizar(Long id, ProductoRequest r) {
        Producto p = obtener(id);
        if (!p.getCodigo().equals(r.codigo()) && repo.existsByCodigo(r.codigo()))
            throw new BusinessException("Ya existe un producto con ese código");
        return repo.save(aplicar(p, r));
    }

    public void eliminar(Long id) {
        repo.delete(obtener(id)); // si tiene órdenes asociadas, el handler responde 409
    }

    private Producto aplicar(Producto p, ProductoRequest r) {
        if (r.precioOferta() != null && r.precioOferta().compareTo(r.precio()) > 0)
            throw new BusinessException("El precio de oferta no puede superar el precio normal");
        p.setCodigo(r.codigo()); p.setNombre(r.nombre().trim()); p.setDescripcion(r.descripcion());
        p.setPrecio(r.precio()); p.setPrecioOferta(r.precioOferta());
        p.setStock(r.stock()); p.setStockCritico(r.stockCritico());
        List<String> imagenes = resolverImagenes(p, r);
        p.setImagenes(imagenes);
        p.setImagenUrl(imagenes.isEmpty() ? null : imagenes.get(0));
        p.setCategoria(categorias.findById(r.categoriaId())
            .orElseThrow(() -> new NotFoundException("Categoría no encontrada: " + r.categoriaId())));
        return p;
    }

    private List<String> resolverImagenes(Producto producto, ProductoRequest request) {
        if (request.imagenes() != null) {
            return new ArrayList<>(request.imagenes());
        }

        List<String> imagenes = new ArrayList<>(producto.getImagenes());
        String imagenPrincipal = request.imagenUrl();
        if (imagenPrincipal != null && !imagenPrincipal.isBlank()) {
            if (imagenes.isEmpty()) {
                imagenes.add(imagenPrincipal);
            } else {
                imagenes.set(0, imagenPrincipal);
            }
        }
        return imagenes;
    }
}
