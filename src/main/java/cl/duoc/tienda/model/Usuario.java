package cl.duoc.tienda.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "usuarios")
@Getter @Setter @NoArgsConstructor
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 9)
    private String run;
    @Column(nullable = false, length = 50)
    private String nombre;
    @Column(nullable = false, length = 100)
    private String apellidos;
    @Column(nullable = false, unique = true, length = 100)
    private String correo;
    @Column(nullable = false)
    private String password; // hash BCrypt
    private LocalDate fechaNacimiento;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Rol rol = Rol.CLIENTE;
    @Column(length = 100)
    private String region;
    @Column(length = 100)
    private String comuna;
    @Column(nullable = false, length = 300)
    private String direccion;
    private boolean activo = true;
}
