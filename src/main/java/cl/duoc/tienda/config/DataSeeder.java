package cl.duoc.tienda.config;

import cl.duoc.tienda.model.*;
import cl.duoc.tienda.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

@Configuration
public class DataSeeder {

    @Value("${app.seed.admin.password}")
    private String adminPassword;

    @Value("${app.seed.vendedor.password}")
    private String vendedorPassword;

    @Bean
    CommandLineRunner seed(UsuarioRepository usuarios, CategoriaRepository categorias, PasswordEncoder enc) {
        return args -> {
            if (categorias.count() == 0) {
                List.of("Aventura", "RPG", "Shooter", "Deportes", "Simulación", "Plataforma", "Terror", "Carreras")
                    .forEach(n -> categorias.save(new Categoria(n)));
            }
            crear(usuarios, enc, "111111111", "Admin", "admin@duoc.cl", adminPassword, Rol.ADMINISTRADOR);
            crear(usuarios, enc, "222222222", "Vendedor", "vendedor@duoc.cl", vendedorPassword, Rol.VENDEDOR);
        };
    }

    private void crear(UsuarioRepository repo, PasswordEncoder enc, String run, String nombre,
                       String correo, String rawPassword, Rol rol) {
        if (repo.existsByCorreo(correo)) return;
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos("Tienda");
        u.setCorreo(correo);
        u.setPassword(enc.encode(rawPassword)); // máx. 10 caracteres, como pide la regla
        u.setRol(rol);
        u.setDireccion("Sin dirección");
        repo.save(u);
    }
}