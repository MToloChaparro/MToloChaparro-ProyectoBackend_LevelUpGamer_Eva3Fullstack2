package cl.duoc.tienda.config;

import cl.duoc.tienda.model.*;
import cl.duoc.tienda.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

/** Datos iniciales. Cambia las credenciales antes de entregar o desplegar. */
@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(UsuarioRepository usuarios, CategoriaRepository categorias, PasswordEncoder enc) {
        return args -> {
            if (categorias.count() == 0) {
                List.of("Aventura", "RPG", "Shooter", "Deportes", "Simulación", "Plataforma", "Terror", "Carreras")
                    .forEach(n -> categorias.save(new Categoria(n)));
            }
            crear(usuarios, enc, "111111111", "Admin", "admin@duoc.cl", Rol.ADMINISTRADOR);
            crear(usuarios, enc, "222222222", "Vendedor", "vendedor@duoc.cl", Rol.VENDEDOR);
        };
    }

    private void crear(UsuarioRepository repo, PasswordEncoder enc, String run, String nombre,
                       String correo, Rol rol) {
        if (repo.existsByCorreo(correo)) return;
        Usuario u = new Usuario();
        u.setRun(run.substring(0, 8) + run.charAt(8)); u.setNombre(nombre); u.setApellidos("Tienda");
        u.setCorreo(correo); u.setPassword(enc.encode("Clave1234")); // máx. 10 caracteres, como pide la regla
        u.setRol(rol); u.setDireccion("Sin dirección");
        repo.save(u);
    }
}
