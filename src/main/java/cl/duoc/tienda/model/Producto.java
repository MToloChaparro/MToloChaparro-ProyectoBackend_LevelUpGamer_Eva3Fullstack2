package cl.duoc.tienda.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
@Getter @Setter @NoArgsConstructor
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(precision = 12, scale = 2)
    private BigDecimal precioOferta; // null = sin oferta

    @Column(nullable = false)
    private Integer stock;

    private Integer stockCritico;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String imagenUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "producto_imagenes", joinColumns = @JoinColumn(name = "producto_id"))
    @OrderColumn(name = "orden")
    @Lob
    @Column(name = "imagen_url", columnDefinition = "LONGTEXT")
    private List<String> imagenes = new ArrayList<>();

    @ManyToOne(optional = false)
    private Categoria categoria;
}